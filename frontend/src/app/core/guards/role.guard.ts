import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const roleGuard = (allowedRole: 'ROLE_ADMIN' | 'ROLE_VIEWER'): CanActivateFn =>
  () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    return auth.role === allowedRole || router.createUrlTree(['/login']);
  };
