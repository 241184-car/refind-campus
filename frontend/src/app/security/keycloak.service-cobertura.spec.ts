import Keycloak from 'keycloak-js';
import type { KeycloakConfig } from 'keycloak-js';

import { environment } from '../environments/environments';
import { KeycloakService } from './keycloak.service';

interface InstanciaKeycloakFalsa {
  init: ReturnType<typeof vi.fn>;
  login: ReturnType<typeof vi.fn>;
  register: ReturnType<typeof vi.fn>;
  logout: ReturnType<typeof vi.fn>;
  updateToken: ReturnType<typeof vi.fn>;
  isTokenExpired: ReturnType<typeof vi.fn>;
  hasRealmRole: ReturnType<typeof vi.fn>;
  authenticated?: boolean;
  token?: string;
  subject?: string;
  tokenParsed?: { sub?: string; preferred_username?: string };
  realmAccess?: { roles: string[] };
}

function crearInstanciaFalsa(): InstanciaKeycloakFalsa {
  return {
    init: vi.fn(),
    login: vi.fn(),
    register: vi.fn(),
    logout: vi.fn(),
    updateToken: vi.fn(),
    isTokenExpired: vi.fn(),
    hasRealmRole: vi.fn()
  };
}

function crearServicio(
  instancia: InstanciaKeycloakFalsa,
  alCrear?: (config: KeycloakConfig) => void
): KeycloakService {
  return new (class extends KeycloakService {
    protected override createKeycloak(config: KeycloakConfig): Keycloak {
      alCrear?.(config);
      return instancia as unknown as Keycloak;
    }
  })();
}

describe('KeycloakService (cobertura)', () => {
  let instancia: InstanciaKeycloakFalsa;
  let servicio: KeycloakService;

  beforeEach(() => {
    instancia = crearInstanciaFalsa();
    instancia.init.mockResolvedValue(true);
    instancia.login.mockResolvedValue(undefined);
    instancia.register.mockResolvedValue(undefined);
    instancia.logout.mockResolvedValue(undefined);
    instancia.updateToken.mockResolvedValue(true);
    instancia.isTokenExpired.mockReturnValue(false);
    instancia.hasRealmRole.mockReturnValue(false);
    instancia.authenticated = false;
    servicio = crearServicio(instancia);
  });

  it('inicializa Keycloak con la configuración del entorno', async () => {
    const configuraciones: KeycloakConfig[] = [];
    servicio = crearServicio(instancia, (config) => configuraciones.push(config));

    await expect(servicio.init()).resolves.toBe(true);

    expect(configuraciones).toEqual([
      {
        url: environment.keycloakUrl,
        realm: environment.keycloakRealm,
        clientId: environment.keycloakClientId
      }
    ]);
    expect(instancia.init).toHaveBeenCalledWith({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      checkLoginIframe: false
    });
  });

  it('construye un cliente real de Keycloak cuando no se sustituye la fábrica', () => {
    class ServicioExpuesto extends KeycloakService {
      crearCliente(config: KeycloakConfig): Keycloak {
        return this.createKeycloak(config);
      }
    }

    const cliente = new ServicioExpuesto().crearCliente({
      url: environment.keycloakUrl,
      realm: environment.keycloakRealm,
      clientId: environment.keycloakClientId
    });

    expect(cliente).toBeInstanceOf(Keycloak);
  });

  it('devuelve valores neutros antes de inicializar', async () => {
    await expect(servicio.login()).resolves.toBeUndefined();
    await expect(servicio.register()).resolves.toBeUndefined();
    await expect(servicio.logout()).resolves.toBeUndefined();
    await expect(servicio.updateToken()).resolves.toBe(false);
    expect(servicio.getToken()).toBeUndefined();
    expect(servicio.isAuthenticated()).toBe(false);
    expect(servicio.getSubject()).toBeUndefined();
    expect(servicio.getUsername()).toBeUndefined();
    expect(servicio.getRoles()).toEqual([]);
    expect(servicio.hasRole('ADMIN')).toBe(false);
    expect(instancia.login).not.toHaveBeenCalled();
    expect(instancia.register).not.toHaveBeenCalled();
    expect(instancia.logout).not.toHaveBeenCalled();
  });

  it('redirige al login usando la uri indicada o el origen actual', async () => {
    await servicio.init();

    await servicio.login('/dashboard');
    await servicio.login();

    expect(instancia.login).toHaveBeenNthCalledWith(1, { redirectUri: '/dashboard' });
    expect(instancia.login).toHaveBeenNthCalledWith(2, { redirectUri: window.location.origin });
  });

  it('redirige al registro usando la uri indicada o el origen actual', async () => {
    await servicio.init();

    await servicio.register('/registro');
    await servicio.register();

    expect(instancia.register).toHaveBeenNthCalledWith(1, { redirectUri: '/registro' });
    expect(instancia.register).toHaveBeenNthCalledWith(2, { redirectUri: window.location.origin });
  });

  it('cierra sesión usando la uri indicada o el origen actual', async () => {
    await servicio.init();

    await servicio.logout('/salir');
    await servicio.logout();

    expect(instancia.logout).toHaveBeenNthCalledWith(1, { redirectUri: '/salir' });
    expect(instancia.logout).toHaveBeenNthCalledWith(2, { redirectUri: window.location.origin });
  });

  it('entrega el token solo si la sesión está autenticada y vigente', async () => {
    await servicio.init();

    instancia.authenticated = true;
    instancia.token = 'token-1';
    instancia.isTokenExpired.mockReturnValue(false);
    expect(servicio.getToken()).toBe('token-1');
    expect(instancia.isTokenExpired).toHaveBeenCalledWith(0);

    instancia.isTokenExpired.mockReturnValue(true);
    expect(servicio.getToken()).toBeUndefined();

    instancia.isTokenExpired.mockReturnValue(false);
    instancia.token = undefined;
    expect(servicio.getToken()).toBeUndefined();

    instancia.token = 'token-2';
    instancia.authenticated = false;
    expect(servicio.getToken()).toBeUndefined();
  });

  it('renueva el token y devuelve falso si falla', async () => {
    await servicio.init();

    instancia.updateToken.mockResolvedValue(true);
    await expect(servicio.updateToken()).resolves.toBe(true);
    expect(instancia.updateToken).toHaveBeenCalledWith(30);

    await expect(servicio.updateToken(120)).resolves.toBe(true);
    expect(instancia.updateToken).toHaveBeenCalledWith(120);

    instancia.updateToken.mockRejectedValue(new Error('expirado'));
    await expect(servicio.updateToken()).resolves.toBe(false);
  });

  it('consulta autenticación, sujeto, usuario, roles y permisos', async () => {
    await servicio.init();

    instancia.authenticated = true;
    expect(servicio.isAuthenticated()).toBe(true);

    instancia.subject = 'sub-1';
    instancia.tokenParsed = { sub: 'sub-2', preferred_username: 'ana' };
    expect(servicio.getSubject()).toBe('sub-1');
    expect(servicio.getUsername()).toBe('ana');

    instancia.subject = undefined;
    expect(servicio.getSubject()).toBe('sub-2');

    instancia.realmAccess = { roles: ['ADMIN', 'ESTUDIANTE'] };
    expect(servicio.getRoles()).toEqual(['ADMIN', 'ESTUDIANTE']);

    instancia.hasRealmRole.mockImplementation((rol: string) => rol === 'ADMIN');
    expect(servicio.hasRole('ADMIN')).toBe(true);
    expect(servicio.hasRole('OTRO')).toBe(false);

    instancia.realmAccess = undefined;
    expect(servicio.getRoles()).toEqual([]);

    instancia.tokenParsed = undefined;
    expect(servicio.getSubject()).toBeUndefined();
    expect(servicio.getUsername()).toBeUndefined();
  });
});
