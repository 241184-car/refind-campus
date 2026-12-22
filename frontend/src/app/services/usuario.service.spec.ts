import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { environment } from '../environments/environments';
import { provideApiConfiguration } from '../api/api-configuration';
import { UsuarioService } from './usuario.service';

describe('UsuarioService', () => {
  let service: UsuarioService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideApiConfiguration(environment.urlBase), UsuarioService, provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(UsuarioService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('should get all users', () => {
    service.getAll().subscribe((users) => expect(users).toEqual([]));
    const req = httpMock.expectOne(`${environment.urlBase}/api/usuarios`);
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('should get user by id', () => {
    service.getById(1).subscribe((user) => expect(user.id).toBe(1));
    const req = httpMock.expectOne(`${environment.urlBase}/api/usuarios/1`);
    expect(req.request.method).toBe('GET');
    req.flush({ id: 1, keycloakId: 'kc-1', nombre: 'Ana', apellido: 'Quispe', email: 'a@test.com', rol: 'ESTUDIANTE', estado: 'ACTIVO' });
  });

  it('should create user', () => {
    service.create({ keycloakId: 'kc-1', nombre: 'Ana', apellido: 'Quispe', email: 'a@test.com' }).subscribe();
    const req = httpMock.expectOne(`${environment.urlBase}/api/usuarios`);
    expect(req.request.method).toBe('POST');
    req.flush({ id: 1, keycloakId: 'kc-1', nombre: 'Ana', apellido: 'Quispe', email: 'a@test.com', rol: 'ESTUDIANTE', estado: 'ACTIVO' });
  });
});
