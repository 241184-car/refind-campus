import { TestBed } from '@angular/core/testing';
import { ConfirmationService, MessageService } from 'primeng/api';
import { of, Subject, throwError } from 'rxjs';

import { Usuario } from '../../../models/usuario.model';
import { UsuarioFacade } from '../../../facade/usuario.facade';

import { UsuarioList } from './usuario-list';

const ana: Usuario = {
  id: 1,
  keycloakId: 'kc-ana',
  nombre: 'Ana',
  apellido: 'Quispe',
  email: 'ana@test.com',
  telefono: '999111222',
  rol: 'ESTUDIANTE',
  estado: 'ACTIVO'
};

const luis: Usuario = {
  id: 2,
  keycloakId: 'kc-luis',
  nombre: 'Luis',
  apellido: 'Ramos',
  email: 'luis@test.com',
  telefono: null,
  rol: 'ADMIN',
  estado: 'INACTIVO'
};

function montar(opciones: { usuarios?: any; getAll?: any } = {}) {
  const facade = {
    getAll: opciones.getAll ?? vi.fn(() => of(opciones.usuarios ?? [ana, luis])),
    create: vi.fn(() => of(ana)),
    updateProfile: vi.fn(() => of(ana)),
    updateEstado: vi.fn(() => of(ana)),
    delete: vi.fn(() => of(void 0))
  };
  const confirmation = { confirm: vi.fn() };
  const message = { add: vi.fn() };

  TestBed.configureTestingModule({
    imports: [UsuarioList],
    providers: [
      { provide: UsuarioFacade, useValue: facade },
      { provide: ConfirmationService, useValue: confirmation },
      { provide: MessageService, useValue: message }
    ]
  });

  const fixture = TestBed.createComponent(UsuarioList);
  fixture.detectChanges();
  return { fixture, facade, confirmation, message };
}

describe('UsuarioList (cobertura)', () => {
  it('carga y renderiza los usuarios sincronizados', () => {
    const { fixture } = montar();
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(fixture.componentInstance.usuarios).toEqual([ana, luis]);
    expect(fixture.componentInstance.loadingList).toBe(false);
    expect(texto).toContain('Ana Quispe');
    expect(texto).toContain('luis@test.com');
    expect(texto).toContain('ESTUDIANTE');
    expect(texto).toContain('INACTIVO');
  });

  it('muestra el mensaje vacío cuando no hay usuarios', () => {
    const { fixture } = montar({ usuarios: [] });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).toContain('No hay usuarios registrados.');
  });

  it('muestra el estado de carga mientras la lista no responde', () => {
    const pendiente = new Subject<Usuario[]>();
    const { fixture } = montar({ getAll: () => pendiente.asObservable() });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(fixture.componentInstance.loadingList).toBe(true);
    expect(texto).toContain('Cargando usuarios...');
  });

  it('muestra un error si falla la carga de usuarios', () => {
    const { fixture } = montar({ getAll: () => throwError(() => new Error('red')) });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(fixture.componentInstance.error).toBe('No se pudo cargar los usuarios.');
    expect(fixture.componentInstance.loadingList).toBe(false);
    expect(texto).toContain('No se pudo cargar los usuarios.');
  });

  it('valida el formulario y no envía datos incompletos', () => {
    const { fixture, facade } = montar();
    const componente = fixture.componentInstance;
    componente.form.patchValue({ keycloakId: '', nombre: '', email: 'correo-invalido' });

    componente.guardar();

    expect(facade.create).not.toHaveBeenCalled();
    expect(facade.updateProfile).not.toHaveBeenCalled();
    expect(componente.form.get('nombre')?.touched).toBe(true);
    expect(componente.form.get('email')?.touched).toBe(true);
  });

  it('crea un usuario con los datos del formulario y recarga la lista', () => {
    const { fixture, facade, message } = montar();
    const componente = fixture.componentInstance;
    componente.form.setValue({
      keycloakId: 'kc-nuevo',
      nombre: 'Nuevo',
      apellido: 'Usuario',
      email: 'nuevo@test.com',
      telefono: ''
    });

    componente.guardar();

    expect(facade.create).toHaveBeenCalledWith({
      keycloakId: 'kc-nuevo',
      nombre: 'Nuevo',
      apellido: 'Usuario',
      email: 'nuevo@test.com',
      telefono: null
    });
    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ severity: 'success', summary: 'Creado' }));
    expect(componente.form.get('nombre')?.value).toBe('');
    expect(componente.editId).toBeNull();
    expect(facade.getAll).toHaveBeenCalledTimes(2);
  });

  it('informa el error al crear un usuario', () => {
    const { fixture, facade } = montar();
    facade.create.mockReturnValue(throwError(() => new Error('409')));
    const componente = fixture.componentInstance;
    componente.form.setValue({
      keycloakId: 'kc-nuevo',
      nombre: 'Nuevo',
      apellido: 'Usuario',
      email: 'nuevo@test.com',
      telefono: '999'
    });

    componente.guardar();

    expect(componente.loading).toBe(false);
    expect(componente.error).toBe('No se pudo crear el usuario.');
  });

  it('edita un perfil deshabilitando el identificador de Keycloak', () => {
    const { fixture, facade, message } = montar();
    const componente = fixture.componentInstance;

    componente.editar(ana);

    expect(componente.editId).toBe(1);
    expect(componente.form.get('keycloakId')?.disabled).toBe(true);
    expect(componente.form.get('nombre')?.value).toBe('Ana');

    componente.form.patchValue({ nombre: 'Ana María', telefono: '' });
    componente.guardar();

    expect(facade.updateProfile).toHaveBeenCalledWith(1, {
      nombre: 'Ana María',
      apellido: 'Quispe',
      email: 'ana@test.com',
      telefono: null
    });
    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ summary: 'Actualizado' }));
    expect(facade.getAll).toHaveBeenCalledTimes(2);
  });

  it('informa el error al actualizar un perfil', () => {
    const { fixture, facade } = montar();
    facade.updateProfile.mockReturnValue(throwError(() => new Error('500')));
    const componente = fixture.componentInstance;
    componente.editar(ana);

    componente.guardar();

    expect(componente.loading).toBe(false);
    expect(componente.error).toBe('No se pudo actualizar el perfil.');
  });

  it('cambia el estado de un usuario activo a inactivo', () => {
    const { fixture, facade, message } = montar();
    const componente = fixture.componentInstance;

    componente.cambiarEstado(ana);

    expect(facade.updateEstado).toHaveBeenCalledWith(1, { estado: 'INACTIVO' });
    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ summary: 'Estado' }));
    expect(facade.getAll).toHaveBeenCalledTimes(2);
  });

  it('cambia el estado de un usuario inactivo a activo', () => {
    const { fixture, facade } = montar();
    const componente = fixture.componentInstance;

    componente.cambiarEstado(luis);

    expect(facade.updateEstado).toHaveBeenCalledWith(2, { estado: 'ACTIVO' });
  });

  it('informa el error al cambiar el estado', () => {
    const { fixture, facade, message } = montar();
    facade.updateEstado.mockReturnValue(throwError(() => new Error('500')));
    const componente = fixture.componentInstance;

    componente.cambiarEstado(ana);

    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ severity: 'error' }));
  });

  it('elimina un usuario después de confirmar', () => {
    const { fixture, facade, confirmation, message } = montar();
    const componente = fixture.componentInstance;

    componente.eliminar(ana);

    expect(confirmation.confirm).toHaveBeenCalledWith(expect.objectContaining({
      message: '¿Desea eliminar al usuario "Ana"?'
    }));
    const aceptar = confirmation.confirm.mock.calls[0][0].accept;
    aceptar();

    expect(facade.delete).toHaveBeenCalledWith(1);
    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ summary: 'Eliminado' }));
    expect(facade.getAll).toHaveBeenCalledTimes(2);
  });

  it('informa el error al eliminar un usuario', () => {
    const { fixture, facade, confirmation, message } = montar();
    facade.delete.mockReturnValue(throwError(() => new Error('500')));
    const componente = fixture.componentInstance;

    componente.eliminar(ana);
    confirmation.confirm.mock.calls[0][0].accept();

    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ severity: 'error' }));
  });

  it('limpia el formulario y vuelve a habilitar el identificador', () => {
    const { fixture } = montar();
    const componente = fixture.componentInstance;
    componente.editar(ana);

    componente.limpiar();

    expect(componente.editId).toBeNull();
    expect(componente.form.get('keycloakId')?.enabled).toBe(true);
    expect(componente.form.get('nombre')?.value).toBe('');
    expect(componente.form.get('telefono')?.value).toBe('');
  });
});
