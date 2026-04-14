import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class DocumentsApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/documents`;

  downloadTeamSheet(teamId: string): Observable<HttpResponse<Blob>> {
    return this.http.get(`${this.baseUrl}/teams/${teamId}/sheet.pdf`, {
      responseType: 'blob',
      observe: 'response',
    });
  }

  downloadPlanning(teamId?: string): Observable<HttpResponse<Blob>> {
    const params = teamId ? { teamId } : undefined;
    return this.http.get(`${this.baseUrl}/assignments/planning.pdf`, {
      params,
      responseType: 'blob',
      observe: 'response',
    });
  }

  downloadWorkloadReport(): Observable<HttpResponse<Blob>> {
    return this.http.get(`${this.baseUrl}/reports/workload.pdf`, {
      responseType: 'blob',
      observe: 'response',
    });
  }

  exportAssignments(format: 'excel' | 'csv' = 'excel'): Observable<HttpResponse<Blob>> {
    return this.http.get(`${this.baseUrl}/assignments/export`, {
      params: { format },
      responseType: 'blob',
      observe: 'response',
    });
  }
}
