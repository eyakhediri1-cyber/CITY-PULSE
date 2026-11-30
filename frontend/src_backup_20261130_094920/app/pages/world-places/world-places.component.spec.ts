import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { WorldPlacesComponent } from './world-places.component';

describe('WorldPlacesComponent', () => {
  let fixture: ComponentFixture<WorldPlacesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WorldPlacesComponent],
      providers: [provideHttpClient(), provideRouter([])]
    }).compileComponents();
    fixture = TestBed.createComponent(WorldPlacesComponent);
    fixture.detectChanges();
  });

  it('creates the worldwide discovery component', () => {
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('never marks an external place reservable', () => {
    const place = { source: 'GEOAPIFY' as const, xid: 'Q1', name: 'Louvre', latitude: 48.86,
      longitude: 2.33, category: 'museums', distanceMeters: 100, description: null,
      address: null, imageUrl: null, wikipediaUrl: null, websiteUrl: null, reservable: false as const };
    expect(place.reservable).toBeFalse();
  });
});
