import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { EntrepriseService, Entreprise } from './entreprise.service';
import { EntrepriseFormComponent } from './entreprise-form.component';

@Component({
  selector: 'app-entreprise-list',
  standalone: true,
  imports: [CommonModule, FormsModule, EntrepriseFormComponent],
  templateUrl: './entreprise-list.component.html',
  styleUrls: ['./entreprise-list.component.css']
})
export class EntrepriseListComponent implements OnInit, OnDestroy {
  entreprises: Entreprise[] = [];
  loading = false;
  error = '';
  searchTerm = '';
  showForm = false;
  selectedEntreprise: Entreprise | null = null;
  isEditMode = false;

  private destroy$ = new Subject<void>();

  // Pagination
  currentPage = 1;
  itemsPerPage = 10;

  constructor(private entrepriseService: EntrepriseService) {}

  ngOnInit(): void {
    this.loadEntreprises();
    this.subscribeToService();
  }

  /**
   * Load all enterprises from the service
   */
  loadEntreprises(): void {
    this.entrepriseService.getEntreprises()
      .pipe(takeUntil(this.destroy$))
      .subscribe();
  }

  /**
   * Subscribe to service observables
   */
  subscribeToService(): void {
    this.entrepriseService.entreprises$
      .pipe(takeUntil(this.destroy$))
      .subscribe(data => {
        this.entreprises = data;
      });

    this.entrepriseService.loading$
      .pipe(takeUntil(this.destroy$))
      .subscribe(loading => {
        this.loading = loading;
      });

    this.entrepriseService.error$
      .pipe(takeUntil(this.destroy$))
      .subscribe(error => {
        this.error = error;
      });
  }

  /**
   * Get filtered and paginated entreprises
   */
  get filteredEntreprises(): Entreprise[] {
    let filtered = this.entreprises;

    if (this.searchTerm.trim()) {
      const search = this.searchTerm.toLowerCase();
      filtered = filtered.filter(e =>
        e.nom.toLowerCase().includes(search) ||
        e.email.toLowerCase().includes(search) ||
        (e.secteurActivite && e.secteurActivite.toLowerCase().includes(search))
      );
    }

    const startIndex = (this.currentPage - 1) * this.itemsPerPage;
    return filtered.slice(startIndex, startIndex + this.itemsPerPage);
  }

  /**
   * Get total pages
   */
  get totalPages(): number {
    return Math.ceil(this.filteredEntreprises.length / this.itemsPerPage);
  }

  /**
   * Open form to create new enterprise
   */
  openCreateForm(): void {
    this.selectedEntreprise = null;
    this.isEditMode = false;
    this.showForm = true;
  }

  /**
   * Open form to edit an enterprise
   */
  openEditForm(entreprise: Entreprise): void {
    this.selectedEntreprise = { ...entreprise };
    this.isEditMode = true;
    this.showForm = true;
  }

  /**
   * Handle form submission (create or update)
   */
  onFormSubmit(entreprise: Entreprise): void {
    if (this.isEditMode && this.selectedEntreprise?.id) {
      this.entrepriseService.updateEntreprise(this.selectedEntreprise.id, entreprise)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: () => {
            this.showForm = false;
            this.selectedEntreprise = null;
          },
          error: (err) => {
            console.error('Error updating entreprise:', err);
          }
        });
    } else {
      this.entrepriseService.createEntreprise(entreprise)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: () => {
            this.showForm = false;
            this.selectedEntreprise = null;
          },
          error: (err) => {
            console.error('Error creating entreprise:', err);
          }
        });
    }
  }

  /**
   * Close the form
   */
  closeForm(): void {
    this.showForm = false;
    this.selectedEntreprise = null;
    this.isEditMode = false;
  }

  /**
   * Delete an enterprise with confirmation
   */
  deleteEntreprise(entreprise: Entreprise): void {
    if (confirm(`Are you sure you want to delete "${entreprise.nom}"?`)) {
      if (entreprise.id) {
        this.entrepriseService.deleteEntreprise(entreprise.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe({
            next: () => {
              console.log('Enterprise deleted successfully');
            },
            error: (err) => {
              console.error('Error deleting entreprise:', err);
            }
          });
      }
    }
  }

  /**
   * Toggle enterprise active status
   */
  toggleActiveStatus(entreprise: Entreprise): void {
    if (entreprise.id) {
      const updated = { ...entreprise, active: !entreprise.active };
      this.entrepriseService.updateEntreprise(entreprise.id, updated)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          error: (err) => {
            console.error('Error updating status:', err);
          }
        });
    }
  }

  /**
   * Clear error message
   */
  clearError(): void {
    this.entrepriseService.clearError();
  }

  /**
   * Navigate to next page
   */
  nextPage(): void {
    if (this.currentPage < this.totalPages) {
      this.currentPage++;
    }
  }

  /**
   * Navigate to previous page
   */
  previousPage(): void {
    if (this.currentPage > 1) {
      this.currentPage--;
    }
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
