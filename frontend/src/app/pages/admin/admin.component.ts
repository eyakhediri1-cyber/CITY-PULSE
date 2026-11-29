import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-admin',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <section class="admin">
      <header>
        <span>Administration</span>
        <h1>Tableau de bord</h1>
        <p>Gestion des ressources CITY-PULSE réservée aux administrateurs.</p>
      </header>
      <div class="cards">
        <article>
          <span>Activités</span>
          <h2>Créer et gérer</h2>
          <p>Les mutations sont protégées côté backend et exigent le rôle ADMIN.</p>
          <a routerLink="/activities">Voir les activités</a>
        </article>
        <article>
          <span>Réservations</span>
          <h2>Suivi global</h2>
          <p>Consultation administrative des réservations via l’API sécurisée.</p>
          <a routerLink="/reservations">Voir mes réservations</a>
        </article>
      </div>
    </section>
  `,
  styles: [`
    .admin{max-width:1100px;margin:auto;padding:3.5rem 4vw}.admin header span{color:#2563eb;font-weight:900}.admin h1{font-size:3rem;margin:.3rem 0}.admin header p{color:#64748b}.cards{display:grid;grid-template-columns:repeat(2,1fr);gap:1rem;margin-top:2rem}.cards article{padding:1.5rem;border:1px solid #e2e8f0;border-radius:1rem;background:white}.cards article>span{color:#2563eb;font-weight:800}.cards a{display:inline-block;margin-top:.5rem;color:#2563eb;text-decoration:none;font-weight:900}@media(max-width:700px){.cards{grid-template-columns:1fr}.admin h1{font-size:2.2rem}}
  `]
})
export class AdminComponent {}
