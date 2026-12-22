import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { environment } from '../environments/environments';
import { provideApiConfiguration } from '../api/api-configuration';
import { CategoriaService } from './categoria.service';

describe('CategoriaService (cobertura)', () => {
  let service: CategoriaService;
  let httpMock: HttpTestingController;
  const base = `${environment.urlBase}/api/categorias`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideApiConfiguration(environment.urlBase), CategoriaService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(CategoriaService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('obtiene todas las categorías', () => {
    service.getAll().subscribe((items) => expect(items).toEqual([]));
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('obtiene una categoría por id', () => {
    service.getById(4).subscribe((item) => expect(item.id).toBe(4));
    const req = httpMock.expectOne(`${base}/4`);
    expect(req.request.method).toBe('GET');
    req.flush({ id: 4, nombre: 'Útiles', activo: true });
  });

  it('crea una categoría', () => {
    service.create({ nombre: 'Libros', descripcion: 'Textos' }).subscribe();
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ nombre: 'Libros', descripcion: 'Textos' });
    req.flush({ id: 1, nombre: 'Libros', activo: true });
  });

  it('actualiza una categoría', () => {
    service.update(2, { nombre: 'Nuevo', activo: false }).subscribe();
    const req = httpMock.expectOne(`${base}/2`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({ nombre: 'Nuevo', activo: false });
    req.flush({ id: 2, nombre: 'Nuevo', activo: false });
  });

  it('aplica un patch parcial a una categoría', () => {
    service.patch(3, { descripcion: 'Solo descripción' }).subscribe();
    const req = httpMock.expectOne(`${base}/3`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ descripcion: 'Solo descripción' });
    req.flush({ id: 3, nombre: 'X', activo: true });
  });

  it('elimina una categoría', () => {
    service.delete(5).subscribe();
    const req = httpMock.expectOne(`${base}/5`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
