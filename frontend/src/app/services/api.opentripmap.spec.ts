import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApiService } from './api.service';

describe('ApiService Geoapify', () => {
  let service: ApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(ApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('requests worldwide place search with city, country and filters', () => {
    service.searchWorldPlaces('Paris', 'France', 'museums', 10000, 20, 0).subscribe(result => {
      expect(result.source).toBe('GEOAPIFY');
      expect(result.city).toBe('Paris');
    });
    const req = http.expectOne(request => request.url.endsWith('/opentripmap/search') &&
      request.params.get('city') === 'Paris' && request.params.get('country') === 'France');
    req.flush({ source: 'GEOAPIFY', city: 'Paris', country: 'France', latitude: 48.8566,
      longitude: 2.3522, radius: 10000, limit: 20, offset: 0, places: [], attribution: 'ODbL' });
  });

  it('requests place details by xid', () => {
    service.getWorldPlaceDetails('Q1').subscribe(place => {
      expect(place.xid).toBe('Q1');
      expect(place.reservable).toBeFalse();
    });
    const req = http.expectOne(request => request.url.endsWith('/opentripmap/places/Q1'));
    req.flush({ source: 'GEOAPIFY', xid: 'Q1', name: 'Louvre', latitude: 48.8606,
      longitude: 2.3376, reservable: false });
  });
});
