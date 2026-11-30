import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient, withInterceptors } from '@angular/common/http';

import { HttpClient } from '@angular/common/http';
import { LoadingService } from '../services/loading.service';
import { loadingInterceptor } from './loading.interceptor';

describe('loadingInterceptor', () => {
  it('should show and hide loading', () => {
    TestBed.configureTestingModule({
      providers: [
        LoadingService,
        provideHttpClient(withInterceptors([loadingInterceptor])),
        provideHttpClientTesting()
      ]
    });

    const loadingService = TestBed.inject(LoadingService);
    const httpMock = TestBed.inject(HttpTestingController);
    const http = TestBed.inject(HttpClient);

    expect(loadingService.isLoading()).toBe(0);
    http.get('/test').subscribe();
    expect(loadingService.isLoading()).toBe(1);
    httpMock.expectOne('/test').flush({});
    expect(loadingService.isLoading()).toBe(0);
    httpMock.verify();
  });
});
