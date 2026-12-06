import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { LoginRequest, LoginResponse } from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly apiUrl = '/api';

  login(credentials: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.apiUrl}/auth/login`, credentials).pipe(
      tap(response => {
        localStorage.setItem('ems_token', response.accessToken);
        localStorage.setItem('ems_user', JSON.stringify({
          username: response.username,
          role: response.role
        }));
      })
    );
  }

  logout(): void {
    localStorage.removeItem('ems_token');
    localStorage.removeItem('ems_user');
    void this.router.navigate(['/login']);
  }

  get token(): string | null {
    return localStorage.getItem('ems_token');
  }

  get role(): string | null {
    const user = this.user;
    return user?.role ?? null;
  }

  get isAuthenticated(): boolean {
    return !!this.token;
  }

  private get user(): { username: string; role: string } | null {
    const value = localStorage.getItem('ems_user');
    return value ? JSON.parse(value) : null;
  }
}
