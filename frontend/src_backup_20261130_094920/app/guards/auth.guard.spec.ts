import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter, Router } from '@angular/router';
import { authGuard } from './auth.guard';
import { AuthService } from '../services/auth.service';

function jwt(exp: number): string {
  return `${btoa('{}')}.${btoa(JSON.stringify({ exp }))}.signature`;
}

describe('authGuard', () => {
  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideRouter([])] });
  });

  it('redirects unauthenticated users to login', () => {
    const result = TestBed.runInInjectionContext(() => authGuard({} as any, { url: '/reservations' } as any));
    expect((result as any).toString()).toContain('login');
  });

  it('allows authenticated users', () => {
    localStorage.setItem('citypulse.jwt', jwt(Math.floor(Date.now() / 1000) + 3600));
    localStorage.setItem('citypulse.user', JSON.stringify({ id: 1, role: 'USER' }));
    const result = TestBed.runInInjectionContext(() => authGuard({} as any, { url: '/reservations' } as any));
    expect(result).toBeTrue();
  });
});
