import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './services/auth.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, CommonModule],
  template: `
    <header class="topbar">
      <a class="brand" routerLink="/" aria-label="CITY-PULSE Accueil">
        <span class="brand-mark">C</span><span>CITY<span>PULSE</span></span>
      </a>
      <nav>
        <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{exact:true}">Accueil</a>
        <a routerLink="/activities" routerLinkActive="active">Activités</a>
        <a routerLink="/reservations" routerLinkActive="active">Mes réservations</a>
        <a *ngIf="auth.isAuthenticated() && auth.hasRole('ADMIN')" routerLink="/admin" routerLinkActive="active">Administration</a>
        <a *ngIf="auth.isAuthenticated()" routerLink="/login" (click)="auth.logout()">Déconnexion</a>
        <ng-container *ngIf="!auth.isAuthenticated()">
          <a routerLink="/login" routerLinkActive="active">Connexion</a>
          <a routerLink="/register" routerLinkActive="active">Inscription</a>
        </ng-container>
      </nav>
    </header>
    <main><router-outlet /></main>
  `,
  styles: [`
    :host { display: block; min-height: 100vh; }
    .topbar { height: 72px; display:flex; align-items:center; justify-content:space-between; padding:0 5vw; background:rgba(248,250,252,.94); border-bottom:1px solid #e2e8f0; position:sticky; top:0; z-index:1000; backdrop-filter:blur(12px); }
    .brand { display:flex; align-items:center; gap:.65rem; color:#0f172a; text-decoration:none; font-weight:900; letter-spacing:-.04em; }
    .brand > span:last-child span { color:#2563eb; }
    .brand-mark { width:38px; height:38px; display:grid; place-items:center; border-radius:12px; background:#2563eb; color:white; font-size:1.2rem; }
    nav { display:flex; gap:.35rem; }
    nav a { color:#64748b; text-decoration:none; font-weight:700; padding:.7rem .9rem; border-radius:.75rem; }
    nav a.active, nav a:hover { color:#2563eb; background:#eff6ff; }
    main { min-height:calc(100vh - 72px); }
    @media(max-width:640px){ .topbar{height:auto;padding:.75rem 4vw}.brand{font-size:.9rem}.brand-mark{width:34px;height:34px} nav a{font-size:.82rem;padding:.55rem} }
  `]
})
export class AppComponent {
  auth = inject(AuthService);
}
