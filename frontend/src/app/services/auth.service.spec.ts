import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { AuthService } from './auth.service';

function jwt(exp: number, role = 'USER'): string {
  const header = btoa(JSON.stringify({ alg: 'HS256', typ: 'JWT' }));
  const payload = btoa(JSON.stringify({ exp, role }));
  return `${header}.${payload}.signature`;
}

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('stores JWT and user after successful login', () => {
    const token = jwt(Math.floor(Date.now() / 1000) + 3600, 'USER');
    service.login('demo@citypulse.tn', 'demo123').subscribe();
    const req = http.expectOne('http://localhost:8080/api/auth/login');
    req.flush({ accessToken: token, tokenType: 'Bearer', expiresIn: 3600,
      user: { id: 1, firstName: 'Demo', lastName: 'User', email: 'demo@citypulse.tn', role: 'USER' } });

    expect(service.isAuthenticated()).toBeTrue();
    expect(service.hasRole('USER')).toBeTrue();
    expect(localStorage.getItem('citypulse.jwt')).toBe(token);
  });

  it('clears JWT and user on logout', () => {
    localStorage.setItem('citypulse.jwt', jwt(Math.floor(Date.now() / 1000) + 3600));
    localStorage.setItem('citypulse.user', JSON.stringify({ id: 1, role: 'USER' }));
    service.logout();

    expect(service.isAuthenticated()).toBeFalse();
    expect(service.user).toBeNull();
  });

  it('detects expired tokens', () => {
    expect(service.isTokenExpired(jwt(Math.floor(Date.now() / 1000) - 10))).toBeTrue();
  });

  it('recovers profile from the authenticated endpoint', () => {
    service.getCurrentUser().subscribe(user => {
      expect(user.email).toBe('demo@citypulse.tn');
      expect(service.user?.email).toBe('demo@citypulse.tn');
    });
    const req = http.expectOne('http://localhost:8080/api/auth/me');
    req.flush({ id: 1, firstName: 'Demo', lastName: 'User', email: 'demo@citypulse.tn', role: 'USER' });
  });
});
