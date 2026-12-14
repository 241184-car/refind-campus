import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';
import { of, Subject, throwError } from 'rxjs';

import { Objeto } from '../../../models/objeto.model';
import { Reclamacion } from '../../../models/reclamacion.model';
import { Usuario } from '../../../models/usuario.model';
import { ReclamacionFacade } from '../../../facade/reclamacion.facade';
import { ObjetoFacade } from '../../../facade/objeto.facade';
import { UsuarioFacade } from '../../../facade/usuario.facade';
import { KeycloakService } from '../../../services/keycloak.service';

import { ReclamacionList } from './reclamacion-list';

const reclamaciones: Reclamacion[] = [
  { id: 1, objetoId: 1, usuarioId: 7, mensaje: 'Es mío', estado: 'PENDIENTE' },
  { id: 2, objetoId: 4, usuarioId: 7, mensaje: 'También', estado: 'APROBADA' }
];

const objetos: Objeto[] = [
  { id: 1, titulo: 'Mochila', descripcion: 'Azul', tipo: 'PERDIDO', categoriaId: 1, usuarioId: 7, fechaEvento: '2026-01-01T10:00:00', lugar: 'Aula 1', estado: 'REGISTRADO' },
  { id: 2, titulo: 'Celular', descripcion: 'Negro', tipo: 'PERDIDO', categoriaId: 1, usuarioId: 8, fechaEvento: '2026-01-01T10:00:00', lugar: 'Aula 2', estado: 'RECLAMADO' },
  { id: 3, titulo: 'Cuaderno', descripcion: 'Rojo', tipo: 'ENCONTRADO', categoriaId: 1, usuarioId: 8, fechaEvento: '2026-01-01T10:00:00', lugar: 'Aula 3', estado: 'CERRADO' },
  { id: 4, titulo: 'Llaves', descripcion: 'Plateadas', tipo: 'ENCONTRADO', categoriaId: 1, usuarioId: 8, fechaEvento: '2026-01-01T10:00:00', lugar: 'Aula 4', estado: 'EN_REVISION' }
];

const estudiante: Usuario = {
  id: 7,
  keycloakId: 'kc-7',
  nombre: 'Ana',
  apellido: 'Quispe',
  email: 'ana@test.com',
  rol: 'ESTUDIANTE',
  estado: 'ACTIVO'
};

function montar(esAdmin: boolean, opciones: { getMe?: any; getAll?: any; getByUsuario?: any; objetos?: any } = {}) {
  const facade = {
    getAll: vi.fn(opciones.getAll ?? (() => of(reclamaciones))),
    getByUsuario: vi.fn(opciones.getByUsuario ?? (() => of(reclamaciones))),
    create: vi.fn(() => of(reclamaciones[0])),
    resolver: vi.fn(() => of(reclamaciones[0])),
    delete: vi.fn(() => of(void 0))
  };
  const objetoFacade = { getAll: vi.fn(opciones.objetos ?? (() => of(objetos))) };
  const usuarioFacade = { getMe: vi.fn(opciones.getMe ?? (() => of(estudiante))) };
  const keycloak = {
    hasRole: vi.fn((rol: string) => esAdmin && rol === 'ADMIN')
  };
  const confirmation = { confirm: vi.fn() };
  const message = { add: vi.fn() };

  TestBed.configureTestingModule({
    imports: [ReclamacionList],
    providers: [
      provideRouter([]),
      { provide: ReclamacionFacade, useValue: facade },
      { provide: ObjetoFacade, useValue: objetoFacade },
      { provide: UsuarioFacade, useValue: usuarioFacade },
      { provide: KeycloakService, useValue: keycloak },
      { provide: ConfirmationService, useValue: confirmation },
      { provide: MessageService, useValue: message }
    ]
  });

  const fixture = TestBed.createComponent(ReclamacionList);
  fixture.detectChanges();
  return { fixture, facade, objetoFacade, usuarioFacade, keycloak, confirmation, message };
}

describe('ReclamacionList (cobertura)', () => {
  it('como administrador carga todas las reclamaciones y los objetos', () => {
    const { fixture, facade, objetoFacade } = montar(true);
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(fixture.componentInstance.isAdmin).toBe(true);
    expect(facade.getAll).toHaveBeenCalledTimes(1);
    expect(facade.getByUsuario).not.toHaveBeenCalled();
    expect(objetoFacade.getAll).toHaveBeenCalledTimes(1);
    expect(texto).toContain('Gestión de reclamaciones');
    expect(texto).toContain('Usuario');
    expect(texto).toContain('Aprobar');
    expect(texto).toContain('Rechazar');
    expect(texto).toContain('Eliminar');
    expect(texto).not.toContain('Nueva reclamación');
  });

  it('muestra el estado de carga de la lista', () => {
    const pendiente = new Subject<Reclamacion[]>();
    const { fixture } = montar(true, { getAll: () => pendiente.asObservable() });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(fixture.componentInstance.loadingList).toBe(true);
    expect(texto).toContain('Cargando reclamaciones...');
  });

  it('muestra el mensaje vacío cuando no hay reclamaciones', () => {
    const { fixture } = montar(true, { getAll: () => of([]) });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).toContain('No hay reclamaciones registradas.');
  });

  it('informa el error al cargar reclamaciones', () => {
    const { fixture } = montar(true, { getAll: () => throwError(() => new Error('500')) });

    expect(fixture.componentInstance.error).toBe('No se pudo cargar las reclamaciones.');
    expect(fixture.componentInstance.loadingList).toBe(false);
  });

  it('aprueba una reclamación y recarga la lista', () => {
    const { fixture, facade, message } = montar(true);

    fixture.componentInstance.aprobar(reclamaciones[0]);

    expect(facade.resolver).toHaveBeenCalledWith(1, { estado: 'APROBADA' });
    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ summary: 'Aprobada' }));
    expect(facade.getAll).toHaveBeenCalledTimes(2);
  });

  it('informa el error al aprobar', () => {
    const { fixture, facade, message } = montar(true);
    facade.resolver.mockReturnValue(throwError(() => new Error('500')));

    fixture.componentInstance.aprobar(reclamaciones[0]);

    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ severity: 'error' }));
  });

  it('rechaza una reclamación y recarga la lista', () => {
    const { fixture, facade, message } = montar(true);

    fixture.componentInstance.rechazar(reclamaciones[0]);

    expect(facade.resolver).toHaveBeenCalledWith(1, { estado: 'RECHAZADA' });
    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ summary: 'Rechazada' }));
    expect(facade.getAll).toHaveBeenCalledTimes(2);
  });

  it('informa el error al rechazar', () => {
    const { fixture, facade, message } = montar(true);
    facade.resolver.mockReturnValue(throwError(() => new Error('500')));

    fixture.componentInstance.rechazar(reclamaciones[0]);

    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ severity: 'error' }));
  });

  it('elimina una reclamación después de confirmar', () => {
    const { fixture, facade, confirmation, message } = montar(true);

    fixture.componentInstance.eliminar(reclamaciones[0]);
    expect(confirmation.confirm).toHaveBeenCalled();
    confirmation.confirm.mock.calls[0][0].accept();

    expect(facade.delete).toHaveBeenCalledWith(1);
    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ summary: 'Eliminada' }));
    expect(facade.getAll).toHaveBeenCalledTimes(2);
  });

  it('informa el error al eliminar', () => {
    const { fixture, facade, confirmation, message } = montar(true);
    facade.delete.mockReturnValue(throwError(() => new Error('500')));

    fixture.componentInstance.eliminar(reclamaciones[0]);
    confirmation.confirm.mock.calls[0][0].accept();

    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ severity: 'error' }));
  });

  it('como estudiante carga su perfil y solo sus reclamaciones', () => {
    const { fixture, facade, usuarioFacade, objetoFacade } = montar(false);
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(usuarioFacade.getMe).toHaveBeenCalledTimes(1);
    expect(facade.getByUsuario).toHaveBeenCalledWith(7);
    expect(facade.getAll).not.toHaveBeenCalled();
    expect(objetoFacade.getAll).toHaveBeenCalledTimes(1);
    expect(texto).toContain('Mis reclamaciones');
    expect(texto).toContain('Nueva reclamación');
    expect(texto).not.toContain('Aprobar');
  });

  it('filtra los objetos ya reclamados o cerrados', () => {
    const { fixture } = montar(false);

    expect(fixture.componentInstance.objetosDisponibles.map((objeto) => objeto.id)).toEqual([1, 4]);
  });

  it('muestra un error si no puede cargar el perfil del estudiante', () => {
    const { fixture, facade, usuarioFacade } = montar(false, {
      getMe: () => throwError(() => new Error('401'))
    });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(facade.getByUsuario).not.toHaveBeenCalled();
    expect(usuarioFacade.getMe).toHaveBeenCalled();
    expect(fixture.componentInstance.error).toBe('No se pudo cargar el perfil del usuario.');
    expect(texto).toContain('No se pudo cargar el perfil del usuario.');
  });

  it('no crea una reclamación si el formulario es inválido', () => {
    const { fixture, facade } = montar(false);
    const componente = fixture.componentInstance;
    componente.form.patchValue({ objetoId: null, mensaje: '' });

    componente.guardar();

    expect(facade.create).not.toHaveBeenCalled();
    expect(componente.form.get('objetoId')?.touched).toBe(true);
  });

  it('crea una reclamación con el usuario autenticado y recarga', () => {
    const { fixture, facade, message } = montar(false);
    const componente = fixture.componentInstance;
    componente.form.setValue({ objetoId: 1, mensaje: 'Es mi mochila' });

    componente.guardar();

    expect(facade.create).toHaveBeenCalledWith({ objetoId: 1, usuarioId: 7, mensaje: 'Es mi mochila' });
    expect(componente.loading).toBe(false);
    expect(componente.form.get('mensaje')?.value).toBe('');
    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ summary: 'Creada' }));
    expect(facade.getByUsuario).toHaveBeenCalledTimes(2);
  });

  it('informa el error al crear una reclamación', () => {
    const { fixture, facade } = montar(false);
    facade.create.mockReturnValue(throwError(() => new Error('409')));
    const componente = fixture.componentInstance;
    componente.form.setValue({ objetoId: 1, mensaje: 'Es mi mochila' });

    componente.guardar();

    expect(componente.loading).toBe(false);
    expect(componente.error).toBe('No se pudo crear la reclamación.');
  });

  it('no permite aprobar ni rechazar a un estudiante', () => {
    const { fixture, facade } = montar(false);

    fixture.componentInstance.aprobar(reclamaciones[0]);
    fixture.componentInstance.rechazar(reclamaciones[0]);

    expect(facade.resolver).not.toHaveBeenCalled();
  });

  it('carga una lista vacía de objetos si falla la consulta', () => {
    const { fixture } = montar(true, { objetos: () => throwError(() => new Error('500')) });

    expect(fixture.componentInstance.objetos).toEqual([]);
  });
});
