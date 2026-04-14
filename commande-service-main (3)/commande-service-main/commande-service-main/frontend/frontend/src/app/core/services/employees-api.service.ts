import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Employee, EmployeePayload, EmployeeTokenResponse } from '../models/employee.model';

@Injectable({ providedIn: 'root' })
export class EmployeesApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/employees`;

  list(): Observable<Employee[]> {
    return this.http.get<Employee[]>(this.baseUrl);
  }

  listAssignable(): Observable<Employee[]> {
    return this.http.get<Employee[]>(`${this.baseUrl}/assignable`);
  }

  findOne(id: string): Observable<Employee> {
    return this.http.get<Employee>(`${this.baseUrl}/${id}`);
  }

  create(payload: EmployeePayload): Observable<EmployeeTokenResponse> {
    return this.http.post<EmployeeTokenResponse>(this.baseUrl, payload);
  }

  update(id: string, payload: Partial<EmployeePayload>): Observable<Employee> {
    return this.http.put<Employee>(`${this.baseUrl}/${id}`, payload);
  }

  remove(id: string): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }

  generateToken(id: string): Observable<EmployeeTokenResponse> {
    return this.http.post<EmployeeTokenResponse>(`${this.baseUrl}/${id}/token`, {});
  }
}
