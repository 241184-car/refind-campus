import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { environment } from '../environments/environments';
import { ObjetoService } from './objeto.service';

describe('ObjetoService', () => {
  let service: ObjetoService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ObjetoService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(ObjetoService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should get all objetos', () => {
    service.getAll().subscribe((items) => expect(items).toEqual([]));
    const req = httpMock.expectOne(`${environment.urlBase}/api/objetos`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('should get objeto by id', () => {
    service.getById(1).subscribe((item) => expect(item.id).toBe(1));
    const req = httpMock.expectOne(`${environment.urlBase}/api/objetos/1`);
    expect(req.request.method).toBe('GET');
    req.flush({ id: 1, titulo: 'Objeto', descripcion: 'Desc', tipo: 'PERDIDO', categoriaId: 1, usuarioId: 1, fechaEvento: '2026-01-01T10:00:00', lugar: 'Aula', estado: 'REGISTRADO' });
  });
});
