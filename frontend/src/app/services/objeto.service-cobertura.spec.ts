import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { environment } from '../environments/environments';
import { provideApiConfiguration } from '../api/api-configuration';
import { ObjetoService } from './objeto.service';

describe('ObjetoService (cobertura)', () => {
  let service: ObjetoService;
  let httpMock: HttpTestingController;
  const base = `${environment.urlBase}/api/objetos`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideApiConfiguration(environment.urlBase), ObjetoService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(ObjetoService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('obtiene todos los objetos sin filtros', () => {
    service.getAll().subscribe((items) => expect(items).toEqual([]));
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.keys()).toEqual([]);
    req.flush([]);
  });

  it('envía todos los filtros y recorta el texto de búsqueda', () => {
    service.getAll({ q: '  mochila  ', categoriaId: 2, tipo: 'PERDIDO', estado: 'REGISTRADO' }).subscribe();
    const req = httpMock.expectOne((peticion) => peticion.url === base);
    expect(req.request.params.get('q')).toBe('mochila');
    expect(req.request.params.get('categoriaId')).toBe('2');
    expect(req.request.params.get('tipo')).toBe('PERDIDO');
    expect(req.request.params.get('estado')).toBe('REGISTRADO');
    req.flush([]);
  });

  it('ignora filtros vacíos o en blanco', () => {
    service.getAll({ q: '   ', categoriaId: null, tipo: null, estado: null }).subscribe();
    const req = httpMock.expectOne((peticion) => peticion.url === base);
    expect(req.request.params.keys()).toEqual([]);
    req.flush([]);
  });

  it('obtiene un objeto por id', () => {
    service.getById(6).subscribe((item) => expect(item.id).toBe(6));
    const req = httpMock.expectOne(`${base}/6`);
    expect(req.request.method).toBe('GET');
    req.flush({ id: 6 });
  });

  it('crea un objeto', () => {
    const body = {
      titulo: 'Mochila',
      descripcion: 'Azul',
      tipo: 'PERDIDO' as const,
      categoriaId: 1,
      fechaEvento: '2026-01-01T10:00:00',
      lugar: 'Aula 1'
    };
    service.create(body).subscribe();
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush({ id: 11 });
  });

  it('actualiza un objeto', () => {
    const body = {
      titulo: 'Mochila',
      descripcion: 'Azul',
      tipo: 'PERDIDO' as const,
      categoriaId: 1,
      fechaEvento: '2026-01-01T10:00:00',
      lugar: 'Aula 1'
    };
    service.update(11, body).subscribe();
    const req = httpMock.expectOne(`${base}/11`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(body);
    req.flush({ id: 11 });
  });

  it('aplica un patch parcial a un objeto', () => {
    service.patch(11, { estado: 'CERRADO' }).subscribe();
    const req = httpMock.expectOne(`${base}/11`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ estado: 'CERRADO' });
    req.flush({ id: 11 });
  });

  it('elimina un objeto', () => {
    service.delete(11).subscribe();
    const req = httpMock.expectOne(`${base}/11`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
