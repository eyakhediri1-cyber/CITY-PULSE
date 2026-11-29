import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService, Activity, Category } from '../../services/api.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
  <section class="hero">
    <div class="hero-copy">
      <span class="eyebrow">Découvrir votre ville autrement</span>
      <h1>Des expériences qui font battre <em>votre ville</em></h1>
      <p>Trouvez les meilleures activités autour de vous, consultez la météo et réservez en quelques clics.</p>
      <a class="primary" routerLink="/activities">Explorer les activités <span>→</span></a>
    </div>
    <div class="hero-art"><div class="orb"><span>25°</span><small>Ensoleillé</small></div></div>
  </section>
  <section class="section"><div class="section-head"><div><span>À découvrir</span><h2>Activités populaires</h2></div><a routerLink="/activities">Tout voir →</a></div>
    <div class="cards" *ngIf="activities.length"><article *ngFor="let activity of activities" [routerLink]="['/activities', activity.id]"><div class="card-image" [style.backgroundImage]="'linear-gradient(180deg, transparent, rgba(15,23,42,.72)), url(' + (activity.imageUrl || '') + ')'"><span>{{ activity.category.icon }} {{ activity.category.name }}</span></div><div class="card-body"><h3>{{ activity.title }}</h3><p>{{ activity.location }}</p><div><strong>{{ activity.price }} DT</strong><small>{{ activity.availablePlaces }} places</small></div></div></article></div>
  </section>
`,
  styles: [`
  .hero{min-height:520px;padding:5rem 7vw;display:grid;grid-template-columns:1.2fr .8fr;align-items:center;background:linear-gradient(135deg,#eff6ff 0%,#fafafa 55%,#e0e7ff 100%)}
  .eyebrow{color:#2563eb;text-transform:uppercase;font-size:.78rem;font-weight:900;letter-spacing:.14em}.hero h1{max-width:750px;font-size:clamp(2.8rem,6vw,5.6rem);line-height:.98;letter-spacing:-.06em;margin:1.2rem 0}.hero h1 em{color:#2563eb;font-style:normal}.hero-copy p{max-width:620px;color:#64748b;font-size:1.12rem}.primary{display:inline-flex;gap:1.5rem;align-items:center;margin-top:1.5rem;padding:1rem 1.25rem;border-radius:.9rem;background:#2563eb;color:white;text-decoration:none;font-weight:800}.primary span{font-size:1.2rem}
  .hero-art{display:grid;place-items:center}.orb{width:min(280px,28vw);aspect-ratio:1;border-radius:50%;background:linear-gradient(145deg,#60a5fa,#2563eb);box-shadow:0 30px 80px rgba(37,99,235,.25);display:grid;place-content:center;text-align:center;color:white}.orb span{font-size:4.5rem;font-weight:900}.orb small{font-size:1.1rem}
  .section{padding:4rem 7vw}.section-head{display:flex;justify-content:space-between;align-items:end;margin-bottom:1.5rem}.section-head span{color:#2563eb;font-weight:800}.section-head h2{font-size:2.2rem;margin:.25rem 0}.section-head a{color:#2563eb;text-decoration:none;font-weight:800}.cards{display:grid;grid-template-columns:repeat(3,1fr);gap:1.25rem}.cards article{border-radius:1.2rem;overflow:hidden;background:white;box-shadow:0 12px 35px rgba(15,23,42,.08);cursor:pointer}.card-image{height:210px;background-size:cover;background-position:center;padding:1rem}.card-image span{background:white;border-radius:999px;padding:.5rem .7rem;font-size:.78rem;font-weight:800}.card-body{padding:1.1rem}.card-body h3{margin:.2rem 0}.card-body p{color:#64748b}.card-body div{display:flex;justify-content:space-between}.card-body strong{color:#2563eb}.card-body small{color:#94a3b8}
  @media(max-width:900px){.hero{grid-template-columns:1fr}.hero-art{display:none}.cards{grid-template-columns:1fr 1fr}}@media(max-width:600px){.hero{padding:4rem 5vw}.cards{grid-template-columns:1fr}}
`] })
export class HomeComponent implements OnInit {
  private api = inject(ApiService);
  activities: Activity[] = [];
  ngOnInit() { this.api.getActivities(0, 6).subscribe(page => this.activities = page.content); }
}
