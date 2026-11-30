import { Routes } from '@angular/router';
import { HomeComponent } from './pages/home/home.component';
import { ActivitiesComponent } from './pages/activities/activities.component';
import { ActivityDetailComponent } from './pages/activity-detail/activity-detail.component';
import { ReservationsComponent } from './pages/reservations/reservations.component';
import { LoginComponent } from './pages/login/login.component';
import { authGuard } from './guards/auth.guard';
import { adminGuard } from './guards/admin.guard';
import { AdminComponent } from './pages/admin/admin.component';
import { WorldPlacesComponent } from './pages/world-places/world-places.component';

export const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'activities', component: ActivitiesComponent },
  { path: 'activities/:id', component: ActivityDetailComponent },
  { path: 'reservations', component: ReservationsComponent, canActivate: [authGuard] },
  { path: 'admin', component: AdminComponent, canActivate: [adminGuard] },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: LoginComponent, data: { mode: 'register' } },
  { path: 'world-places', component: WorldPlacesComponent },
  { path: 'places', component: WorldPlacesComponent },
  { path: 'places/:xid', component: WorldPlacesComponent },
  { path: '**', redirectTo: '' }
];
