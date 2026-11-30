import { TestBed } from '@angular/core/testing';
import { provideHttpClient, withInterceptors, HttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from '../services/auth.service';
import { Component } from '@angular/core';

function jwt(exp: number): string {
  return `${btoa(JSON.stringify({ alg: 'HS256' }))}.${btoa(JSON.stringify({ exp }))}.signature`;
}

describe('authInterceptor', () => {
  let http: HttpClient;
  let testing: HttpTestingController;
  let auth: AuthService;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        provideRouter([{ path: 'login', component: DummyLoginComponent }])
      ]
    });
    http = TestBed.inject(HttpClient);
    testing = TestBed.inject(HttpTestingController);
    auth = TestBed.inject(AuthService);
  });

  afterEach(() => testing.verify());

  it('adds Bearer token to protected requests', () => {
    localStorage.setItem('citypulse.jwt', jwt(Math.floor(Date.now() / 1000) + 3600));
    http.get('http://localhost:8080/api/reservations/me').subscribe();
    const req = testing.expectOne('http://localhost:8080/api/reservations/me');
    expect(req.request.headers.get('Authorization')).toBe(`Bearer ${auth.token}`);
    req.flush({ content: [] });
  });

  it('does not add Bearer token to public requests', () => {
    localStorage.setItem('citypulse.jwt', jwt(Math.floor(Date.now() / 1000) + 3600));
    http.get('http://localhost:8080/api/activities').subscribe();
    const req = testing.expectOne('http://localhost:8080/api/activities');
    expect(req.request.headers.has('Authorization')).toBeFalse();
    req.flush({ content: [] });
  });

  it('logs out and redirects after a protected 401', () => {
    localStorage.setItem('citypulse.jwt', jwt(Math.floor(Date.now() / 1000) + 3600));
    localStorage.setItem('citypulse.user', JSON.stringify({ id: 1, role: 'USER' }));
    http.get('http://localhost:8080/api/reservations/me').subscribe({ error: () => {} });
    const req = testing.expectOne('http://localhost:8080/api/reservations/me');
    req.flush({ message: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });

    expect(auth.isAuthenticated()).toBeFalse();
  });
});

@Component({ standalone: true, template: '' })
class DummyLoginComponent {}
