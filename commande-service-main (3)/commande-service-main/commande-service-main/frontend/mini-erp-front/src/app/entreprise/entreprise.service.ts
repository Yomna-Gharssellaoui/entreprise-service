import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { tap } from 'rxjs/operators';
import { environment } from '../../environments/environment';

export interface Entreprise {
  id?: number;
  nom: string;
  email: string;
  telephone?: string;
  adresse?: string;
  secteurActivite?: string;
  tenantId: string;
  active: boolean;
  createdAt?: string;
}

@Injectable({
  providedIn: 'root'
})
export class EntrepriseService {
  // Utilise l'API Gateway URL depuis l'environnement
  // Use the full entreprise API URL directly from environment
  private apiUrl = environment.api.entreprise;
  
  private entreprisesSubject = new BehaviorSubject<Entreprise[]>([]);
  public entreprises$ = this.entreprisesSubject.asObservable();

  private loadingSubject = new BehaviorSubject<boolean>(false);
  public loading$ = this.loadingSubject.asObservable();

  private errorSubject = new BehaviorSubject<string>('');
  public error$ = this.errorSubject.asObservable();

  constructor(private http: HttpClient) {}

  /**
   * Get all enterprises
   */
  getEntreprises(): Observable<Entreprise[]> {
    this.loadingSubject.next(true);
    return this.http.get<Entreprise[]>(this.apiUrl).pipe(
      tap(
        (data) => {
          this.entreprisesSubject.next(data);
          this.loadingSubject.next(false);
        },
        (error) => {
          this.errorSubject.next('Error loading enterprises');
          this.loadingSubject.next(false);
        }
      )
    );
  }

  /**
   * Get a single enterprise by ID
   */
  getEntrepriseById(id: number): Observable<Entreprise> {
    return this.http.get<Entreprise>(`${this.apiUrl}/${id}`);
  }

  /**
   * Create a new enterprise
   */
  createEntreprise(entreprise: Entreprise): Observable<Entreprise> {
    this.loadingSubject.next(true);
    return this.http.post<Entreprise>(this.apiUrl, entreprise).pipe(
      tap(
        (newEntreprise) => {
          const currentEntreprises = this.entreprisesSubject.value;
          this.entreprisesSubject.next([...currentEntreprises, newEntreprise]);
          this.loadingSubject.next(false);
        },
        (error) => {
          this.errorSubject.next('Error creating enterprise');
          this.loadingSubject.next(false);
        }
      )
    );
  }

  /**
   * Update an existing enterprise
   */
  updateEntreprise(id: number, entreprise: Entreprise): Observable<Entreprise> {
    this.loadingSubject.next(true);
    return this.http.put<Entreprise>(`${this.apiUrl}/${id}`, entreprise).pipe(
      tap(
        (updatedEntreprise) => {
          const currentEntreprises = this.entreprisesSubject.value;
          const index = currentEntreprises.findIndex(e => e.id === id);
          if (index > -1) {
            currentEntreprises[index] = updatedEntreprise;
            this.entreprisesSubject.next([...currentEntreprises]);
          }
          this.loadingSubject.next(false);
        },
        (error) => {
          this.errorSubject.next('Error updating enterprise');
          this.loadingSubject.next(false);
        }
      )
    );
  }

  /**
   * Delete an enterprise
   */
deleteEntreprise(id: number): Observable<void> {
  this.loadingSubject.next(true);
  return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(  // ← added .pipe(
    tap(
      () => {
        const currentEntreprises = this.entreprisesSubject.value.filter(e => e.id !== id);
        this.entreprisesSubject.next(currentEntreprises);
        this.loadingSubject.next(false);
      },
      (error) => {
        this.errorSubject.next('Error deleting enterprise');
        this.loadingSubject.next(false);
      }
    )
  );
}

  /**
   * Clear error message
   */
  clearError(): void {
    this.errorSubject.next('');
  }
}
