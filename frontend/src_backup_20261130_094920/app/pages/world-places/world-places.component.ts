import { Component, inject, OnInit, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import * as L from 'leaflet';
import { ApiService, GeoapifyPlace, GeoapifySearch } from '../../services/api.service';

@Component({
  selector: 'app-world-places',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <section class="world">
      <header class="world-head">
        <div><span>GLOBAL DISCOVERY / EXTERNAL</span><h1>Explorez le monde.</h1></div>
        <div class="source-badge"><i></i> GEOAPIFY · DATA LIVE</div>
      </header>

      <div class="search-deck">
        <label><span>Ville</span><input [(ngModel)]="city" placeholder="Paris, Tokyo, Rome…" (keyup.enter)="search()"></label>
        <label><span>Pays</span><input [(ngModel)]="country" placeholder="France, Japon…" (keyup.enter)="search()"></label>
        <label><span>Catégorie</span><select [(ngModel)]="categories"><option value="">Toutes</option><option value="interesting_places">Lieux remarquables</option><option value="museums">Musées</option><option value="historic">Monuments</option><option value="natural">Nature</option><option value="parks">Parcs</option><option value="religion">Religion</option></select></label>
        <label><span>Rayon</span><select [(ngModel)]="radius"><option [ngValue]="5000">5 km</option><option [ngValue]="10000">10 km</option><option [ngValue]="25000">25 km</option><option [ngValue]="50000">50 km</option></select></label>
        <button class="search" (click)="search()" [disabled]="loading||!city.trim()"><span>{{loading?'Synchronisation…':'Découvrir'}}</span><b>⌕</b></button>
      </div>

      <p class="error" *ngIf="error"><i></i>{{error}}</p>
      <div class="loading-grid" *ngIf="loading"><article *ngFor="let n of [1,2,3,4]"></article></div>

      <div class="world-grid" *ngIf="!loading&&!error&&result">
        <div class="results">
          <div class="result-summary"><span>{{result.places.length}} lieux détectés</span><b>{{result.city}} <small>{{result.country}}</small></b></div>
          <article *ngFor="let place of result.places; let i=index" [class.selected]="selected?.xid===place.xid" [style.animation-delay]="i*.04+'s'" (click)="selectPlace(place)"><div class="place-icon">⌖</div><div><h2>{{place.name}}</h2><p>{{place.category||'Lieu touristique'}} · {{formatDistance(place.distanceMeters)}}</p><span class="discover-badge">Découvrir</span></div><button aria-label="Afficher les détails">↗</button></article>
          <div class="empty" *ngIf="!result.places.length"><b>◇</b><h2>Aucun lieu détecté</h2><p>Élargissez le rayon ou modifiez les catégories.</p></div>
        </div>
        <div class="map-column"><div id="world-map" class="world-map"></div><div class="detail-card" *ngIf="selected"><span>GEOAPIFY · DÉCOUVRIR</span><h2>{{selected.name}}</h2><p *ngIf="selected.description">{{selected.description}}</p><p *ngIf="selected.address">⌖ {{selected.address}}</p><div class="external-links"><a *ngIf="selected.wikipediaUrl" [href]="selected.wikipediaUrl" target="_blank" rel="noopener">Wikipedia ↗</a><a *ngIf="selected.websiteUrl" [href]="selected.websiteUrl" target="_blank" rel="noopener">Site web ↗</a></div><small>{{result.attribution}}</small></div></div>
      </div>
    </section>
  `,
  styles: [`
    :host{display:block}.world{max-width:1180px;margin:auto;min-height:calc(100vh - 78px);padding:4.5rem 4vw 7rem}.world-head{display:flex;justify-content:space-between;align-items:end}.world-head>div>span{color:var(--cyan);font-size:.62rem;letter-spacing:.16em}.world-head h1{font-size:clamp(3rem,6vw,5.8rem);line-height:.92;letter-spacing:-.07em;margin:.7rem 0}.source-badge{display:flex;align-items:center;gap:.5rem;border:1px solid var(--line);border-radius:999px;padding:.55rem .75rem;color:var(--muted);font-size:.58rem}.source-badge i{width:7px;height:7px;border-radius:50%;background:var(--cyan);box-shadow:0 0 12px var(--cyan)}.search-deck{display:grid;grid-template-columns:1.2fr 1fr 1fr .75fr auto;gap:.55rem;margin:2.2rem 0;border:1px solid var(--line);border-radius:16px;padding:.65rem;background:rgba(11,18,37,.68);backdrop-filter:blur(16px)}.search-deck label{display:grid;gap:.35rem}.search-deck label span{color:var(--muted);font-size:.55rem;text-transform:uppercase}.search-deck input,.search-deck select{height:46px;border:1px solid var(--line);border-radius:10px;background:rgba(5,8,22,.58);color:var(--text);padding:0 .7rem}.search-deck select option{background:#0b1225}.search .search,.search-deck button.search{align-self:end;height:46px;border:0;border-radius:10px;background:linear-gradient(135deg,var(--blue),var(--violet));color:white;padding:0 .8rem;display:flex;align-items:center;justify-content:space-between;gap:1.2rem}.search-deck button b{width:28px;height:28px;border-radius:8px;display:grid;place-items:center;background:rgba(255,255,255,.12)}.error{border:1px solid rgba(255,107,129,.18);border-radius:12px;padding:.9rem;color:#ff8aa0;background:rgba(255,107,129,.05)}.error i{display:inline-block;width:6px;height:6px;border-radius:50%;background:#ff6b81;margin-right:.5rem}.loading-grid{display:grid;grid-template-columns:1fr 1fr;gap:.65rem}.loading-grid article{height:120px;border-radius:14px;background:linear-gradient(110deg,var(--surface) 25%,var(--surface-2) 45%,var(--surface) 65%);background-size:220% 100%;animation:shimmer 1.2s linear infinite}.world-grid{display:grid;grid-template-columns:.85fr 1.15fr;gap:.65rem}.results,.map-column{min-width:0}.results{display:grid;gap:.55rem}.result-summary{min-height:70px;border:1px solid var(--line);border-radius:14px;background:rgba(11,18,37,.66);padding:.8rem 1rem;display:flex;justify-content:space-between;align-items:center}.result-summary span{color:var(--muted);font-size:.62rem}.result-summary b{font-size:.9rem}.result-summary small{display:block;color:var(--cyan);font-size:.55rem}.results article{min-height:92px;border:1px solid var(--line);border-radius:14px;background:rgba(11,18,37,.66);display:grid;grid-template-columns:44px 1fr 30px;align-items:center;gap:.6rem;padding:.7rem;cursor:pointer;animation:place-in .5s both}.results article.selected{border-color:rgba(0,229,255,.35);background:rgba(0,229,255,.05)}.place-icon{width:38px;height:38px;border:1px solid rgba(0,229,255,.16);border-radius:10px;display:grid;place-items:center;color:var(--cyan)}.results h2{font-size:.86rem;margin:.15rem 0}.results p{color:var(--muted);font-size:.62rem;margin:.15rem}.discover-badge{display:inline-block;border-radius:999px;border:1px solid rgba(139,92,255,.22);color:#b6a3ff;font-size:.52rem;padding:.25rem .4rem}.results article>button{border:0;background:transparent;color:var(--cyan)}.map-column{display:grid;gap:.65rem}.world-map{height:430px;border:1px solid var(--line);border-radius:16px;overflow:hidden;filter:saturate(.72) hue-rotate(175deg) brightness(.72) contrast(1.1)}.detail-card{border:1px solid var(--line);border-radius:16px;padding:1rem;background:rgba(11,18,37,.68)}.detail-card>span{color:var(--cyan);font-size:.55rem}.detail-card h2{margin:.45rem 0}.detail-card p{color:var(--muted);line-height:1.6}.detail-card small{display:block;color:#65718a}.external-links{display:flex;gap:.6rem;margin:.8rem 0}.external-links a{color:var(--cyan);text-decoration:none;font-size:.72rem}.empty{text-align:center;border:1px solid var(--line);border-radius:14px;padding:2.5rem}.empty b{color:var(--cyan)}@keyframes place-in{from{opacity:0;transform:translateY(10px)}to{opacity:1;transform:none}}@keyframes shimmer{to{background-position:-220% 0}}@media(max-width:900px){.search-deck{grid-template-columns:1fr 1fr}.world-grid{grid-template-columns:1fr}.world-map{height:340px}}@media(max-width:600px){.world{padding-top:3rem}.world-head h1{font-size:2.8rem}.source-badge{display:none}.search-deck{grid-template-columns:1fr}.world-map{height:300px}}
  `]
})
export class WorldPlacesComponent implements OnInit, AfterViewInit {
  private api=inject(ApiService); private route=inject(ActivatedRoute);
  city=''; country=''; categories=''; radius=10000; limit=20; offset=0;
  result?: GeoapifySearch; selected?: GeoapifyPlace; loading=false; error=''; private map?: L.Map;
  ngOnInit(){const xid=this.route.snapshot.paramMap.get('xid');if(xid)this.loadDetail(xid);}
  ngAfterViewInit(){setTimeout(()=>this.initEmptyMap(),250)}
  search(){if(!this.city.trim()){this.error='Saisissez une ville pour commencer.';return;}this.loading=true;this.error='';this.selected=undefined;this.api.searchWorldPlaces(this.city,this.country,this.categories,this.radius,this.limit,this.offset).subscribe({next:r=>{this.result=r;this.loading=false;if(r.places.length)this.selectPlace(r.places[0]);else setTimeout(()=>this.initEmptyMap(),0)},error:e=>{this.loading=false;this.error=e.status===429?'Quota ou limite locale dépassée. Réessayez plus tard.':e.status===503?'Geoapify est temporairement indisponible. Les activités internes restent accessibles.':e.status===404?'Ville introuvable.':e.error?.message||'Impossible de rechercher les lieux mondiaux.'}});}
  selectPlace(place:GeoapifyPlace){this.selected=place;if(place.xid)this.api.getWorldPlaceDetails(place.xid).subscribe({next:d=>{this.selected=d;this.addPlaceMarker(d)},error:()=>this.addPlaceMarker(place)});else this.addPlaceMarker(place)}
  formatDistance(distance?:number|null){if(distance==null)return 'distance inconnue';return distance<1000?Math.round(distance)+' m':(distance/1000).toFixed(1)+' km'}
  private loadDetail(xid:string){this.api.getWorldPlaceDetails(xid).subscribe({next:p=>{this.selected=p;setTimeout(()=>this.initEmptyMap(p),0)},error:e=>this.error=e.error?.message||'Impossible de charger ce lieu'});}
  private initEmptyMap(place?:GeoapifyPlace){if(!place&&(!this.result||!this.result.latitude))return;const lat=place?.latitude??this.result?.latitude;if(lat==null)return;const lon=place?.longitude??this.result?.longitude;if(lon==null)return;this.initMap(lat,lon)}
  private initMap(lat:number,lon:number){if(this.map)this.map.remove();this.map=L.map('world-map').setView([lat,lon],12);L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{attribution:'&copy; OpenStreetMap'}).addTo(this.map);if(this.result)this.result.places.forEach(p=>{if(p.latitude!=null&&p.longitude!=null)L.marker([p.latitude,p.longitude]).addTo(this.map!).bindPopup(p.name)});}
  private addPlaceMarker(place:GeoapifyPlace){if(place.latitude==null||place.longitude==null)return;if(!this.map)this.initMap(place.latitude,place.longitude);else this.map.setView([place.latitude,place.longitude],13);if(this.map)L.marker([place.latitude,place.longitude]).addTo(this.map).bindPopup(place.name)}
}
