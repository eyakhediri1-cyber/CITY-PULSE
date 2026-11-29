import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface Category { id: number; name: string; description: string; icon: string; }
export interface Activity { id: number; title: string; description: string; location: string; address: string; latitude: number | null; longitude: number | null; startDate: string; endDate: string; price: number; capacity: number; availablePlaces: number; imageUrl: string; category: Category; }
export interface Page<T> { content: T[]; totalElements: number; totalPages: number; number: number; size: number; }
export interface Reservation { id: number; reservationReference: string; userId: number; activityId: number; activityTitle: string; numberOfPlaces: number; totalPrice: number; status: string; reservationDate: string; }

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiUrl;

  getActivities(page = 0, size = 12): Observable<Page<Activity>> {
    return this.http.get<Page<Activity>>(`${this.baseUrl}/activities`, { params: { page, size } });
  }
  searchActivities(query: string, page = 0, size = 12): Observable<Page<Activity>> {
    return this.http.get<Page<Activity>>(`${this.baseUrl}/activities/search`, { params: { q: query, page, size } });
  }
  getActivity(id: number): Observable<Activity> {
    return this.http.get<Activity>(`${this.baseUrl}/activities/${id}`);
  }
  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.baseUrl}/categories`);
  }
  getWeather(city: string): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/weather`, { params: { city } });
  }
  createReservation(activityId: number, numberOfPlaces: number): Observable<Reservation> {
    return this.http.post<Reservation>(`${this.baseUrl}/reservations`, { activityId, numberOfPlaces });
  }
  getMyReservations(): Observable<Page<Reservation>> {
    return this.http.get<Page<Reservation>>(`${this.baseUrl}/reservations/me`);
  }
  cancelReservation(id: number): Observable<Reservation> {
    return this.http.put<Reservation>(`${this.baseUrl}/reservations/${id}/cancel`, {});
  }
}
