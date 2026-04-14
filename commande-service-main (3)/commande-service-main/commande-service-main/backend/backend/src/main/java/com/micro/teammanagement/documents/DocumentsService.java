package com.micro.teammanagement.documents;

import com.micro.teammanagement.assignments.TeamAssignmentRepository;
import com.micro.teammanagement.assignments.model.TeamAssignment;
import com.micro.teammanagement.common.exception.ResourceNotFoundException;
import com.micro.teammanagement.documents.dto.GeneratedFile;
import com.micro.teammanagement.employees.model.Employee;
import com.micro.teammanagement.teams.model.Team;
import com.micro.teammanagement.teams.TeamRepository;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DocumentsService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final TeamRepository teamRepository;
    private final TeamAssignmentRepository assignmentRepository;

    public DocumentsService(TeamRepository teamRepository, TeamAssignmentRepository assignmentRepository) {
        this.teamRepository = teamRepository;
        this.assignmentRepository = assignmentRepository;
    }

    public GeneratedFile generateTeamSheetPdf(String tenantId, UUID teamId) {
        Team team = teamRepository.findByTenantIdAndIdWithMembers(tenantId, teamId)
                .orElseThrow(() -> new ResourceNotFoundException("Team not found for document generation."));
        byte[] pdf = renderPdf(writer -> {
            writer.title("Fiche équipe");
            writer.paragraph("Nom : " + team.getName());
            writer.paragraph("Description : " + (team.getDescription() == null ? "—" : team.getDescription()));
            String manager = team.getManager() == null
                    ? "Non défini"
                    : team.getManager().getFirstName() + " " + team.getManager().getLastName();
            writer.paragraph("Manager : " + manager);
            writer.blankLine();
            writer.subtitle("Membres");
            if (team.getAssignments().isEmpty()) {
                writer.paragraph("Aucun membre affecté.");
            } else {
                team.getAssignments().stream()
                        .sorted(Comparator.comparing(TeamAssignment::getCreatedAt))
                        .forEach(assignment -> {
                            Employee employee = assignment.getEmployee();
                            String employeeName = employee == null
                                    ? "Employé supprimé"
                                    : employee.getFirstName() + " " + employee.getLastName();
                            writer.paragraph("- " + employeeName + " — " + assignment.getResponsibility());
                        });
            }
        });
        return new GeneratedFile(
                "fiche-equipe-" + sanitize(team.getName()) + ".pdf",
                "application/pdf",
                pdf);
    }

    public GeneratedFile generateAssignmentPlanningPdf(String tenantId, UUID teamId) {
        List<TeamAssignment> assignments = assignmentRepository.findPlanningEntries(tenantId, teamId);
        byte[] pdf = renderPdf(writer -> {
            writer.title("Planning des affectations");
            if (teamId != null && !assignments.isEmpty()) {
                writer.paragraph("Équipe : " + assignments.get(0).getTeam().getName());
            }
            writer.blankLine();
            if (assignments.isEmpty()) {
                writer.paragraph("Aucune affectation pour la période demandée.");
            } else {
                assignments.forEach(assignment -> {
                    String teamName = assignment.getTeam() != null ? assignment.getTeam().getName() : "—";
                    String employee = assignment.getEmployee() != null
                            ? assignment.getEmployee().getFirstName() + " " + assignment.getEmployee().getLastName()
                            : "Employé supprimé";
                    writer.subtitle(teamName + " — " + employee);
                    writer.paragraph("Responsabilité : " + valueOrDash(assignment.getResponsibility()));
                    writer.paragraph("Allocation : " + allocationLabel(assignment.getAllocation()));
                    writer.paragraph("Période : " + periodLabel(assignment.getStartDate(), assignment.getEndDate()));
                    writer.blankLine();
                });
            }
        });
        return new GeneratedFile(
                teamId == null ? "planning-affectations.pdf" : "planning-affectations-" + teamId + ".pdf",
                "application/pdf",
                pdf);
    }

    public GeneratedFile generateWorkloadReportPdf(String tenantId) {
        List<TeamAssignment> assignments = assignmentRepository.findAllWithEmployees(tenantId);
        Map<UUID, WorkloadEntry> workload = assignments.stream()
                .filter(a -> a.getEmployee() != null)
                .collect(Collectors.groupingBy(a -> a.getEmployee().getId(), Collectors.collectingAndThen(
                        Collectors.toList(),
                        items -> {
                            Employee employee = items.get(0).getEmployee();
                            double total = items.stream()
                                    .map(TeamAssignment::getAllocation)
                                    .filter(val -> val != null)
                                    .mapToDouble(Double::doubleValue)
                                    .sum();
                            return new WorkloadEntry(employee, total);
                        })));
        byte[] pdf = renderPdf(writer -> {
            writer.title("Rapport de charge de travail");
            writer.blankLine();
            if (workload.isEmpty()) {
                writer.paragraph("Aucune charge enregistrée.");
            } else {
                workload.values().stream()
                        .sorted((a, b) -> Double.compare(b.totalAllocation(), a.totalAllocation()))
                        .forEach(entry -> {
                            Employee employee = entry.employee();
                            writer.paragraph(String.format(
                                    Locale.FRANCE,
                                    "%s %s — %.0f%%",
                                    employee.getFirstName(),
                                    employee.getLastName(),
                                    entry.totalAllocation() * 100));
                        });
            }
        });
        return new GeneratedFile("rapport-charge-travail.pdf", "application/pdf", pdf);
    }

    public GeneratedFile exportAssignments(String tenantId, String format) {
        List<TeamAssignment> assignments = assignmentRepository.findAllWithRelations(tenantId, null, null);
        if ("csv".equalsIgnoreCase(format)) {
            return exportCsv(assignments);
        }
        return exportExcel(assignments);
    }

    private GeneratedFile exportCsv(List<TeamAssignment> assignments) {
        CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                .setHeader("Équipe", "Employé", "Email", "Responsabilité", "Allocation", "Début", "Fin")
                .build();
        try (StringWriter writer = new StringWriter(); CSVPrinter printer = new CSVPrinter(writer, csvFormat)) {
            for (TeamAssignment assignment : assignments) {
                printer.printRecord(
                        assignment.getTeam() != null ? assignment.getTeam().getName() : "—",
                        assignment.getEmployee() != null
                                ? assignment.getEmployee().getFirstName() + " " + assignment.getEmployee().getLastName()
                                : "—",
                        assignment.getEmployee() != null ? assignment.getEmployee().getEmail() : "—",
                        valueOrDash(assignment.getResponsibility()),
                        allocationLabel(assignment.getAllocation()),
                        formatDate(assignment.getStartDate()),
                        formatDate(assignment.getEndDate()));
            }
            return new GeneratedFile("affectations.csv", "text/csv", writer.toString().getBytes());
        } catch (IOException e) {
            throw new IllegalStateException("Unable to export CSV", e);
        }
    }

    private GeneratedFile exportExcel(List<TeamAssignment> assignments) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Affectations");
            String[] headers = {"Équipe", "Employé", "Email", "Responsabilité", "Allocation", "Début", "Fin"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            int rowIndex = 1;
            for (TeamAssignment assignment : assignments) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(assignment.getTeam() != null ? assignment.getTeam().getName() : "—");
                row.createCell(1).setCellValue(assignment.getEmployee() != null
                        ? assignment.getEmployee().getFirstName() + " " + assignment.getEmployee().getLastName()
                        : "—");
                row.createCell(2).setCellValue(assignment.getEmployee() != null
                        ? assignment.getEmployee().getEmail()
                        : "—");
                row.createCell(3).setCellValue(valueOrDash(assignment.getResponsibility()));
                row.createCell(4).setCellValue(allocationLabel(assignment.getAllocation()));
                row.createCell(5).setCellValue(formatDate(assignment.getStartDate()));
                row.createCell(6).setCellValue(formatDate(assignment.getEndDate()));
            }
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            workbook.write(out);
            return new GeneratedFile(
                    "affectations.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    out.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("Unable to export Excel", e);
        }
    }

    private byte[] renderPdf(PdfContentCallback callback) {
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                PdfWriter writer = new PdfWriter(contentStream);
                callback.write(writer);
                writer.finish();
            }
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            document.save(outputStream);
            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Unable to render PDF", e);
        }
    }

    private String allocationLabel(Double allocation) {
        if (allocation == null) {
            return "—";
        }
        return String.format(Locale.FRANCE, "%.0f%%", allocation * 100);
    }

    private String periodLabel(LocalDate start, LocalDate end) {
        return formatDate(start) + " - " + formatDate(end);
    }

    private String formatDate(LocalDate date) {
        return date == null ? "—" : DATE_FORMATTER.format(date);
    }

    private String valueOrDash(String value) {
        return (value == null || value.isBlank()) ? "—" : value;
    }

    private String sanitize(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
    }

    private interface PdfContentCallback {
        void write(PdfWriter writer) throws IOException;
    }

    private static final class PdfWriter {
        private final PDPageContentStream contentStream;
        private float yPosition = 780;

        PdfWriter(PDPageContentStream contentStream) throws IOException {
            this.contentStream = contentStream;
            contentStream.setLeading(16f);
            contentStream.beginText();
            contentStream.newLineAtOffset(50, yPosition);
        }

        void title(String text) {
            text(text, 20, true);
            blankLine();
        }

        void subtitle(String text) {
            text(text, 14, true);
        }

        void paragraph(String text) {
            text(text, 12, false);
        }

        void blankLine() {
            try {
                contentStream.newLine();
            } catch (IOException e) {
                throw new IllegalStateException("Unable to add blank line", e);
            }
        }

        private void text(String value, int fontSize, boolean bold) {
            try {
                contentStream.setFont(bold ? PDType1Font.HELVETICA_BOLD : PDType1Font.HELVETICA, fontSize);
                contentStream.showText(value);
                contentStream.newLine();
            } catch (IOException e) {
                throw new IllegalStateException("Unable to write PDF text", e);
            }
        }

        void finish() throws IOException {
            contentStream.endText();
        }
    }

    private record WorkloadEntry(Employee employee, double totalAllocation) {}
}
