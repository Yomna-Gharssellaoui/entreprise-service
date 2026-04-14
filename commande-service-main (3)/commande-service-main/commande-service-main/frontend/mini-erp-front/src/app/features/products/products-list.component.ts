import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductService } from '../../core/product.service';
import { Product } from '../../core/models';
import { CartService } from '../../core/cart.service';
import { ConfirmService } from '../../core/confirm.service';
import { ToastService } from '../../core/toast.service';
import { catchError, finalize, of } from 'rxjs';
import { PRODUCT_API } from '../../core/api';
import { FavoritesService } from '../../core/favorites.service';

@Component({
  selector: 'app-products-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './products-list.component.html',
  styleUrls: ['./products-list.component.css']
})
export class ProductsListComponent {
  products: Product[] = [];
  form: Product = { nom: '', prix: 0, quantiteDisponible: 0, categorie: '', tenantId: '' };
  createFile?: File;
  edit?: Product | null = null;
  editFile?: File;
  searchTerm = '';
  searchCategory = '';
  createOpen = false;

  constructor(
    private svc: ProductService,
    private cart: CartService,
    private confirm: ConfirmService,
    private toast: ToastService,
    private fav: FavoritesService
  ) {
    this.reload();
  }

  // ── extract tenantId from JWT token ─────────────────────────────────────
  private getTenantId(): string {
    try {
      const token = localStorage.getItem('token');
      if (!token) return '';
      const payload = JSON.parse(atob(token.split('.')[1]));
      // try common field names used in JWT payloads
      return payload.tenantId
        || payload.tenant_id
        || payload.defaultTenantId
        || payload.sub
        || '';
    } catch {
      return '';
    }
  }
  // ─────────────────────────────────────────────────────────────────────────

  reload() {
    this.svc.list()
      .pipe(
        catchError(() => {
          this.toast.show('Échec chargement produits', 'danger');
          return of([]);
        }),
        finalize(() => {})
      )
      .subscribe((d: any[]) => {
        this.products = (d || []).map((x: any) => ({
          ...x,
          nom: x.name || x.nom,
          prix: x.price || x.prix,
          quantiteDisponible: x.stock || x.quantiteDisponible,
          categorie: x.description || x.categorie
        }));
      });
  }

  create() {
    if (!this.form.nom) return;

    const tenantId = this.getTenantId();
    if (!tenantId) {
      this.toast.show('Session invalide: tenantId introuvable', 'danger');
      return;
    }

    const productToCreate: Product = {
      ...this.form,
      tenantId: tenantId    // ← always attach tenantId
    };

    this.svc.create(productToCreate)
      .pipe(
        catchError(() => {
          this.toast.show('Échec création produit', 'danger');
          return of(null);
        }),
        finalize(() => {})
      )
      .subscribe((ok: any) => {
        if (!ok) return;
        const doAfter = () => {
          this.form = { nom: '', prix: 0, quantiteDisponible: 0, categorie: '', tenantId: '' };
          this.reload();
          this.createOpen = false;
          this.toast.show('Produit ajouté', 'success');
        };
        if (this.createFile && ok.id) {
          this.svc.uploadImage(ok.id, this.createFile)
            .pipe(catchError(() => {
              this.toast.show("Échec upload image", "danger");
              return of(null as any);
            }))
            .subscribe(() => doAfter());
        } else {
          doAfter();
        }
      });
  }

  async delete(id: number) {
    const ok = await this.confirm.confirm('Suppression', 'Confirmer la suppression du produit ?');
    if (!ok) return;
    this.svc.delete(id)
      .pipe(
        catchError(() => {
          this.toast.show('Échec suppression produit', 'danger');
          return of(void 0);
        }),
        finalize(() => {})
      )
      .subscribe(() => {
        this.reload();
        this.toast.show('Produit supprimé', 'success');
      });
  }

  toggleCreate() {
    this.createOpen = !this.createOpen;
  }

  addToCart(p: Product) {
    if ((p.quantiteDisponible || 0) > 0) {
      this.cart.add(p, 1);
      this.toast.show(`Produit ${p.nom} ajouté au panier`, 'success');
    } else {
      this.toast.show(`Produit ${p.nom} en rupture de stock`, 'warning');
    }
  }

  toggleFav(p: Product) {
    if (!p.id) return;
    if (this.fav.has(p.id)) this.fav.remove(p.id);
    else this.fav.add(p);
  }

  onCreateFile(e: any) {
    this.createFile = e.target.files?.[0];
  }

  onEditFile(e: any) {
    this.editFile = e.target.files?.[0];
  }

  onSearch() {
    if (!this.searchTerm && !this.searchCategory) {
      this.reload();
      return;
    }
    this.svc.search(this.searchTerm, this.searchCategory)
      .subscribe((d: any[]) => {
        this.products = (d || []).map((x: any) => ({
          ...x,
          nom: x.name || x.nom,
          prix: x.price || x.prix,
          quantiteDisponible: x.stock || x.quantiteDisponible,
          categorie: x.description || x.categorie
        }));
      });
  }

  startEdit(p: Product) {
    this.edit = { ...p };
  }

  cancelEdit() {
    this.edit = null;
    this.editFile = undefined;
  }

  saveEdit() {
    if (!this.edit?.id) return;

    // make sure tenantId is preserved on edit
    if (!this.edit.tenantId) {
      this.edit.tenantId = this.getTenantId();
    }

    this.svc.update(this.edit.id, this.edit)
      .pipe(
        catchError(() => {
          this.toast.show("Échec mise à jour", "danger");
          return of(this.edit!);
        })
      )
      .subscribe((updated: Product) => {
        const after = () => {
          this.toast.show('Produit mis à jour', 'success');
          this.reload();
          this.edit = null;
        };
        if (this.editFile) {
          this.svc.uploadImage(updated.id!, this.editFile)
            .pipe(catchError(() => {
              this.toast.show("Échec upload image", "danger");
              return of(null as any);
            }))
            .subscribe(() => after());
        } else {
          after();
        }
      });
  }

  imageSrc(p: Product) {
    if (p.imageUrl) {
      return p.imageUrl.startsWith('http')
        ? p.imageUrl
        : `${PRODUCT_API}${p.imageUrl}`;
    }
    return `https://picsum.photos/seed/${p.id || p.nom}/400/300`;
  }
}