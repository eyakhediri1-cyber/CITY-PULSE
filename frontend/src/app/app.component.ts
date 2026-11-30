import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './services/auth.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, CommonModule],
  template: `
    <div class="ambient ambient-a"></div><div class="ambient ambient-b"></div>
    <header class="topbar">
      <a class="brand" routerLink="/" aria-label="CITY-PULSE Accueil">
        <span class="brand-mark"><i></i></span>
        <span class="brand-name">CITY<span>PULSE</span></span>
      </a>
      <button class="mobile-menu" (click)="menuOpen=!menuOpen" [attr.aria-expanded]="menuOpen" aria-label="Menu">☰</button>
      <nav [class.open]="menuOpen">
        <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{exact:true}" (click)="menuOpen=false"><span>01</span>Accueil</a>
        <a routerLink="/activities" routerLinkActive="active" (click)="menuOpen=false"><span>02</span>Découvrir</a>
        <a routerLink="/places" routerLinkActive="active" (click)="menuOpen=false"><span>03</span>Monde</a>
        <a routerLink="/reservations" routerLinkActive="active" (click)="menuOpen=false"><span>04</span>Réservations</a>
        <a *ngIf="auth.isAuthenticated() && auth.hasRole('ADMIN')" routerLink="/admin" routerLinkActive="active" (click)="menuOpen=false"><span>05</span>Console</a>
        <a class="nav-account" *ngIf="!auth.isAuthenticated()" routerLink="/login" (click)="menuOpen=false">Connexion</a>
        <a class="nav-account" *ngIf="!auth.isAuthenticated()" routerLink="/register" (click)="menuOpen=false">Rejoindre</a>
        <a class="nav-account" *ngIf="auth.isAuthenticated()" routerLink="/login" (click)="auth.logout(); menuOpen=false">Quitter</a>
      </nav>
      <div class="account">
        <ng-container *ngIf="auth.isAuthenticated(); else guest">
          <button class="profile" routerLink="/reservations"><b>{{ auth.user?.firstName?.charAt(0) || 'U' }}</b><span>{{ auth.user?.firstName }}<small>{{ auth.user?.role }}</small></span></button>
          <button class="logout" (click)="auth.logout(); menuOpen=false" routerLink="/login">Quitter</button>
        </ng-container>
        <ng-template #guest><a class="login" routerLink="/login">Connexion</a><a class="join" routerLink="/register">Rejoindre <b>↗</b></a></ng-template>
      </div>
    </header>
    <main><router-outlet /></main>
  `,
  styles: [`
    :host{display:block;min-height:100vh}.ambient{position:fixed;border-radius:50%;filter:blur(100px);pointer-events:none;z-index:-1}.ambient-a{width:28rem;height:28rem;background:rgba(56,107,255,.09);top:-10rem;right:8%}.ambient-b{width:24rem;height:24rem;background:rgba(139,92,255,.07);bottom:-12rem;left:-8rem}
    .topbar{height:78px;padding:0 4.5vw;display:flex;align-items:center;justify-content:space-between;position:fixed;inset:0 0 auto;z-index:1000;border-bottom:1px solid rgba(160,171,196,.1);background:rgba(5,8,22,.72);backdrop-filter:blur(18px)}
    .brand{display:flex;align-items:center;gap:.75rem;text-decoration:none;color:var(--text)}.brand-mark{width:39px;height:39px;border:1px solid rgba(0,229,255,.4);border-radius:12px;display:grid;place-items:center;position:relative;box-shadow:inset 0 0 18px rgba(0,229,255,.08)}.brand-mark i{width:17px;height:17px;border:2px solid var(--cyan);border-radius:6px;transform:rotate(45deg);box-shadow:0 0 15px rgba(0,229,255,.5)}.brand-name{font-size:.96rem;font-weight:900;letter-spacing:.12em}.brand-name span{color:var(--cyan)}
    nav{display:flex;align-items:center;gap:.15rem}nav a{height:78px;padding:0 1.1rem;display:flex;align-items:center;gap:.45rem;color:var(--muted);text-decoration:none;font-size:.82rem;font-weight:750;position:relative;transition:.25s}nav a span{font-size:.58rem;color:#5d6882}nav a::after{content:"";position:absolute;height:2px;left:1.1rem;right:1.1rem;bottom:0;background:var(--cyan);transform:scaleX(0);box-shadow:0 0 16px var(--cyan);transition:.25s}nav a:hover,nav a.active{color:var(--text)}nav a.active::after{transform:scaleX(1)}
    .nav-account{display:none}.account{display:flex;align-items:center;gap:.55rem}.account a{color:var(--text);text-decoration:none;font-size:.78rem;font-weight:800}.login{padding:.72rem .9rem}.join{padding:.72rem 1rem;border:1px solid rgba(0,229,255,.28);border-radius:10px;background:rgba(0,229,255,.06)}.join b{color:var(--cyan);margin-left:.35rem}.profile{border:0;background:transparent;color:var(--text);display:flex;align-items:center;gap:.55rem}.profile b{width:35px;height:35px;border-radius:10px;background:linear-gradient(135deg,var(--blue),var(--violet));display:grid;place-items:center}.profile span{text-align:left;font-size:.75rem;font-weight:800}.profile small{display:block;color:var(--cyan);font-size:.55rem;margin-top:.12rem}.logout{border:0;background:transparent;color:var(--muted);font-size:.72rem}.mobile-menu{display:none}
    main{padding-top:78px;min-height:100vh}
    @media(max-width:980px){.topbar{padding:0 4vw}.brand-name{display:none}nav a{padding:0 .7rem}nav a span{display:none}}
    @media(max-width:720px){.topbar{height:68px}.brand-name{display:block}.mobile-menu{display:grid;place-items:center;width:40px;height:40px;margin-left:auto;border:1px solid var(--line);border-radius:10px;background:var(--surface);color:var(--text)}nav{display:none;position:absolute;top:68px;left:4vw;right:4vw;padding:.55rem;border:1px solid var(--line);border-radius:14px;background:rgba(5,8,22,.96);box-shadow:0 20px 50px rgba(0,0,0,.4)}nav.open{display:grid}nav a{height:52px;border-radius:8px}nav a::after{display:none}.nav-account{display:flex}.account{display:none}main{padding-top:68px}}

    /* CITY PULSE / holographic command-shell */
    .topbar{height:76px;padding-inline:clamp(1rem,4vw,4.5rem);background:linear-gradient(90deg,rgba(3,8,22,.9),rgba(7,15,35,.72),rgba(3,8,22,.9));border-bottom:1px solid rgba(80,226,255,.2);box-shadow:0 10px 40px rgba(0,0,0,.22),0 1px 22px rgba(0,221,255,.045);}
    .topbar::after{content:"";position:absolute;left:0;right:0;bottom:-1px;height:1px;background:linear-gradient(90deg,transparent,rgba(0,229,255,.55),rgba(139,92,255,.55),transparent);pointer-events:none}
    .brand-mark{border-radius:11px;transform:rotate(0deg);box-shadow:0 0 22px rgba(0,229,255,.13),inset 0 0 18px rgba(0,229,255,.12)}
    .brand-mark::before{content:"";position:absolute;inset:-5px;border:1px solid rgba(0,229,255,.12);border-radius:14px;transform:rotate(45deg)}
    nav{padding:5px;border:1px solid rgba(110,210,255,.1);border-radius:14px;background:rgba(8,17,38,.42);box-shadow:inset 0 0 24px rgba(0,229,255,.025)}
    nav a{height:44px;padding-inline:1rem;border-radius:9px;font-size:.76rem;letter-spacing:.025em}
    nav a::after{left:22%;right:22%;bottom:1px;height:1px;border-radius:4px;background:linear-gradient(90deg,transparent,var(--cyan),transparent);box-shadow:0 0 12px var(--cyan)}
    nav a.active{background:linear-gradient(135deg,rgba(0,229,255,.12),rgba(94,111,255,.09));box-shadow:inset 0 0 18px rgba(0,229,255,.04)}
    .join{border-color:rgba(0,229,255,.38);background:linear-gradient(135deg,rgba(0,229,255,.12),rgba(139,92,255,.12));box-shadow:0 0 24px rgba(0,229,255,.08);transition:transform .25s,box-shadow .25s}
    .join:hover{transform:translateY(-2px);box-shadow:0 0 28px rgba(0,229,255,.2)}
    .profile b{border:1px solid rgba(0,229,255,.35);box-shadow:0 0 20px rgba(0,229,255,.16)}
    @media(max-width:980px){nav{border:0;background:transparent;box-shadow:none}}
    @media(max-width:720px){nav{border:1px solid rgba(0,229,255,.22);background:rgba(4,10,25,.97);box-shadow:0 24px 70px rgba(0,0,0,.55),0 0 35px rgba(0,229,255,.08)}nav a.active{background:rgba(0,229,255,.09)}}
  `]
})
export class AppComponent {
  auth = inject(AuthService);
  menuOpen = false;
}
