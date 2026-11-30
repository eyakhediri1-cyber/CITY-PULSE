import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ApiService, Activity, Category } from '../../services/api.service';

@Component({
  selector: 'app-activities',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <section class="discovery">
      <header class="discovery-head">
        <div>
          <span class="kicker">EXPLORE / 02</span>
          <h1>Choisissez votre prochaine <em>fréquence.</em></h1>
        </div>
        <div class="pulse-stat">
          <i></i><strong>{{activities.length}}</strong><small>EXPÉRIENCES</small>
        </div>
      </header>
      <div class="control-deck">
        <label class="search-box">
          <span>⌕</span>
          <input
            [(ngModel)]="query"
            (ngModelChange)="search()"
            placeholder="Ville, activité, lieu…"
          />
        </label>
        <div class="category-pills">
          <button
            [class.selected]="categoryId===null"
            (click)="categoryId=null;search()"
          >
            Toutes
          </button>
          <button
            *ngFor="let c of categories"
            [class.selected]="categoryId===c.id"
            (click)="categoryId=c.id;search()"
          >
            <b>{{c.icon}}</b> {{c.name}}
          </button>
        </div>
      </div>
      <div class="status-line" *ngIf="!loading">
        <span>{{activities.length}} résultats synchronisés</span>
        <div></div>
      </div>
      <div class="loading-grid" *ngIf="loading">
        <article *ngFor="let n of [1,2,3,4,5,6]"></article>
      </div>
      <div class="error-state" *ngIf="error">{{error}}</div>
      <div class="activity-grid" *ngIf="!loading && !error">
        <article
          *ngFor="let activity of activities; let i=index"
          [style.animation-delay]="i*.06+'s'"
        >
          <a [routerLink]="['/activities',activity.id]">
            <div
              class="activity-image"
              [style.backgroundImage]="'linear-gradient(180deg,rgba(5,8,22,.05),rgba(5,8,22,.9)),url('+(activity.imageUrl||'')+')'"
            >
              <div class="availability">
                <i [class.sold]="activity.availablePlaces===0"></i>{{activity.availablePlaces}} places
              </div>
              <span class="category">{{activity.category.icon}} {{activity.category.name}}</span>
            </div>
            <div class="activity-body">
              <div>
                <h2>{{activity.title}}</h2>
                <p>⌖ {{activity.location}}</p>
              </div>
              <strong>{{activity.price}}<small> DT</small></strong>
            </div>
          </a>
        </article>
      </div>
      <div class="empty-state" *ngIf="!loading&&!error&&!activities.length">
        <b>⌕</b>
        <h2>Aucune fréquence trouvée</h2>
        <p>Modifiez votre recherche ou explorez une autre catégorie.</p>
        <button (click)="query='';categoryId=null;search()">Réinitialiser</button>
      </div>
    </section>
  `,
  styles: [
    `
      :host{display:block}.discovery{min-height:calc(100vh - 78px);max-width:1180px;margin:auto;padding:4.5rem 4vw 7rem}.discovery-head{display:flex;justify-content:space-between;align-items:end}.kicker{color:var(--cyan);font-size:.65rem;letter-spacing:.18em}.discovery-head h1{max-width:760px;font-size:clamp(3rem,6vw,6rem);line-height:.92;letter-spacing:-.07em;margin:.8rem 0}.discovery-head h1 em{font-style:normal;color:var(--cyan)}.pulse-stat{width:120px;height:120px;border:1px solid var(--line);border-radius:50%;display:grid;place-content:center;text-align:center;position:relative}.pulse-stat i{position:absolute;inset:-8px;border:1px dashed rgba(0,229,255,.16);border-radius:50%;animation:ring 12s linear infinite}.pulse-stat strong{font-size:2rem}.pulse-stat small{color:var(--muted);font-size:.52rem}.control-deck{margin:2.5rem 0 1.2rem;padding:.75rem;border:1px solid var(--line);border-radius:16px;background:rgba(11,18,37,.62);backdrop-filter:blur(16px)}.search-box{height:54px;display:flex;align-items:center;gap:.7rem;padding:0 1rem;border-bottom:1px solid var(--line)}.search-box span{color:var(--cyan);font-size:1.1rem}.search-box input{flex:1;border:0;outline:0;background:transparent;color:var(--text);font-size:1rem}.category-pills{display:flex;gap:.45rem;padding-top:.65rem;overflow:auto}.category-pills button{border:1px solid transparent;border-radius:999px;background:transparent;color:var(--muted);padding:.58rem .75rem;font-size:.72rem;white-space:nowrap}.category-pills button.selected{color:var(--text);border-color:rgba(0,229,255,.24);background:rgba(0,229,255,.06)}.category-pills b{margin-right:.2rem}.status-line{display:grid;grid-template-columns:auto 1fr;align-items:center;gap:.8rem;color:var(--muted);font-size:.62rem;text-transform:uppercase;letter-spacing:.12em;margin:1.3rem 0}.status-line div{height:1px;background:linear-gradient(90deg,var(--line),transparent)}.activity-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:1rem}.activity-grid article{border:1px solid var(--line);border-radius:16px;overflow:hidden;background:rgba(11,18,37,.78);animation:card-in .65s both;transition:.35s}.activity-grid article:hover{transform:translateY(-7px);border-color:rgba(0,229,255,.28);box-shadow:0 24px 60px rgba(0,0,0,.26)}.activity-grid a{color:var(--text);text-decoration:none}.activity-image{height:250px;position:relative;background-size:cover;background-position:center;padding:1rem;transition:.5s}.activity-grid article:hover .activity-image{transform:scale(1.018)}.availability,.category{position:absolute;z-index:2;border:1px solid rgba(255,255,255,.08);border-radius:999px;background:rgba(5,8,22,.72);backdrop-filter:blur(10px);font-size:.62rem;padding:.45rem .55rem}.availability{top:1rem;right:1rem}.availability i{display:inline-block;width:6px;height:6px;border-radius:50%;background:#55e6a5;margin-right:.35rem;box-shadow:0 0 10px #55e6a5}.availability i.sold{background:#ff6b81}.category{bottom:1rem;left:1rem}.activity-body{height:112px;padding:1rem 1.05rem;display:flex;justify-content:space-between;align-items:center}.activity-body h2{font-size:1.05rem;margin:.15rem 0}.activity-body p{color:var(--muted);font-size:.72rem}.activity-body strong{color:var(--cyan);font-size:1.15rem}.activity-body small{font-size:.58rem}.loading-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:1rem}.loading-grid article{height:360px;border-radius:16px;background:linear-gradient(110deg,var(--surface) 25%,var(--surface-2) 45%,var(--surface) 65%);background-size:220% 100%;animation:shimmer 1.2s linear infinite}.error-state,.empty-state{text-align:center;border:1px solid var(--line);border-radius:16px;padding:3rem;background:rgba(11,18,37,.55)}.empty-state b{display:grid;place-items:center;width:58px;height:58px;margin:auto;border-radius:50%;border:1px solid rgba(0,229,255,.22);color:var(--cyan)}.empty-state button{border:1px solid var(--line);border-radius:10px;padding:.75rem 1rem;background:var(--surface-2);color:var(--text)}@keyframes card-in{from{opacity:0;transform:translateY(18px)}to{opacity:1;transform:none}}@keyframes ring{to{transform:rotate(360deg)}}@keyframes shimmer{to{background-position:-220% 0}}@media(max-width:900px){.activity-grid,.loading-grid{grid-template-columns:1fr 1fr}.pulse-stat{display:none}}@media(max-width:600px){.discovery{padding-top:3rem}.discovery-head h1{font-size:2.8rem}.activity-grid,.loading-grid{grid-template-columns:1fr}.activity-image{height:220px}}
    `,
  ],
})
export class ActivitiesComponent implements OnInit {
  private api = inject(ApiService);
  private route = inject(ActivatedRoute);
  activities: Activity[] = [];
  categories: Category[] = [];
  query = '';
  categoryId: number | null = null;
  loading = true;
  error = '';

  ngOnInit() {
    this.api.getCategories().subscribe({
      next: (c) => (this.categories = c),
      error: () => (this.error = 'Impossible de charger les catégories'),
    });
    this.route.queryParamMap.subscribe((params) => {
      this.query = params.get('q') ?? '';
      const category = params.get('category');
      const categoryId = category == null || category === '' ? NaN : Number(category);
      this.categoryId = Number.isInteger(categoryId) ? categoryId : null;
      this.load();
    });
  }

  search() {
    this.load();
  }

  private load() {
    this.loading = true;
    this.error = '';
    const request = this.query.trim()
      ? this.api.searchActivities(this.query.trim(), 0, 24)
      : this.api.getActivities(0, 24);
    request.subscribe({
      next: (p) => {
        this.activities = this.categoryId
          ? p.content.filter((a) => a.category.id === this.categoryId)
          : p.content;
        this.loading = false;
      },
      error: () => {
        this.error = 'Impossible de charger les activités';
        this.loading = false;
      },
    });
  }
}
