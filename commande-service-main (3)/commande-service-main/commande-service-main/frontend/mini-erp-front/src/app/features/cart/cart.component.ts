import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CartService } from '../../core/cart.service';
import { OrderService } from '../../core/order.service';
import { InvoiceService } from '../../core/invoice.service';
import { AuthService } from '../../core/auth.service';
import { ToastService } from '../../core/toast.service';
import { CustomerService } from '../../core/customer.service';
import { forkJoin, switchMap, map, from, concatMap, toArray, of, Observable } from 'rxjs';
import { Order } from '../../core/models';

@Component({
  selector: 'app-cart',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './cart.component.html',
  styleUrls: ['./cart.component.css']
})
export class CartComponent {
  items: { product: any; qty: number }[] = [];
  loading = false;

  private cart = inject(CartService);
  private orderSvc = inject(OrderService);
  private invoiceSvc = inject(InvoiceService);
  private auth = inject(AuthService);
  private router = inject(Router);
  private toast = inject(ToastService);
  private customerSvc = inject(CustomerService);

  constructor() {
    this.cart.items$.subscribe(list => {
      this.items = (list || []).map((p: any) => ({ 
        product: {
          ...p,
          nom: p.name || p.nom,
          prix: p.price || p.prix,
          quantiteDisponible: p.stock || p.quantiteDisponible
        }, 
        qty: this.cart.getQty(p.id!) 
      }));
    });
  }

  onOrder() {
    if (this.items.length === 0) return;
    
    const user = this.auth.getUser();
    if (!user) {
      this.toast.show('Veuillez vous connecter pour commander', 'warning');
      this.router.navigate(['/login']);
      return;
    }

    this.loading = true;
    
    const customer = {
      id: user.id, // Keep as string (UUID) for Keycloak users
      nom: user.name,
      email: user.email,
      telephone: '',
      adresse: ''
    };

    // 1) S'assurer que le client existe localement dans la bdd order-invoice
    this.customerSvc.ensureInOrderService(customer).pipe(
      switchMap((c: any) => {
        // 2) Grouper les articles par entreprise (tenantId)
        const groups = new Map<string, typeof this.items>();
        for (const item of this.items) {
          const tId = item.product.tenantId || 'default-tenant';
          if (!groups.has(tId)) groups.set(tId, []);
          groups.get(tId)!.push(item);
        }

        // 3) Créer une commande distincte pour chaque entreprise
        const orderObservables: Observable<any>[] = [];
        
        for (const [tId, groupItems] of groups.entries()) {
          const orderFlow = this.orderSvc.create(c.id!, tId).pipe(
            switchMap((order: Order) => {
              // Ajouter les articles un par un pour cette commande
              return from(groupItems).pipe(
                concatMap(i => this.orderSvc.addItem(order.id!, i.product.id!, i.qty)),
                toArray(),
                map(() => order) // retourner la commande finale
              );
            }),
            switchMap((order) => this.invoiceSvc.generate(order.id!)) // générer la facture pour cette commande
          );
          orderObservables.push(orderFlow);
        }

        // Exécuter toutes les commandes (une par entreprise)
        return forkJoin(orderObservables);
      })
    ).subscribe({
      next: (invoices) => {
        console.log('Factures générées:', invoices);
        this.loading = false;
        this.cart.clear();
        this.toast.show('Commandes validées avec succès !', 'success');
        
        // Rediriger vers l'historique des commandes au lieu d'une seule facture car il peut y en avoir plusieurs
        this.router.navigate(['/orders']);
      },
      error: (err) => {
        this.loading = false;
        console.error('Erreur commande:', err);
        this.toast.show('Échec de la commande. Veuillez vérifier le stock.', 'danger');
      }
    });
  }

  update(id: number, qty: number) { this.cart.update(id, Math.max(1, qty || 1)); }
  inc(id: number, qty: number) { this.cart.update(id, Math.max(1, (qty || 1) + 1)); }
  dec(id: number, qty: number) { this.cart.update(id, Math.max(1, (qty || 1) - 1)); }
  remove(id: number) { this.cart.remove(id); }
  clear() { this.cart.clear(); }
  total() { return this.cart.total(); }
}
