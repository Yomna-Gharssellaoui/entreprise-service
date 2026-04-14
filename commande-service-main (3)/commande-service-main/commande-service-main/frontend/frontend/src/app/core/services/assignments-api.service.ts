import { inject, Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Assignment, AssignmentPayload } from '../models/assignment.model';

@Injectable({ providedIn: 'root' })
export class AssignmentsApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/assignments`;

  list(filters?: { teamId?: string; employeeId?: string }): Observable<Assignment[]> {
    let params = new HttpParams();
    if (filters?.teamId) {
      params = params.set('teamId', filters.teamId);
    }
    if (filters?.employeeId) {
      params = params.set('employeeId', filters.employeeId);
    }
    return this.http.get<Assignment[]>(this.baseUrl, { params });
  }

  findOne(id: string): Observable<Assignment> {
    return this.http.get<Assignment>(`${this.baseUrl}/${id}`);
  }

  create(payload: AssignmentPayload): Observable<Assignment> {
    return this.http.post<Assignment>(this.baseUrl, payload);
  }

  update(id: string, payload: Partial<AssignmentPayload>): Observable<Assignment> {
    return this.http.patch<Assignment>(`${this.baseUrl}/${id}`, payload);
  }

  remove(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
