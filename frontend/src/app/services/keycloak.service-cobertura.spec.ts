import { environment } from '../environments/environments';

const { instancia, Constructor } = vi.hoisted(() => {
  const instancia: any = {
    init: vi.fn(),
    login: vi.fn(),
    register: vi.fn(),
    logout: vi.fn(),
    updateToken: vi.fn(),
    isTokenExpired: vi.fn(),
    hasRealmRole: vi.fn()
  };
  const Constructor = vi.fn(function (this: unknown) {
    return instancia;
  });
  return { instancia, Constructor };
});

vi.mock('keycloak-js', () => ({ default: Constructor }));

import { KeycloakService } from './keycloak.service';

describe('KeycloakService (cobertura)', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    instancia.authenticated = false;
    instancia.token = undefined;
    instancia.subject = undefined;
    instancia.tokenParsed = undefined;
    instancia.realmAccess = undefined;
  });

  it('inicializa Keycloak con la configuración del entorno', async () => {
    instancia.init.mockResolvedValue(true);
    const servicio = new KeycloakService();

    await expect(servicio.init()).resolves.toBe(true);

    expect(Constructor).toHaveBeenCalledWith({
      url: environment.keycloakUrl,
      realm: environment.keycloakRealm,
      clientId: environment.keycloakClientId
    });
    expect(instancia.init).toHaveBeenCalledWith({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      checkLoginIframe: false
    });
  });

  it('devuelve valores neutros antes de inicializar', async () => {
    const servicio = new KeycloakService();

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
    instancia.init.mockResolvedValue(true);
    instancia.login.mockResolvedValue(undefined);
    const servicio = new KeycloakService();
    await servicio.init();

    await servicio.login('/dashboard');
    await servicio.login();

    expect(instancia.login).toHaveBeenNthCalledWith(1, { redirectUri: '/dashboard' });
    expect(instancia.login).toHaveBeenNthCalledWith(2, { redirectUri: window.location.origin });
  });

  it('redirige al registro usando la uri indicada o el origen actual', async () => {
    instancia.init.mockResolvedValue(true);
    instancia.register.mockResolvedValue(undefined);
    const servicio = new KeycloakService();
    await servicio.init();

    await servicio.register('/registro');
    await servicio.register();

    expect(instancia.register).toHaveBeenNthCalledWith(1, { redirectUri: '/registro' });
    expect(instancia.register).toHaveBeenNthCalledWith(2, { redirectUri: window.location.origin });
  });

  it('cierra sesión usando la uri indicada o el origen actual', async () => {
    instancia.init.mockResolvedValue(true);
    instancia.logout.mockResolvedValue(undefined);
    const servicio = new KeycloakService();
    await servicio.init();

    await servicio.logout('/salir');
    await servicio.logout();

    expect(instancia.logout).toHaveBeenNthCalledWith(1, { redirectUri: '/salir' });
    expect(instancia.logout).toHaveBeenNthCalledWith(2, { redirectUri: window.location.origin });
  });

  it('entrega el token solo si la sesión está autenticada y vigente', async () => {
    instancia.init.mockResolvedValue(true);
    const servicio = new KeycloakService();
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
    instancia.init.mockResolvedValue(true);
    const servicio = new KeycloakService();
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
    instancia.init.mockResolvedValue(true);
    const servicio = new KeycloakService();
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
