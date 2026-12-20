import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router } from '@angular/router';
import { MessageService } from 'primeng/api';
import { of, Subject, throwError } from 'rxjs';

import { Usuario } from '../../../models/usuario.model';
import { UsuarioFacade } from '../../../facade/usuario.facade';
import { KeycloakService } from '../../../security/keycloak.service';

import { UsuarioPerfil } from './usuario-perfil';

const perfil: Usuario = {
  id: 5,
  keycloakId: 'kc-ana',
  nombre: 'Ana',
  apellido: 'Quispe',
  email: 'ana@test.com',
  telefono: '999111222',
  rol: 'ESTUDIANTE',
  estado: 'ACTIVO'
};

function montar(opciones: {
  perfil?: Usuario;
  me?: any;
  getById?: any;
  admin?: boolean;
  routeId?: string;
} = {}) {
  const facade = {
    getMe: vi.fn(opciones.me ?? (() => of(opciones.perfil ?? perfil))),
    getById: opciones.getById ?? vi.fn(() => of(opciones.perfil ?? perfil)),
    updateProfile: vi.fn(() => of({ ...(opciones.perfil ?? perfil), nombre: 'Ana María' }))
  };
  const router = { navigate: vi.fn() };
  const message = { add: vi.fn() };
  const keycloak = { hasRole: vi.fn(() => opciones.admin ?? false) };

  TestBed.configureTestingModule({
    imports: [UsuarioPerfil],
    providers: [
      { provide: UsuarioFacade, useValue: facade },
      { provide: KeycloakService, useValue: keycloak },
      {
        provide: ActivatedRoute,
        useValue: { snapshot: { paramMap: { get: () => opciones.routeId ?? '5' } } }
      },
      { provide: Router, useValue: router },
      { provide: MessageService, useValue: message }
    ]
  });

  const fixture = TestBed.createComponent(UsuarioPerfil);
  fixture.detectChanges();
  return { fixture, facade, router, message, keycloak };
}

describe('UsuarioPerfil (cobertura)', () => {
  it('carga el perfil propio mediante /me y llena el formulario', () => {
    const { fixture, facade } = montar();
    const componente = fixture.componentInstance;
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(facade.getMe).toHaveBeenCalled();
    expect(facade.getById).not.toHaveBeenCalled();
    expect(componente.usuario).toEqual(perfil);
    expect(componente.loading).toBe(false);
    expect(componente.form.get('nombre')?.value).toBe('Ana');
    expect(componente.form.get('email')?.value).toBe('ana@test.com');
    expect(texto).toContain('Ana Quispe');
    expect(texto).toContain('AQ');
  });

  it('un administrador puede cargar el perfil de otro usuario por id', () => {
    const otro: Usuario = { ...perfil, id: 9, keycloakId: 'kc-otro', nombre: 'Luis', apellido: 'Rojas' };
    const { fixture, facade, router } = montar({
      admin: true,
      routeId: '9',
      getById: vi.fn(() => of(otro))
    });
    const componente = fixture.componentInstance;

    expect(facade.getById).toHaveBeenCalledWith(9);
    expect(componente.usuario).toEqual(otro);
    expect(router.navigate).not.toHaveBeenCalled();
  });

  it('un estudiante que abre otro perfil es redirigido al suyo', () => {
    const { fixture, router } = montar({ admin: false, routeId: '9' });
    const componente = fixture.componentInstance;

    expect(router.navigate).toHaveBeenCalledWith(['/perfil', 5]);
    expect(componente.usuario).toEqual(perfil);
  });

  it('muestra el estado de carga mientras responde el servicio', () => {
    const pendiente = new Subject<Usuario>();
    const { fixture } = montar({ me: () => pendiente.asObservable() });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(fixture.componentInstance.loading).toBe(true);
    expect(texto).toContain('Cargando perfil...');
  });

  it('muestra un error si no se puede cargar el perfil', () => {
    const { fixture } = montar({ me: () => throwError(() => new Error('404')) });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(fixture.componentInstance.loading).toBe(false);
    expect(fixture.componentInstance.error).toBe('No se pudo cargar el perfil.');
    expect(texto).toContain('No se pudo cargar el perfil.');
  });

  it('no guarda si el formulario es inválido', () => {
    const { fixture, facade } = montar();
    const componente = fixture.componentInstance;
    componente.form.patchValue({ nombre: '', email: 'invalido' });

    componente.guardar();

    expect(facade.updateProfile).not.toHaveBeenCalled();
    expect(componente.form.get('nombre')?.touched).toBe(true);
  });

  it('no guarda si todavía no se cargó el perfil', () => {
    const { fixture, facade } = montar({ me: () => throwError(() => new Error('404')) });
    const componente = fixture.componentInstance;
    componente.form.setValue({ nombre: 'X', apellido: 'Y', email: 'x@y.com', telefono: '' });

    componente.guardar();

    expect(facade.updateProfile).not.toHaveBeenCalled();
  });

  it('actualiza el perfil con los datos del formulario', () => {
    const { fixture, facade, message } = montar();
    const componente = fixture.componentInstance;
    componente.form.patchValue({ nombre: 'Ana María', telefono: '' });

    componente.guardar();

    expect(facade.updateProfile).toHaveBeenCalledWith(5, {
      nombre: 'Ana María',
      apellido: 'Quispe',
      email: 'ana@test.com',
      telefono: null
    });
    expect(componente.saving).toBe(false);
    expect(componente.usuario?.nombre).toBe('Ana María');
    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ summary: 'Actualizado' }));
  });

  it('informa el error al actualizar el perfil', () => {
    const { fixture, facade } = montar();
    facade.updateProfile.mockReturnValue(throwError(() => new Error('500')));
    const componente = fixture.componentInstance;

    componente.guardar();

    expect(componente.saving).toBe(false);
    expect(componente.error).toBe('No se pudo actualizar el perfil.');
  });
});
