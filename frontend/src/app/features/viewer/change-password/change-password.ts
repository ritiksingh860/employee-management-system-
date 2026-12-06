import { Component, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';

@Component({
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './change-password.html',
  styleUrl: './change-password.css'
})
export class ChangePasswordComponent {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);
  error = '';
  success = '';
  loading = false;

  form = this.fb.nonNullable.group({
    currentPassword: ['', Validators.required],
    newPassword: ['', [
      Validators.required,
      Validators.pattern(/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^A-Za-z0-9]).{12,}$/)
    ]]
  });

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading = true;
    this.error = '';
    this.success = '';
    this.http.put<{ message: string }>(
      '/api/viewer/change-password',
      this.form.getRawValue()
    ).subscribe({
      next: response => {
        this.loading = false;
        this.success = response.message;
        this.form.reset();
      },
      error: error => {
        this.loading = false;
        this.error = error.error?.message || 'Unable to change password';
      }
    });
  }
}
