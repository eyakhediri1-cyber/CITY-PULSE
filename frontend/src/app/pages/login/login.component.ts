import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink, ActivatedRoute } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login', standalone: true, imports: [CommonModule, FormsModule, RouterLink],
  template: `<section class="auth"><form (ngSubmit)="submit()"><a routerLink="/" class="brand">CITYPULSE</a><h1>{{ mode === 'login' ? 'Connexion' : 'Créer un compte' }}</h1><div class="row" *ngIf="mode === 'register'"><label>Prénom<input [(ngModel)]="firstName" name="firstName" required></label><label>Nom<input [(ngModel)]="lastName" name="lastName" required></label></div><label>Email<input type="email" [(ngModel)]="email" name="email" required></label><label>Mot de passe<input type="password" [(ngModel)]="password" name="password" minlength="6" required></label><p class="error" *ngIf="error">{{ error }}</p><button type="submit" [disabled]="loading">{{ loading ? 'Chargement…' : mode === 'login' ? 'Se connecter' : 'Créer mon compte' }}</button><button type="button" class="switch" (click)="mode = mode === 'login' ? 'register' : 'login'">{{ mode === 'login' ? 'Créer un compte' : 'J’ai déjà un compte' }}</button></form></section>`,
  styles:[`.auth{min-height:calc(100vh - 72px);display:grid;place-items:center;padding:2rem;background:linear-gradient(135deg,#eff6ff,#f8fafc)}form{width:min(440px,100%);background:white;padding:2rem;border-radius:1.25rem;box-shadow:0 20px 60px rgba(15,23,42,.1);display:grid;gap:1rem}.brand{color:#2563eb;text-decoration:none;font-weight:900}h1{margin:.2rem 0}.row{display:grid;grid-template-columns:1fr 1fr;gap:.8rem}label{display:grid;gap:.4rem;font-weight:800;font-size:.9rem}input{width:100%;padding:.85rem;border:1px solid #cbd5e1;border-radius:.7rem}form>button{padding:.9rem;border:0;border-radius:.7rem;background:#2563eb;color:white;font-weight:900}.switch{background:#eff6ff!important;color:#2563eb!important}.error{color:#dc2626;margin:0}@media(max-width:560px){.row{grid-template-columns:1fr}}`]
})
export class LoginComponent {
  private auth=inject(AuthService); private router=inject(Router); private route=inject(ActivatedRoute);
  mode:'login'|'register' = this.route.snapshot.data['mode'] === 'register' ? 'register' : 'login';
  firstName=''; lastName=''; email=''; password=''; error=''; loading=false;
  constructor(){
    const session=this.route.snapshot.queryParamMap.get('session');
    if(session==='expired')this.error='Votre session a expiré. Reconnectez-vous.';
    if(session==='required')this.error='Veuillez vous connecter pour accéder à cette page.';
  }
  submit(){this.loading=true;this.error='';const done=()=>{this.loading=false;const returnUrl=this.route.snapshot.queryParamMap.get('returnUrl')||'/activities';this.router.navigateByUrl(returnUrl)};const fail=(e:any)=>{this.loading=false;this.error=e.status===401?'Identifiants incorrects.':e.status===403?'Accès refusé.':e.status===0?'Erreur réseau. Vérifiez la connexion au serveur.':e.error?.message||'Impossible de traiter votre demande'};
    if(this.mode==='login')this.auth.login(this.email,this.password).subscribe({next:done,error:fail});
    else this.auth.register(this.firstName,this.lastName,this.email,this.password).subscribe({next:()=>this.auth.login(this.email,this.password).subscribe({next:done,error:fail}),error:fail});
  }
}
