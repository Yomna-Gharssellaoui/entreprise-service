import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { FournisseurService } from '../../core/fournisseur.service';
import { ConfirmService } from '../../core/confirm.service';
import { ToastService } from '../../core/toast.service';
import { Fournisseur } from '../../core/models';
import { catchError, finalize, of } from 'rxjs';

@Component({
  selector: 'app-fournisseurs-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './fournisseurs-list.component.html',
  styleUrls: ['./fournisseurs-list.component.css']
})
export class FournisseursListComponent {
  items: Fournisseur[] = [];
  form: Fournisseur = { nom: '', email: '', telephone: '', adresse: '' };
  search = '';
  createOpen = false;
  editingId: number | null = null;

  constructor(private svc: FournisseurService, private confirm: ConfirmService, private toast: ToastService) {
    this.reload();
  }

  reload() {
    this.svc
      .list()
      .pipe(
        catchError(() => {
          this.toast.show('Échec du chargement des fournisseurs', 'danger');
          return of([]);
        }),
        finalize(() => {})
      )
      .subscribe(d => (this.items = d));
  }

  private validPhone(t: string): boolean {
    return /^\d{8}$/.test((t || '').trim());
  }

  save() {
    const t = (this.form.telephone || '').trim();
    if (!this.form.nom?.trim() || !this.form.email?.trim() || !this.validPhone(t) || !this.form.adresse?.trim()) {
      this.toast.show('Nom, email, téléphone (8 chiffres) et adresse sont requis', 'warning');
      return;
    }
    const payload: Fournisseur = {
      ...this.form,
      telephone: t
    };
    if (this.editingId != null) {
      this.svc
        .update(this.editingId, payload)
        .pipe(
          catchError(() => {
            this.toast.show('Échec de la mise à jour', 'danger');
            return of(null);
          }),
          finalize(() => {})
        )
        .subscribe(ok => {
          if (!ok) return;
          this.resetForm();
          this.reload();
          this.toast.show('Fournisseur mis à jour', 'success');
        });
    } else {
      this.svc
        .create(payload)
        .pipe(
          catchError(() => {
            this.toast.show('Échec de création', 'danger');
            return of(null);
          }),
          finalize(() => {})
        )
        .subscribe(ok => {
          if (!ok) return;
          this.resetForm();
          this.reload();
          this.createOpen = false;
          this.toast.show('Fournisseur ajouté', 'success');
        });
    }
  }

  resetForm() {
    this.form = { nom: '', email: '', telephone: '', adresse: '' };
    this.editingId = null;
    this.createOpen = false;
  }

  startCreate() {
    this.editingId = null;
    this.form = { nom: '', email: '', telephone: '', adresse: '' };
    this.createOpen = true;
  }

  startEdit(f: Fournisseur) {
    this.editingId = f.id ?? null;
    this.form = {
      nom: f.nom,
      email: f.email,
      telephone: f.telephone,
      adresse: f.adresse
    };
    this.createOpen = true;
  }

  async remove(id: number) {
    const ok = await this.confirm.confirm('Suppression', 'Supprimer ce fournisseur ?');
    if (!ok) return;
    this.svc
      .delete(id)
      .pipe(
        catchError(() => {
          this.toast.show('Échec de suppression', 'danger');
          return of(void 0);
        }),
        finalize(() => {})
      )
      .subscribe(() => {
        this.reload();
        this.toast.show('Fournisseur supprimé', 'success');
      });
  }

  filtered(): Fournisseur[] {
    const q = (this.search || '').toLowerCase();
    return this.items.filter(x =>
      [x.nom, x.email, x.telephone, x.adresse].filter(Boolean).some(v => (v || '').toLowerCase().includes(q))
    );
  }
}
