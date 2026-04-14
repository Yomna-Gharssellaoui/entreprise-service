package com.micro.teammanagement.events;

import com.micro.teammanagement.teams.TeamService;
import com.micro.teammanagement.teams.dto.CreateTeamRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class EntrepriseEventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(EntrepriseEventListener.class);
    private final TeamService teamService;
    private final com.micro.teammanagement.teams.EntrepriseRepository entrepriseRepository;

    public EntrepriseEventListener(TeamService teamService, com.micro.teammanagement.teams.EntrepriseRepository entrepriseRepository) {
        this.teamService = teamService;
        this.entrepriseRepository = entrepriseRepository;
    }

    @RabbitListener(queues = "team.entreprise.created.queue")
    public void onEntrepriseCreated(EntrepriseCreatedEvent event) {
        LOGGER.info("Received EntrepriseCreatedEvent via RabbitMQ for entreprise: {} (ID: {})", event.nom(), event.id());
        
        try {
            // Replicate Entreprise locally
            com.micro.teammanagement.teams.Entreprise ent = new com.micro.teammanagement.teams.Entreprise();
            ent.setId(event.id()); // Keep same ID for consistency
            ent.setNom(event.nom());
            ent.setEmail("system-generated-" + event.id() + "@system.local"); // Dummy email for constraints
            ent.setTenantId(event.tenantId());
            entrepriseRepository.save(ent);

            CreateTeamRequest request = new CreateTeamRequest();
            request.setName("Default Team - " + event.nom());
            request.setDescription("Automated default team for newly provisioned enterprise.");
            request.setEntrepriseId(event.id());
            
            teamService.create(event.tenantId(), request);
            LOGGER.info("Successfully provisioned default team for entreprise ID: {}", event.id());
        } catch (Exception e) {
            LOGGER.error("Failed to provision default team for entreprise: {}", event.id(), e);
        }
    }
}
