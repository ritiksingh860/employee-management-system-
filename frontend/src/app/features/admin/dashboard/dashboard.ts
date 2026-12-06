import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { EmployeeService, DashboardSummary } from '../../../core/services/employee.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  standalone: true,
  imports: [RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit {
  private readonly employees = inject(EmployeeService);
  readonly auth = inject(AuthService);
  summary: DashboardSummary | null = null;
  loading = true;

  ngOnInit(): void {
    this.employees.dashboard().subscribe({
      next: value => { this.summary = value; this.loading = false; },
      error: () => this.loading = false
    });
  }

  logout(): void {
    this.auth.logout();
  }
}
