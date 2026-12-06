import { Component, inject, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { EmployeeService, PagedEmployees } from '../../../core/services/employee.service';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  standalone: true,
  imports: [RouterLink, FormsModule],
  templateUrl: './employee-list.html',
  styleUrl: './employee-list.css'
})
export class EmployeeListComponent implements OnInit {
  private readonly employees = inject(EmployeeService);
  readonly auth = inject(AuthService);
  page: PagedEmployees | null = null;
  search = '';
  department = '';
  currentPage = 0;
  loading = true;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.employees.search(this.search, this.department, this.currentPage).subscribe({
      next: value => { this.page = value; this.loading = false; },
      error: () => this.loading = false
    });
  }

  delete(id: number): void {
    if (!window.confirm('Delete this employee and their viewer account?')) return;
    this.employees.delete(id).subscribe(() => this.load());
  }

  pages(): number[] {
    return this.page ? Array.from({ length: this.page.totalPages }, (_, i) => i) : [];
  }

  goTo(page: number): void {
    this.currentPage = page;
    this.load();
  }

  logout(): void {
    this.auth.logout();
  }
}
