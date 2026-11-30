import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { ApiService, Activity, Category } from '../../services/api.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <section class="hero">
      <div class="city-grid"></div>
      <div class="particles" aria-hidden="true"><i *ngFor="let p of particles"></i></div>
      <div class="hero-copy">
        <div class="status"><span></span> Tunisie · réseau CITY-PULSE actif</div>
        <h1>Explorez la ville.<br><em>Vivez l'instant.</em></h1>
        <p>Découvrez les expériences qui donnent une nouvelle fréquence à votre quotidien.</p>
        <div class="hero-actions">
          <a class="primary" routerLink="/activities">Explorer les activités <span>↗</span></a>
          <button class="secondary" (click)="focusSearch()">Trouver une expérience</button>
        </div>
      </div>
      <div class="hero-signal">
        <div class="signal-ring ring-a"></div><div class="signal-ring ring-b"></div>
        <div class="weather-orb">
          <div class="orb-top"><span>{{ weather?.condition || 'LIVE' }}</span><small>Sousse</small></div>
          <strong>{{ weather?.current?.temperature_2m != null ? weather?.current?.temperature_2m + '°' : '—°' }}</strong>
          <div class="weather-bars"><i></i><i></i><i></i><i></i><i></i></div>
        </div>
      </div>
      <div class="hero-search">
        <label for="home-search">RECHERCHE</label>
        <div><input id="home-search" [(ngModel)]="query" (keyup.enter)="search()" placeholder="Ville, activité, expérience…"><button (click)="search()" aria-label="Rechercher">⌁</button></div>
      </div>
    </section>

    <section class="category-section">
      <div class="section-kicker"><span>01</span> Univers urbains</div>
      <div class="category-track"><button *ngFor="let category of categories; let i=index" [routerLink]="['/activities']" [queryParams]="{category:category.id}"><b>{{ category.icon }}</b><span>{{ category.name }}</span><small>0{{i+1}}</small></button></div>
    </section>

    <section class="popular">
      <div class="section-heading"><div><span>02 / À découvrir</span><h2>Expériences en <em>live</em></h2></div><a routerLink="/activities">Voir le catalogue <b>→</b></a></div>
      <div class="activity-grid" *ngIf="activities.length; else loadingCards">
        <article *ngFor="let activity of activities; let i=index" [routerLink]="['/activities', activity.id]" [style.animation-delay]="i*.08+'s'">
          <div class="activity-image" [style.backgroundImage]="'linear-gradient(180deg, rgba(5,8,22,.05), rgba(5,8,22,.92)), url('+(activity.imageUrl||'')+')'"><div class="card-meta"><span>{{ activity.category.icon }} {{ activity.category.name }}</span><small>{{activity.availablePlaces}} places</small></div></div>
          <div class="activity-info"><div><h3>{{activity.title}}</h3><p>⌖ {{activity.location}}</p></div><strong>{{activity.price}} <small>DT</small></strong></div>
        </article>
      </div>
      <ng-template #loadingCards><div class="activity-grid"><article class="skeleton" *ngFor="let n of [1,2,3]"></article></div></ng-template>
    </section>

    <section class="city-discovery">
      <div class="city-orb"><div class="orb-core"></div><span>NORD</span><b>TUNISIE</b></div>
      <div class="discovery-copy"><span>03 / City intelligence</span><h2>Chaque ville cache une nouvelle fréquence.</h2><p>Explorez des lieux, des communautés et des expériences sélectionnées autour de vous.</p><a routerLink="/activities">Ouvrir la carte <b>↗</b></a></div>
    </section>

    <footer><a class="brand" routerLink="/"><span class="brand-name">CITY<span>PULSE</span></span></a><p>Urban experiences, precisely connected.</p><div><a routerLink="/activities">Activités</a><a routerLink="/reservations">Réservations</a><a routerLink="/login">Compte</a></div></footer>
  `,
  styles: [`
    :host{display:block}.hero{min-height:calc(100vh - 78px);position:relative;overflow:hidden;padding:8vw 7vw 5vw;display:grid;grid-template-columns:1.18fr .82fr;align-items:center;background:linear-gradient(115deg,rgba(5,8,22,.96) 0%,rgba(5,8,22,.72) 52%,rgba(5,8,22,.35)),url('https://images.unsplash.com/photo-1518005020951-eccb494ad742?auto=format&fit=crop&w=1800&q=85') center/cover}.hero::after{content:"";position:absolute;inset:auto 0 0;height:9rem;background:linear-gradient(transparent,var(--bg))}.city-grid{position:absolute;inset:0;background-image:linear-gradient(rgba(56,107,255,.07) 1px,transparent 1px),linear-gradient(90deg,rgba(56,107,255,.07) 1px,transparent 1px);background-size:48px 48px;mask-image:linear-gradient(90deg,black,transparent 80%);animation:grid-drift 18s linear infinite}.particles i{position:absolute;width:3px;height:3px;border-radius:50%;background:var(--cyan);box-shadow:0 0 12px var(--cyan);opacity:.7;animation:particle 8s linear infinite}.particles i:nth-child(1){left:8%;top:22%;animation-delay:-2s}.particles i:nth-child(2){left:43%;top:18%;animation-delay:-5s}.particles i:nth-child(3){left:72%;top:38%;animation-delay:-1s}.particles i:nth-child(4){left:86%;top:68%;animation-delay:-6s}.particles i:nth-child(5){left:57%;top:82%;animation-delay:-3s}
    .hero-copy{position:relative;z-index:2;animation:reveal-up .85s cubic-bezier(.22,1,.36,1) both}.status{display:inline-flex;align-items:center;gap:.55rem;color:#c6cfe4;font-size:.68rem;text-transform:uppercase;letter-spacing:.16em;border:1px solid var(--line);border-radius:999px;padding:.55rem .8rem;background:rgba(5,8,22,.5);backdrop-filter:blur(12px)}.status span{width:7px;height:7px;border-radius:50%;background:#55e6a5;box-shadow:0 0 14px #55e6a5}.hero h1{margin:1.4rem 0 1rem;max-width:760px;font-size:clamp(3.6rem,7vw,7.6rem);line-height:.88;letter-spacing:-.07em;text-wrap:balance}.hero h1 em{font-style:normal;background:linear-gradient(90deg,var(--cyan),#86a4ff 55%,var(--violet));background-clip:text;-webkit-text-fill-color:transparent}.hero-copy>p{max-width:580px;font-size:clamp(1rem,1.5vw,1.22rem);line-height:1.75;color:var(--muted)}.hero-actions{display:flex;gap:.75rem;margin-top:2rem}.primary,.secondary{min-height:54px;border-radius:12px;padding:.15rem 1.2rem;display:inline-flex;align-items:center;justify-content:center;text-decoration:none;font-weight:850}.primary{background:linear-gradient(135deg,var(--blue),var(--violet));color:white;gap:1.5rem;box-shadow:0 14px 45px rgba(56,107,255,.24);transition:.25s}.primary span{width:28px;height:28px;border-radius:8px;display:grid;place-items:center;background:rgba(255,255,255,.14)}.primary:hover{transform:translateY(-3px);box-shadow:0 18px 55px rgba(56,107,255,.38)}.secondary{border:1px solid var(--line);background:rgba(11,18,37,.5);color:var(--text);backdrop-filter:blur(12px)}
    .hero-signal{position:relative;z-index:2;height:420px;display:grid;place-items:center;animation:reveal-up 1s .15s cubic-bezier(.22,1,.36,1) both}.signal-ring{position:absolute;border-radius:50%;border:1px solid rgba(0,229,255,.14);animation:ring-spin 18s linear infinite}.ring-a{width:330px;height:330px}.ring-b{width:390px;height:390px;border-style:dashed;animation-duration:28s;animation-direction:reverse}.weather-orb{width:250px;height:250px;border-radius:50%;display:flex;flex-direction:column;justify-content:center;align-items:center;background:radial-gradient(circle at 50% 40%,rgba(56,107,255,.24),rgba(11,18,37,.88) 68%);border:1px solid rgba(0,229,255,.24);box-shadow:0 0 70px rgba(56,107,255,.16),inset 0 0 50px rgba(0,229,255,.06);backdrop-filter:blur(12px)}.orb-top{text-align:center}.orb-top span{display:block;color:var(--cyan);font-size:.68rem;text-transform:uppercase;letter-spacing:.16em}.orb-top small{color:var(--muted)}.weather-orb>strong{font-size:4.6rem;line-height:1;margin:.35rem}.weather-bars{height:25px;display:flex;align-items:center;gap:4px}.weather-bars i{width:3px;height:8px;border-radius:3px;background:var(--cyan);animation:wave 1.4s ease-in-out infinite}.weather-bars i:nth-child(2){height:16px}.weather-bars i:nth-child(3){height:24px}.weather-bars i:nth-child(4){height:13px}.weather-bars i:nth-child(5){height:7px}
    .hero-search{position:absolute;z-index:4;bottom:2.2rem;left:7vw;width:min(620px,86vw);border:1px solid var(--line);border-radius:14px;padding:.55rem .55rem .55rem 1rem;background:rgba(7,11,25,.78);backdrop-filter:blur(18px)}.hero-search label{display:block;font-size:.55rem;color:var(--cyan);letter-spacing:.16em;margin-bottom:.3rem}.hero-search div{display:grid;grid-template-columns:1fr 44px}.hero-search input{border:0;outline:0;background:transparent;color:white;padding:.35rem 0}.hero-search button{height:44px;border:0;border-radius:10px;color:white;background:linear-gradient(135deg,var(--blue),var(--violet));font-size:1.2rem}
    .category-section,.popular,.city-discovery{max-width:1180px;margin:auto}.category-section{padding:5.5rem 4vw}.section-kicker{color:var(--muted);font-size:.68rem;text-transform:uppercase;letter-spacing:.16em;margin-bottom:1.2rem}.section-kicker span{color:var(--cyan);margin-right:.7rem}.category-track{display:grid;grid-template-columns:repeat(5,1fr);gap:.65rem}.category-track button{min-height:150px;border:1px solid var(--line);border-radius:14px;background:linear-gradient(145deg,rgba(17,28,53,.72),rgba(11,18,37,.54));color:var(--text);display:flex;flex-direction:column;justify-content:flex-end;align-items:flex-start;padding:1rem;position:relative;transition:.25s}.category-track button:hover{transform:translateY(-6px);border-color:rgba(0,229,255,.32);box-shadow:0 18px 50px rgba(0,0,0,.25)}.category-track b{position:absolute;top:.9rem;left:.9rem;width:42px;height:42px;border-radius:12px;display:grid;place-items:center;background:rgba(56,107,255,.12);font-size:1.35rem}.category-track span{font-weight:820}.category-track small{position:absolute;right:.8rem;top:.8rem;color:#586581}
    .popular{padding:2rem 4vw 7rem}.section-heading{display:flex;justify-content:space-between;align-items:end;margin-bottom:1.8rem}.section-heading span,.discovery-copy>span{color:var(--cyan);font-size:.68rem;text-transform:uppercase;letter-spacing:.14em}.section-heading h2{font-size:clamp(2.2rem,4vw,4.2rem);letter-spacing:-.06em;margin:.4rem 0}.section-heading h2 em{font-style:normal;color:var(--violet)}.section-heading>a{color:var(--text);text-decoration:none;font-size:.78rem}.section-heading>a b{color:var(--cyan);margin-left:.5rem}.activity-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:1rem}.activity-grid article{height:390px;border:1px solid var(--line);border-radius:16px;overflow:hidden;position:relative;cursor:pointer;background:var(--surface);animation:reveal-up .65s both;transition:.35s}.activity-grid article:hover{transform:translateY(-8px) perspective(900px) rotateX(1deg);border-color:rgba(0,229,255,.28)}.activity-image{height:280px;background-size:cover;background-position:center;padding:1rem;transition:.5s}.activity-grid article:hover .activity-image{transform:scale(1.025)}.card-meta{display:flex;justify-content:space-between}.card-meta span,.card-meta small{padding:.45rem .55rem;border-radius:999px;background:rgba(5,8,22,.72);backdrop-filter:blur(10px);font-size:.64rem}.card-meta small{color:#55e6a5}.activity-info{height:110px;padding:1rem 1.1rem;display:flex;justify-content:space-between;align-items:center}.activity-info h3{font-size:1rem;margin:.2rem 0}.activity-info p{color:var(--muted);font-size:.72rem}.activity-info strong{color:var(--cyan);font-size:1.15rem}.activity-info strong small{font-size:.65rem}.skeleton{background:linear-gradient(110deg,var(--surface) 20%,var(--surface-2) 40%,var(--surface) 60%);background-size:200% 100%;animation:shimmer 1.4s linear infinite}
    .city-discovery{margin-bottom:6rem;min-height:390px;border:1px solid var(--line);border-radius:22px;display:grid;grid-template-columns:.8fr 1.2fr;align-items:center;overflow:hidden;background:radial-gradient(circle at 20% 50%,rgba(56,107,255,.16),transparent 18rem),linear-gradient(145deg,rgba(17,28,53,.7),rgba(5,8,22,.88));padding:3rem}.city-orb{width:260px;height:260px;justify-self:center;border-radius:50%;border:1px solid rgba(0,229,255,.18);display:grid;place-items:center;position:relative}.city-orb::before,.city-orb::after{content:"";position:absolute;border-radius:50%;border:1px dashed rgba(139,92,255,.28);inset:-22px}.city-orb::after{inset:28px;border-style:solid}.orb-core{width:110px;height:110px;border-radius:50%;background:radial-gradient(circle,var(--cyan),var(--blue) 35%,var(--surface) 70%);box-shadow:0 0 55px rgba(56,107,255,.5)}.city-orb span,.city-orb b{position:absolute;font-size:.55rem;color:var(--muted)}.city-orb span{top:-34px}.city-orb b{bottom:-34px;color:var(--cyan)}.discovery-copy h2{max-width:620px;font-size:clamp(2.2rem,4.5vw,4.7rem);line-height:1;letter-spacing:-.06em}.discovery-copy p{color:var(--muted);max-width:520px}.discovery-copy>a{color:var(--text);text-decoration:none;font-weight:800}.discovery-copy>a b{color:var(--cyan)}
    footer{border-top:1px solid var(--line);min-height:150px;padding:3rem 7vw;display:flex;align-items:center;justify-content:space-between}footer .brand-name{color:var(--text);font-weight:900;letter-spacing:.12em}footer .brand-name span{color:var(--cyan)}footer p{color:var(--muted);font-size:.72rem}footer div{display:flex;gap:1.2rem}footer div a{color:var(--muted);text-decoration:none;font-size:.72rem}
    @keyframes reveal-up{from{opacity:0;transform:translateY(28px)}to{opacity:1;transform:none}}@keyframes ring-spin{to{transform:rotate(360deg)}}@keyframes particle{50%{transform:translateY(-18px);opacity:1}}@keyframes wave{50%{transform:scaleY(.45);opacity:.5}}@keyframes shimmer{to{background-position:-200% 0}}@keyframes grid-drift{to{background-position:48px 48px}}
    @media(max-width:900px){.hero{grid-template-columns:1fr;min-height:auto;padding:7rem 5vw 9rem}.hero-signal{position:absolute;right:-130px;bottom:-110px;opacity:.38}.hero h1{font-size:clamp(3.2rem,11vw,5.5rem)}.category-track{grid-template-columns:repeat(3,1fr)}.activity-grid{grid-template-columns:1fr 1fr}.city-discovery{margin-inline:4vw}.hero-search{left:5vw}}@media(max-width:600px){.hero{padding-top:5rem}.hero-actions{flex-direction:column}.primary,.secondary{width:100%}.category-track{grid-template-columns:repeat(2,1fr)}.category-track button{min-height:125px}.activity-grid{grid-template-columns:1fr}.section-heading{align-items:flex-start}.city-discovery{grid-template-columns:1fr;padding:2rem}.city-orb{width:180px;height:180px;margin-bottom:2.5rem}.discovery-copy h2{font-size:2.5rem}footer{flex-direction:column;gap:1.2rem;text-align:center}}

  `]
})
export class HomeComponent implements OnInit {
  private api = inject(ApiService);
  private router = inject(Router);
  activities: Activity[] = [];
  categories: Category[] = [];
  weather: any;
  query = '';
  particles = [1,2,3,4,5];
  ngOnInit() {
    this.api.getActivities(0,6).subscribe(p => this.activities = p.content);
    this.api.getCategories().subscribe(c => this.categories = c);
    this.api.getWeather('Sousse').subscribe({ next: w => this.weather = w, error: () => this.weather = undefined });
  }
  search(){ if(this.query.trim()) this.router.navigate(['/activities'], { queryParams: { q: this.query.trim() } }); }
  focusSearch(){ document.getElementById('home-search')?.focus(); }
}
