import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError } from 'rxjs';
import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  const url = request.url;

  const publicRequest =
    url.includes('/api/auth/login') ||
    url.includes('/api/users/register') ||
    (request.method === 'GET' && (
      url.includes('/api/activities') ||
      url.includes('/api/categories') ||
      url.includes('/api/weather') ||
      url.includes('/api/opentripmap')
    ));

  if (!publicRequest && auth.isAuthenticated()) {
    request = request.clone({
      setHeaders: { Authorization: `Bearer ${auth.token}` }
    });
  }

  return next(request).pipe(
    catchError(error => {
      if (error.status === 401 && !url.includes('/api/auth/login')) {
        auth.logout();
        if (router.url !== '/login') {
          router.navigate(['/login'], { queryParams: { session: 'expired' } });
        }
      }
      throw error;
    })
  );
};
