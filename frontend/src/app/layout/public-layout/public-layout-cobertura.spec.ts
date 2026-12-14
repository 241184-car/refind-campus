import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { KeycloakService } from '../../services/keycloak.service';

import { PublicLayout } from './public-layout';

function montar(estado: { autenticado: boolean; roles?: string[]; usuario?: string | undefined }) {
  const keycloak = {
    isAuthenticated: vi.fn(() => estado.autenticado),
    hasRole: vi.fn((rol: string) => (estado.roles ?? []).includes(rol)),
    getUsername: vi.fn(() => estado.usuario),
    login: vi.fn(() => Promise.resolve()),
    register: vi.fn(() => Promise.resolve()),
    logout: vi.fn(() => Promise.resolve())
  };

  TestBed.configureTestingModule({
    imports: [PublicLayout],
    providers: [
      provideRouter([]),
      { provide: KeycloakService, useValue: keycloak }
    ]
  });

  const fixture = TestBed.createComponent(PublicLayout);
  fixture.detectChanges();
  return { fixture, keycloak };
}

function boton(fixture: any, texto: string): HTMLButtonElement {
  const encontrado = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('button'))
    .find((elemento) => elemento.textContent?.trim() === texto);
  if (!encontrado) throw new Error(`No se encontró el botón ${texto}`);
  return encontrado as HTMLButtonElement;
}

describe('PublicLayout (cobertura)', () => {
  it('muestra ingresar y registrarse cuando no hay sesión', () => {
    const { fixture } = montar({ autenticado: false });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).toContain('ReFind Campus');
    expect(texto).toContain('Ingresar');
    expect(texto).toContain('Registrarse');
    expect(texto).not.toContain('Salir');
    expect(texto).not.toContain('Dashboard');
  });

  it('inicia sesión y registro desde los botones públicos', () => {
    const { fixture, keycloak } = montar({ autenticado: false });

    boton(fixture, 'Ingresar').click();
    boton(fixture, 'Registrarse').click();

    expect(keycloak.login).toHaveBeenCalledTimes(1);
    expect(keycloak.register).toHaveBeenCalledTimes(1);
  });

  it('un administrador ve dashboard, usuarios y opciones de gestión', () => {
    const { fixture } = montar({
      autenticado: true,
      roles: ['ADMIN', 'ESTUDIANTE'],
      usuario: 'admin'
    });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).toContain('Dashboard');
    expect(texto).toContain('Usuarios');
    expect(texto).toContain('Categorías');
    expect(texto).toContain('Coincidencias');
    expect(texto).toContain('Reclamaciones');
    expect(texto).toContain('Registrar');
    expect(texto).toContain('admin');
    expect(texto).toContain('Salir');
    expect(texto).not.toContain('Ingresar');
  });

  it('un estudiante no ve dashboard ni usuarios pero sí categorías', () => {
    const { fixture } = montar({
      autenticado: true,
      roles: ['ESTUDIANTE'],
      usuario: 'ana'
    });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).toContain('Categorías');
    expect(texto).not.toContain('Dashboard');
    expect(texto).not.toContain('Usuarios');
    expect(texto).toContain('ana');
  });

  it('usa el nombre genérico cuando no hay usuario en el token', () => {
    const { fixture } = montar({ autenticado: true, roles: [] });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).toContain('Usuario');
    expect(texto).not.toContain('Categorías');
  });

  it('cierra sesión desde el botón Salir', () => {
    const { fixture, keycloak } = montar({ autenticado: true, roles: ['ADMIN'], usuario: 'admin' });

    boton(fixture, 'Salir').click();

    expect(keycloak.logout).toHaveBeenCalledTimes(1);
  });
});
