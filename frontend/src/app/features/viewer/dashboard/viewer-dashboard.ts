import { Component, inject, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { Profile } from '../../../core/models/employee.model';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  standalone: true,
  imports: [RouterLink],
  templateUrl: './viewer-dashboard.html',
  styleUrl: './viewer-dashboard.css'
})
export class ViewerDashboardComponent implements OnInit {
  private readonly http = inject(HttpClient);
  readonly auth = inject(AuthService);
  profile: Profile | null = null;
  loading = true;
  error = '';

  ngOnInit(): void {
    this.http.get<Profile>('/api/viewer/profile').subscribe({
      next: profile => { this.profile = profile; this.loading = false; },
      error: error => {
        this.error = error.error?.message || 'Unable to load profile';
        this.loading = false;
      }
    });
  }

  logout(): void {
    this.auth.logout();
  }
}
