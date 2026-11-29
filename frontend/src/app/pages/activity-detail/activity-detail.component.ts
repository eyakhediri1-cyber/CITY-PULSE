import { Component, inject, OnInit, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import * as L from 'leaflet';
import { ApiService, Activity } from '../../services/api.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-activity-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
  <section class="detail" *ngIf="activity"><a routerLink="/activities" class="back">← Toutes les activités</a><div class="hero" [style.backgroundImage]="'linear-gradient(90deg,rgba(15,23,42,.82),rgba(15,23,42,.12)), url(' + activity.imageUrl + ')'"> <div><span>{{activity.category.icon}} {{activity.category.name}}</span><h1>{{activity.title}}</h1><p>📍 {{activity.location}}</p></div></div>
    <div class="content"><article><h2>À propos</h2><p>{{activity.description}}</p><div class="facts"><div><small>Date</small><strong>{{activity.startDate | date:'dd MMM yyyy'}}</strong></div><div><small>Places</small><strong>{{activity.availablePlaces}} / {{activity.capacity}}</strong></div><div><small>Prix</small><strong>{{activity.price}} DT</strong></div></div><h2>Localisation</h2><div id="activity-map" class="map"></div></article>
      <aside><h3>Réserver cette activité</h3><label>Nombre de places<input type="number" min="1" [max]="activity.availablePlaces" [(ngModel)]="places"></label><button (click)="reserve()" [disabled]="activity.availablePlaces < 1 || places < 1">Réserver — {{activity.price * places}} DT</button><p class="message" [class.success]="success" *ngIf="message">{{message}}</p><div class="weather"><div><span>Météo</span><strong>{{weather?.city || 'Chargement…'}}</strong></div><div *ngIf="weather"><b>{{weather.current?.temperature_2m}}°</b><small>{{weather.condition}}</small></div></div></aside>
    </div>
  </section>
`,
  styles:[`
 .detail{max-width:1180px;margin:auto;padding:2rem 4vw}.back{color:#64748b;text-decoration:none}.hero{height:390px;margin:1.2rem 0;border-radius:1.4rem;background-size:cover;background-position:center;display:flex;align-items:end;padding:2.5rem;color:white}.hero span{background:rgba(255,255,255,.92);color:#334155;padding:.5rem .7rem;border-radius:999px}.hero h1{font-size:3.2rem;margin:.8rem 0}.hero p{font-size:1.1rem}.content{display:grid;grid-template-columns:1fr 330px;gap:2rem}.facts{display:grid;grid-template-columns:repeat(3,1fr);gap:.8rem;margin:1.5rem 0}.facts div{background:#f8fafc;border-radius:.8rem;padding:1rem}.facts small{display:block;color:#94a3b8}.facts strong{display:block;margin-top:.25rem}.map{height:320px;border-radius:1rem;overflow:hidden}.content aside{height:max-content;position:sticky;top:95px;border:1px solid #e2e8f0;border-radius:1rem;padding:1.2rem}.content aside label{display:grid;gap:.5rem;font-weight:800}.content aside input{padding:.8rem;border:1px solid #cbd5e1;border-radius:.7rem}.content aside button{width:100%;margin-top:1rem;border:0;border-radius:.8rem;padding:.9rem;background:#2563eb;color:white;font-weight:900}.content aside button:disabled{opacity:.5}.message{color:#dc2626}.message.success{color:#16a34a}.weather{margin-top:1.2rem;padding-top:1rem;border-top:1px solid #e2e8f0;display:flex;justify-content:space-between}.weather span,.weather small{display:block;color:#94a3b8}.weather b{font-size:1.8rem}@media(max-width:900px){.content{grid-template-columns:1fr}.content aside{position:static}.hero h1{font-size:2.2rem}}
`] })
export class ActivityDetailComponent implements OnInit, AfterViewInit {
  private api=inject(ApiService); private auth=inject(AuthService); private route=inject(ActivatedRoute);
  activity?: Activity; weather?: any; places=1; message=''; success=false; private map?: L.Map;
  ngOnInit(){const id=Number(this.route.snapshot.paramMap.get('id'));this.api.getActivity(id).subscribe({next:a=>{this.activity=a;if(a.location)this.api.getWeather(a.location).subscribe({next:w=>this.weather=w,error:()=>this.weather=undefined});setTimeout(()=>this.initMap(),0)},error:()=>this.message='Activité introuvable'});
  }
  ngAfterViewInit(){setTimeout(()=>this.initMap(),300)}
  private initMap(){if(!this.activity||this.activity.latitude==null||this.activity.longitude==null)return;this.map=L.map('activity-map').setView([this.activity.latitude,this.activity.longitude],13);L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{attribution:'&copy; OpenStreetMap'}).addTo(this.map);L.marker([this.activity.latitude,this.activity.longitude]).addTo(this.map).bindPopup(this.activity.title);}
  reserve(){if(!this.activity)return;if(!this.auth.isAuthenticated()){this.success=false;this.message='Veuillez vous connecter pour réserver';return;}this.success=false;this.message='';this.api.createReservation(this.activity.id,this.places).subscribe({next:r=>{this.success=true;this.message=`Réservation confirmée — ${r.reservationReference}`;this.activity!.availablePlaces-=this.places},error:e=>this.message=e.status===401?'Votre session a expiré. Reconnectez-vous.':e.status===403?'Accès refusé.':e.error?.message||'Impossible de créer la réservation'});}
}
