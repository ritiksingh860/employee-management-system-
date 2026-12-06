import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Employee } from '../models/employee.model';

export interface PagedEmployees {
  content: Employee[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface DashboardSummary {
  totalEmployees: number;
  activeEmployees: number;
  inactiveEmployees: number;
  departmentCount: number;
}

@Injectable({ providedIn: 'root' })
export class EmployeeService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/admin';

  dashboard(): Observable<DashboardSummary> {
    return this.http.get<DashboardSummary>(`${this.baseUrl}/dashboard`);
  }

  search(search: string, department: string, page: number, size = 10): Observable<PagedEmployees> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', 'id,desc');
    if (search) params = params.set('search', search);
    if (department) params = params.set('department', department);
    return this.http.get<PagedEmployees>(`${this.baseUrl}/employees/search`, { params });
  }

  get(id: number): Observable<Employee> {
    return this.http.get<Employee>(`${this.baseUrl}/employees/${id}`);
  }

  create(employee: Partial<Employee>): Observable<{ success: boolean; data: Employee }> {
    return this.http.post<{ success: boolean; data: Employee }>(`${this.baseUrl}/employees`, employee);
  }

  update(id: number, employee: Partial<Employee>): Observable<{ success: boolean; data: Employee }> {
    return this.http.put<{ success: boolean; data: Employee }>(`${this.baseUrl}/employees/${id}`, employee);
  }

  delete(id: number): Observable<{ success: boolean }> {
    return this.http.delete<{ success: boolean }>(`${this.baseUrl}/employees/${id}`);
  }
}
