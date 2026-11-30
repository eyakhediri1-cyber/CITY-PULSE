import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { adminGuard } from './admin.guard';

function jwt(exp: number): string {
  return `${btoa('{}')}.${btoa(JSON.stringify({ exp }))}.signature`;
}

function loginAs(role: 'USER' | 'ADMIN') {
  localStorage.setItem('citypulse.jwt', jwt(Math.floor(Date.now() / 1000) + 3600));
  localStorage.setItem('citypulse.user', JSON.stringify({ id: 1, role }));
}

describe('adminGuard', () => {
  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideRouter([])] });
  });

  it('rejects USER access to an admin route', () => {
    loginAs('USER');
    const result = TestBed.runInInjectionContext(() => adminGuard({} as any, { url: '/admin' } as any));
    expect(result).not.toBeTrue();
  });

  it('allows ADMIN access', () => {
    loginAs('ADMIN');
    const result = TestBed.runInInjectionContext(() => adminGuard({} as any, { url: '/admin' } as any));
    expect(result).toBeTrue();
  });

  it('redirects unauthenticated users', () => {
    const result = TestBed.runInInjectionContext(() => adminGuard({} as any, { url: '/admin' } as any));
    expect(result).not.toBeTrue();
  });
});
