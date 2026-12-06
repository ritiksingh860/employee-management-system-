import { Component, inject, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { EmployeeService } from '../../../core/services/employee.service';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './employee-form.html',
  styleUrl: './employee-form.css'
})
export class EmployeeFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly employees = inject(EmployeeService);

  id: number | null = null;
  loading = false;
  error = '';
  success = '';

  form = this.fb.nonNullable.group({
    firstName: ['', Validators.required],
    lastName: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    phone: ['', Validators.pattern(/^$|^[0-9+() -]{7,20}$/)],
    department: [''],
    designation: [''],
    salary: [0, Validators.min(0)],
    joiningDate: ['', Validators.required],
    status: this.fb.nonNullable.control<'ACTIVE' | 'INACTIVE'>('ACTIVE', Validators.required)
  });

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.id = Number(id);
      this.loading = true;
      this.employees.get(this.id).subscribe({
        next: employee => {
          this.form.patchValue({ ...employee, salary: employee.salary ?? 0 });
          this.loading = false;
        },
        error: () => { this.error = 'Employee not found'; this.loading = false; }
      });
    }
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading = true;
    this.error = '';
    this.success = '';
    const request = this.id
      ? this.employees.update(this.id, this.form.getRawValue())
      : this.employees.create(this.form.getRawValue());
    request.subscribe({
      next: response => {
        this.loading = false;
        if (!this.id) {
          this.success = `Employee created. Viewer username: ${response.data.username}. Temporary password: ${response.data.initialPassword}`;
        } else {
          void this.router.navigate(['/admin/employees']);
        }
      },
      error: error => {
        this.loading = false;
        this.error = error.error?.message || 'Unable to save employee';
      }
    });
  }
}
