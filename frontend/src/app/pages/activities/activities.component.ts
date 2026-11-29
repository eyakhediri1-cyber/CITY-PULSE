import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ApiService, Activity, Category } from '../../services/api.service';

@Component({
  selector: 'app-activities',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <section class="page">
      <header>
        <span>Explorez</span>
        <h1>Toutes les activités</h1>
        <p>Filtrez les expériences qui correspondent à vos envies.</p>
      </header>
      <div class="filters">
        <input
          [(ngModel)]="query"
          (ngModelChange)="search()"
          placeholder="Rechercher une activité ou une ville"
        />
        <select [(ngModel)]="categoryId" (change)="search()">
          <option [ngValue]="null">Toutes les catégories</option>
          <option
            *ngFor="let category of categories"
            [ngValue]="category.id"
          >{{ category.icon }} {{ category.name }}</option
          >
        </select>
      </div>
      <p class="loading" *ngIf="loading">Chargement des activités…</p>
      <p class="error" *ngIf="error">{{ error }}</p>
      <div class="grid" *ngIf="!loading">
        <article *ngFor="let activity of activities">
          <a
            [routerLink]="['/activities', activity.id]"
            class="image"
            [style.backgroundImage]="
              'linear-gradient(180deg, transparent, rgba(15,23,42,.7)), url(' +
              activity.imageUrl +
              ')'
            "
          >
            <span>{{ activity.category.icon }} {{ activity.category.name }}</span>
          </a>
          <div>
            <h2>{{ activity.title }}</h2>
            <p>📍 {{ activity.location }}</p>
            <footer>
              <strong>{{ activity.price }} DT</strong>
              <small>{{ activity.availablePlaces }} places disponibles</small>
            </footer>
          </div>
        </article>
      </div>
      <p class="empty" *ngIf="!loading && !activities.length">
        Aucune activité ne correspond à votre recherche.
      </p>
    </section>
  `,
  styles: [
    `
      .page {
        max-width: 1180px;
        margin: auto;
        padding: 3.5rem 4vw;
      }
      .page header span {
        color: #2563eb;
        font-weight: 900;
      }
      .page header h1 {
        font-size: 3.2rem;
        margin: 0.35rem 0;
      }
      .page header p {
        color: #64748b;
      }
      .filters {
        display: grid;
        grid-template-columns: 1fr 260px;
        gap: 1rem;
        margin: 2rem 0;
      }
      .filters input,
      .filters select {
        padding: 0.9rem 1rem;
        border: 1px solid #dbe3ef;
        border-radius: 0.8rem;
        background: white;
        font: inherit;
      }
      .grid {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 1.2rem;
      }
      .grid article {
        border-radius: 1.1rem;
        overflow: hidden;
        background: white;
        border: 1px solid #e8edf4;
      }
      .grid article > div {
        padding: 1.1rem;
      }
      .image {
        height: 190px;
        display: block;
        background-size: cover;
        background-position: center;
        padding: 1rem;
      }
      .image span {
        background: white;
        padding: 0.45rem 0.7rem;
        border-radius: 999px;
        font-size: 0.78rem;
        font-weight: 800;
      }
      .grid h2 {
        font-size: 1.05rem;
      }
      .grid p {
        color: #64748b;
      }
      .grid footer {
        display: flex;
        justify-content: space-between;
      }
      .grid strong {
        color: #2563eb;
      }
      .grid small {
        color: #94a3b8;
      }
      .loading,
      .error,
      .empty {
        text-align: center;
        padding: 2rem;
        color: #64748b;
      }
      .error {
        color: #dc2626;
      }
      @media (max-width: 900px) {
        .grid {
          grid-template-columns: 1fr 1fr;
        }
      }
      @media (max-width: 600px) {
        .filters,
        .grid {
          grid-template-columns: 1fr;
        }
        .page header h1 {
          font-size: 2.3rem;
        }
      }
    `,
  ],
})
export class ActivitiesComponent implements OnInit {
  private api = inject(ApiService);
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
    this.load();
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
