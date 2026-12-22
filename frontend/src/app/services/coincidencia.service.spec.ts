import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { environment } from '../environments/environments';
import { provideApiConfiguration } from '../api/api-configuration';
import { CoincidenciaService } from './coincidencia.service';

describe('CoincidenciaService', () => {
  let service: CoincidenciaService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideApiConfiguration(environment.urlBase), CoincidenciaService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(CoincidenciaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should get all coincidencias', () => {
    service.getAll().subscribe((items) => expect(items).toEqual([]));
    const req = httpMock.expectOne(`${environment.urlBase}/api/coincidencias`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('should create coincidencia', () => {
    service.create({ objetoPerdidoId: 1, objetoEncontradoId: 2 }).subscribe();
    const req = httpMock.expectOne(`${environment.urlBase}/api/coincidencias`);
    expect(req.request.method).toBe('POST');
    req.flush({ id: 1, objetoPerdidoId: 1, objetoEncontradoId: 2, puntaje: 0, estado: 'SUGERIDA' });
  });
});
