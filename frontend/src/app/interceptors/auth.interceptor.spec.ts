import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { vi } from 'vitest';

import { environment } from '../environments/environments';
import { KeycloakService } from '../services/keycloak.service';
import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  const url = `${environment.urlBase}/api/objetos`;
  const keycloak = {
    isAuthenticated: vi.fn<() => boolean>(),
    updateToken: vi.fn<() => Promise<boolean>>(),
    getToken: vi.fn<() => string | undefined>()
  };
  let testing: HttpTestingController;
  let http: HttpClient;

  beforeEach(() => {
    vi.resetAllMocks();
    keycloak.isAuthenticated.mockReturnValue(true);
    keycloak.updateToken.mockResolvedValue(false);
    TestBed.configureTestingModule({
      providers: [
        { provide: KeycloakService, useValue: keycloak },
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting()
      ]
    });
    testing = TestBed.inject(HttpTestingController);
    http = TestBed.inject(HttpClient);
  });

  afterEach(() => testing.verify());

  it('adjunta el token válido incluso si no necesita renovarse', async () => {
    keycloak.getToken.mockReturnValue('token-vigente');
    http.get(url).subscribe();
    await Promise.resolve();

    const request = testing.expectOne(url);
    expect(request.request.headers.get('Authorization')).toBe('Bearer token-vigente');
    request.flush([]);
  });

  it('mantiene disponible la lectura pública cuando solo queda un token vencido', async () => {
    keycloak.updateToken.mockRejectedValue(new Error('No se pudo renovar'));
    http.get(url).subscribe();
    await Promise.resolve();

    const request = testing.expectOne(url);
    expect(request.request.headers.has('Authorization')).toBe(false);
    request.flush([]);
  });

  it('no intenta renovar ni adjunta un token para un usuario anónimo', () => {
    keycloak.isAuthenticated.mockReturnValue(false);
    http.get(url).subscribe();

    const request = testing.expectOne(url);
    expect(request.request.headers.has('Authorization')).toBe(false);
    expect(keycloak.updateToken).not.toHaveBeenCalled();
    request.flush([]);
  });

  it('no envía el token del usuario fuera de la API configurada', () => {
    const other = 'https://example.com/api/objetos';
    http.get(other).subscribe();

    const request = testing.expectOne(other);
    expect(request.request.headers.has('Authorization')).toBe(false);
    expect(keycloak.updateToken).not.toHaveBeenCalled();
    request.flush([]);
  });
});

describe('KeycloakService.getToken', () => {
  it('entrega solo el token vigente de una sesión autenticada', () => {
    const service = new KeycloakService();
    const session = { authenticated: true, token: 'token-vigente', isTokenExpired: vi.fn(() => false) };
    Object.assign(service, { keycloak: session });

    expect(service.getToken()).toBe('token-vigente');
    session.isTokenExpired.mockReturnValue(true);
    expect(service.getToken()).toBeUndefined();
    session.isTokenExpired.mockReturnValue(false);
    session.authenticated = false;
    expect(service.getToken()).toBeUndefined();
  });
});
