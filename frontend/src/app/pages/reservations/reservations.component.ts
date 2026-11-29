import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { ApiService, Reservation } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-reservations',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
  <section class="page"><header><span>Votre espace</span><h1>Mes réservations</h1></header><p class="loading" *ngIf="loading">Chargement…</p><p class="error" *ngIf="error">{{error}}</p>
    <div class="list" *ngIf="!loading"><article *ngFor="let reservation of reservations"><div class="icon">✓</div><div class="info"><small>{{reservation.reservationReference}}</small><h2>{{reservation.activityTitle}}</h2><p>{{reservation.numberOfPlaces}} place(s) · {{reservation.totalPrice}} DT</p></div><span class="status" [class.cancelled]="reservation.status==='CANCELLED'">{{reservation.status==='CANCELLED'?'Annulée':'Confirmée'}}</span><button *ngIf="reservation.status==='CONFIRMED'" (click)="cancel(reservation)">Annuler</button></article><p class="empty" *ngIf="!reservations.length">Vous n'avez aucune réservation pour le moment. <a routerLink="/activities">Découvrir les activités</a></p></div>
  </section>
`,
  styles:[`
 .page{max-width:900px;margin:auto;padding:3.5rem 4vw}.page header span{color:#2563eb;font-weight:900}.page header h1{font-size:3rem;margin:.3rem 0 2rem}.list article{display:grid;grid-template-columns:auto 1fr auto auto;gap:1rem;align-items:center;background:white;border:1px solid #e2e8f0;border-radius:1rem;padding:1rem;margin-bottom:.8rem}.icon{width:44px;height:44px;border-radius:50%;display:grid;place-items:center;background:#dcfce7;color:#16a34a;font-weight:900}.info small{color:#94a3b8}.info h2{margin:.25rem 0}.info p{margin:.2rem;color:#64748b}.status{background:#dcfce7;color:#15803d;border-radius:999px;padding:.45rem .65rem;font-size:.78rem;font-weight:900}.status.cancelled{background:#fee2e2;color:#dc2626}.list button{border:1px solid #fecaca;color:#dc2626;background:white;border-radius:.7rem;padding:.65rem .8rem;font-weight:800}.loading,.error,.empty{text-align:center;color:#64748b}.error{color:#dc2626}.empty a{color:#2563eb}@media(max-width:600px){.list article{grid-template-columns:auto 1fr}.status,.list button{grid-column:2}}
`] })
export class ReservationsComponent implements OnInit {
  private api=inject(ApiService); private auth=inject(AuthService); reservations: Reservation[]=[]; loading=true; error='';
  ngOnInit(){if(!this.auth.isAuthenticated()){this.loading=false;this.error='Veuillez vous connecter pour consulter vos réservations';return;}this.api.getMyReservations().subscribe({next:p=>{this.reservations=p.content;this.loading=false},error:e=>{this.loading=false;this.error=e.status===401?'Votre session a expiré. Reconnectez-vous.':e.status===403?'Accès refusé.':e.error?.message||'Impossible de charger vos réservations'}});}
  cancel(reservation:Reservation){this.api.cancelReservation(reservation.id).subscribe({next:r=>reservation.status=r.status,error:()=>this.error='Impossible d’annuler cette réservation'});}
}
