import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { environment } from '../environments/environments';
import { UsuarioService } from './usuario.service';

describe('UsuarioService (cobertura)', () => {
  let service: UsuarioService;
  let httpMock: HttpTestingController;
  const base = `${environment.urlBase}/api/usuarios`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [UsuarioService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(UsuarioService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('obtiene todos los usuarios sin filtros', () => {
    service.getAll().subscribe((items) => expect(items).toEqual([]));
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.keys()).toEqual([]);
    req.flush([]);
  });

  it('envía los filtros de rol y estado', () => {
    service.getAll('ADMIN', 'ACTIVO').subscribe();
    const req = httpMock.expectOne((peticion) => peticion.url === base);
    expect(req.request.params.get('rol')).toBe('ADMIN');
    expect(req.request.params.get('estado')).toBe('ACTIVO');
    req.flush([]);
  });

  it('obtiene un usuario por id', () => {
    service.getById(5).subscribe((item) => expect(item.id).toBe(5));
    const req = httpMock.expectOne(`${base}/5`);
    expect(req.request.method).toBe('GET');
    req.flush({ id: 5 });
  });

  it('obtiene un usuario por keycloakId codificando el valor', () => {
    service.getByKeycloakId('kc con espacio/1').subscribe();
    const req = httpMock.expectOne(`${base}/keycloak/kc%20con%20espacio%2F1`);
    expect(req.request.method).toBe('GET');
    req.flush({ id: 5 });
  });

  it('obtiene el perfil del usuario autenticado', () => {
    service.getMe().subscribe((item) => expect(item.id).toBe(5));
    const req = httpMock.expectOne(`${base}/me`);
    expect(req.request.method).toBe('GET');
    req.flush({ id: 5 });
  });

  it('crea un usuario', () => {
    const body = {
      keycloakId: 'kc-5',
      nombre: 'Ana',
      apellido: 'Quispe',
      email: 'ana@test.com'
    };
    service.create(body).subscribe();
    const req = httpMock.expectOne(base);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);
    req.flush({ id: 5 });
  });

  it('actualiza el perfil de un usuario', () => {
    const body = { nombre: 'Ana', apellido: 'Quispe', email: 'ana@test.com', telefono: null };
    service.updateProfile(5, body).subscribe();
    const req = httpMock.expectOne(`${base}/5/perfil`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(body);
    req.flush({ id: 5 });
  });

  it('actualiza el estado de un usuario', () => {
    service.updateEstado(5, { estado: 'BLOQUEADO' }).subscribe();
    const req = httpMock.expectOne(`${base}/5/estado`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ estado: 'BLOQUEADO' });
    req.flush({ id: 5 });
  });

  it('actualiza el rol de un usuario', () => {
    service.updateRol(5, { rol: 'ADMIN' }).subscribe();
    const req = httpMock.expectOne(`${base}/5/rol`);
    expect(req.request.method).toBe('PATCH');
    expect(req.request.body).toEqual({ rol: 'ADMIN' });
    req.flush({ id: 5 });
  });

  it('elimina un usuario', () => {
    service.delete(5).subscribe();
    const req = httpMock.expectOne(`${base}/5`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });
});
