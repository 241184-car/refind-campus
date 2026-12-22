import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { environment } from '../environments/environments';
import { provideApiConfiguration } from '../api/api-configuration';
import { CategoriaService } from './categoria.service';

describe('CategoriaService', () => {
  let service: CategoriaService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideApiConfiguration(environment.urlBase), CategoriaService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(CategoriaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should get all categorias', () => {
    service.getAll().subscribe((items) => expect(items).toEqual([]));
    const req = httpMock.expectOne(`${environment.urlBase}/api/categorias`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('should create categoria', () => {
    service.create({ nombre: 'Docs' }).subscribe();
    const req = httpMock.expectOne(`${environment.urlBase}/api/categorias`);
    expect(req.request.method).toBe('POST');
    req.flush({ id: 1, nombre: 'Docs', activo: true });
  });
});
