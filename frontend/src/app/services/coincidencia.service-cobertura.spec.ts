import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { environment } from '../environments/environments';
import { provideApiConfiguration } from '../api/api-configuration';
import { CoincidenciaService } from './coincidencia.service';

describe('CoincidenciaService (cobertura)', () => {
  let service: CoincidenciaService;
  let httpMock: HttpTestingController;
  const base = `${environment.urlBase}/api/coincidencias`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideApiConfiguration(environment.urlBase), CoincidenciaService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(CoincidenciaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('obtiene todas las coincidencias sin filtros', () => {
    service.getAll().subscribe((items) => expect(items).toEqual([]));
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.keys()).toEqual([]);
    req.flush([]);
  });

  it('envía los tres filtros de coincidencias', () => {
    service.getAll('PENDIENTE', 3, 4).subscribe();
    const req = httpMock.expectOne((peticion) => peticion.url === base);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('estado')).toBe('PENDIENTE');
    expect(req.request.params.get('objetoPerdidoId')).toBe('3');
    expect(req.request.params.get('objetoEncontradoId')).toBe('4');
    req.flush([]);
  });

  it('obtiene una coincidencia por id', () => {
    service.getById(8).subscribe((item) => expect(item.id).toBe(8));
    const req = httpMock.expectOne(`${base}/8`);
    expect(req.request.method).toBe('GET');
    req.flush({ id: 8 });
  });

  it('crea una coincidencia', () => {
    const body = { objetoPerdidoId: 1, objetoEncontradoId: 2, observacion: 'Coinciden' };
    service.create(body).subscribe();
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush({ id: 9 });
  });

  it('actualiza una coincidencia', () => {
    const body = { objetoPerdidoId: 1, objetoEncontradoId: 2, estado: 'CONFIRMADA' as const };
    service.update(9, body).subscribe();
    const req = httpMock.expectOne(`${base}/9`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(body);
    req.flush({ id: 9 });
  });

  it('actualiza el estado de una coincidencia', () => {
    const body = { estado: 'CONFIRMADA' as const };
    service.updateEstado(9, body).subscribe();
    const req = httpMock.expectOne(`${base}/9/estado`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual(body);
    req.flush({ id: 9 });
  });

  it('elimina una coincidencia', () => {
    service.delete(9).subscribe();
    const req = httpMock.expectOne(`${base}/9`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
