import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { environment } from '../environments/environments';
import { provideApiConfiguration } from '../api/api-configuration';
import { ReclamacionService } from './reclamacion.service';

describe('ReclamacionService (cobertura)', () => {
  let service: ReclamacionService;
  let httpMock: HttpTestingController;
  const base = `${environment.urlBase}/api/reclamaciones`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideApiConfiguration(environment.urlBase), ReclamacionService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(ReclamacionService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('obtiene todas las reclamaciones sin filtros', () => {
    service.getAll().subscribe((items) => expect(items).toEqual([]));
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.keys()).toEqual([]);
    req.flush([]);
  });

  it('envía los filtros de estado, usuario y objeto', () => {
    service.getAll('PENDIENTE', 7, 4).subscribe();
    const req = httpMock.expectOne((peticion) => peticion.url === base);
    expect(req.request.params.get('estado')).toBe('PENDIENTE');
    expect(req.request.params.get('usuarioId')).toBe('7');
    expect(req.request.params.get('objetoId')).toBe('4');
    req.flush([]);
  });

  it('obtiene una reclamación por id', () => {
    service.getById(3).subscribe((item) => expect(item.id).toBe(3));
    const req = httpMock.expectOne(`${base}/3`);
    expect(req.request.method).toBe('GET');
    req.flush({ id: 3 });
  });

  it('obtiene las reclamaciones de un usuario', () => {
    service.getByUsuario(7).subscribe((items) => expect(items).toEqual([]));
    const req = httpMock.expectOne(`${base}/usuario/7`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('obtiene las reclamaciones de un objeto', () => {
    service.getByObjeto(4).subscribe((items) => expect(items).toEqual([]));
    const req = httpMock.expectOne(`${base}/objeto/4`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('crea una reclamación', () => {
    const body = { objetoId: 4, usuarioId: 7, mensaje: 'Es mío' };
    service.create(body).subscribe();
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush({ id: 1 });
  });

  it('resuelve una reclamación', () => {
    const body = { estado: 'APROBADA' as const, observacionResolucion: 'Validado' };
    service.resolver(1, body).subscribe();
    const req = httpMock.expectOne(`${base}/1/resolver`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual(body);
    req.flush({ id: 1 });
  });

  it('elimina una reclamación', () => {
    service.delete(1).subscribe();
    const req = httpMock.expectOne(`${base}/1`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
