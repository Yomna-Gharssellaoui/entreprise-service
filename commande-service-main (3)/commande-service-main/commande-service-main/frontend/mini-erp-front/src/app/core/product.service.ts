import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { PRODUCT_API } from './api';
import { Product } from './models';
import { Observable } from 'rxjs';
import { getTenantId } from './session.utils';

@Injectable({ providedIn: 'root' })
export class ProductService {
  constructor(private http: HttpClient) {}

  list(): Observable<Product[]> {
    return this.http.get<Product[]>(`${PRODUCT_API}/products`);
  }

  get(id: number): Observable<Product> {
    return this.http.get<Product>(`${PRODUCT_API}/products/${id}`);
  }

  create(p: Product): Observable<Product> {
    const payload = {
      nom: p.nom,
      prix: p.prix,
      quantiteDisponible: p.quantiteDisponible ?? 0,
      categorie: p.categorie ?? '',
      imageUrl: p.imageUrl ?? null,
      tenantId: p.tenantId || getTenantId(),
    };
    return this.http.post<Product>(`${PRODUCT_API}/products`, payload);
  }

  update(id: number, p: Product): Observable<Product> {
    const payload = {
      nom: p.nom,
      prix: p.prix,
      quantiteDisponible: p.quantiteDisponible ?? 0,
      categorie: p.categorie ?? '',
      imageUrl: p.imageUrl ?? null,
      tenantId: p.tenantId || getTenantId(),
    };
    return this.http.put<Product>(`${PRODUCT_API}/products/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${PRODUCT_API}/products/${id}`);
  }

  search(term?: string, categorie?: string): Observable<Product[]> {
    let params = new HttpParams();
    if (term) params = params.set('term', term);
    if (categorie) params = params.set('categorie', categorie);
    return this.http.get<Product[]>(`${PRODUCT_API}/products/search`, { params });
  }

  uploadImage(id: number, file: File): Observable<Product> {
    const fd = new FormData();
    fd.append('file', file);
    return this.http.post<Product>(`${PRODUCT_API}/products/${id}/image`, fd);
  }

  checkAvailable(id: number, qty: number): Observable<void> {
    return this.http.get<void>(`${PRODUCT_API}/products/${id}/available?qty=${qty}`);
  }
}

