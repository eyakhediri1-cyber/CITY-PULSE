import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';

import { ActivitiesComponent } from './activities.component';

describe('ActivitiesComponent', () => {
  let component: ActivitiesComponent;
  let fixture: ComponentFixture<ActivitiesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ActivitiesComponent],
      providers: [provideHttpClient(), provideRouter([])]
    })
    .compileComponents();
    
    fixture = TestBed.createComponent(ActivitiesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

describe('ActivitiesComponent query params', () => {
  let fixture: ComponentFixture<ActivitiesComponent>;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ActivitiesComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([
        { path: 'activities', component: ActivitiesComponent }
      ])]
    }).compileComponents();
    await TestBed.inject(Router).navigateByUrl('/activities?q=kayak&category=2');
    fixture = TestBed.createComponent(ActivitiesComponent);
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  it('applies the home search and category links', () => {
    http.expectOne(request => request.url.endsWith('/categories')).flush([]);
    const search = http.expectOne(request => request.url.endsWith('/activities/search'));
    expect(search.request.params.get('q')).toBe('kayak');
    search.flush({ content: [], totalElements: 0, totalPages: 0, number: 0, size: 24 });
    expect(fixture.componentInstance.query).toBe('kayak');
    expect(fixture.componentInstance.categoryId).toBe(2);
  });
});
