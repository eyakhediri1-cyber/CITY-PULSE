import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const adminGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (!auth.isAuthenticated()) {
    auth.logout();
    return router.createUrlTree(['/login'], {
      queryParams: { session: 'required', returnUrl: state.url }
    });
  }

  if (auth.hasRole('ADMIN')) return true;

  return router.createUrlTree(['/'], { queryParams: { error: 'forbidden' } });
};
