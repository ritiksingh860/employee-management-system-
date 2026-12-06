import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { roleGuard } from './core/guards/role.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login').then(m => m.LoginComponent)
  },
  {
    path: 'admin/dashboard',
    canActivate: [authGuard, roleGuard('ROLE_ADMIN')],
    loadComponent: () => import('./features/admin/dashboard/dashboard').then(m => m.DashboardComponent)
  },
  {
    path: 'admin/employees',
    canActivate: [authGuard, roleGuard('ROLE_ADMIN')],
    loadComponent: () => import('./features/admin/employee-list/employee-list').then(m => m.EmployeeListComponent)
  },
  {
    path: 'admin/employees/new',
    canActivate: [authGuard, roleGuard('ROLE_ADMIN')],
    loadComponent: () => import('./features/admin/employee-form/employee-form').then(m => m.EmployeeFormComponent)
  },
  {
    path: 'admin/employees/:id/edit',
    canActivate: [authGuard, roleGuard('ROLE_ADMIN')],
    loadComponent: () => import('./features/admin/employee-form/employee-form').then(m => m.EmployeeFormComponent)
  },
  {
    path: 'admin/employees/:id',
    canActivate: [authGuard, roleGuard('ROLE_ADMIN')],
    loadComponent: () => import('./features/admin/employee-details/employee-details').then(m => m.EmployeeDetailsComponent)
  },
  {
    path: 'viewer/dashboard',
    canActivate: [authGuard, roleGuard('ROLE_VIEWER')],
    loadComponent: () => import('./features/viewer/dashboard/viewer-dashboard').then(m => m.ViewerDashboardComponent)
  },
  {
    path: 'viewer/change-password',
    canActivate: [authGuard, roleGuard('ROLE_VIEWER')],
    loadComponent: () => import('./features/viewer/change-password/change-password').then(m => m.ChangePasswordComponent)
  },
  { path: '**', redirectTo: 'login' }
];
