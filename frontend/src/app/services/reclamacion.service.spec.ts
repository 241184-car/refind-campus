import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { environment } from '../environments/environments';
import { provideApiConfiguration } from '../api/api-configuration';
import { ReclamacionService } from './reclamacion.service';

describe('ReclamacionService', () => {
  let service: ReclamacionService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideApiConfiguration(environment.urlBase), ReclamacionService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(ReclamacionService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should get all reclamaciones', () => {
    service.getAll().subscribe((items) => expect(items).toEqual([]));
    const req = httpMock.expectOne(`${environment.urlBase}/api/reclamaciones`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('should create reclamacion', () => {
    service.create({ objetoId: 1, usuarioId: 1, mensaje: 'Mensaje' }).subscribe();
    const req = httpMock.expectOne(`${environment.urlBase}/api/reclamaciones`);
    expect(req.request.method).toBe('POST');
    req.flush({ id: 1, objetoId: 1, usuarioId: 1, mensaje: 'Mensaje', estado: 'PENDIENTE' });
  });
});
