import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { FOURNISSEUR_API } from './api';
import { Fournisseur } from './models';

@Injectable({ providedIn: 'root' })
export class FournisseurService {
  private readonly base = `${FOURNISSEUR_API}/fournisseurs`;

  constructor(private http: HttpClient) {}

  list(): Observable<Fournisseur[]> {
    return this.http.get<Fournisseur[]>(this.base);
  }

  get(id: number): Observable<Fournisseur> {
    return this.http.get<Fournisseur>(`${this.base}/${id}`);
  }

  create(f: Fournisseur): Observable<Fournisseur> {
    return this.http.post<Fournisseur>(this.base, f);
  }

  update(id: number, f: Fournisseur): Observable<Fournisseur> {
    return this.http.put<Fournisseur>(`${this.base}/${id}`, f);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
