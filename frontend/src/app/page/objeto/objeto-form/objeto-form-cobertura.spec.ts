import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router, provideRouter } from '@angular/router';
import { MessageService } from 'primeng/api';
import { of, throwError } from 'rxjs';

import { Categoria } from '../../../models/categoria.model';
import { Objeto } from '../../../models/objeto.model';
import { CategoriaService } from '../../../services/categoria.service';
import { KeycloakService } from '../../../security/keycloak.service';
import { ObjetoService } from '../../../services/objeto.service';

import { ObjetoForm } from './objeto-form';

const categorias: Categoria[] = [
  { id: 1, nombre: 'Electrónica', activo: true },
  { id: 2, nombre: 'Útiles', activo: true }
];

const objeto: Objeto = {
  id: 3,
  titulo: 'Mochila azul',
  descripcion: 'Con cuadernos',
  tipo: 'PERDIDO',
  categoriaId: 1,
  usuarioId: 7,
  fechaEvento: '2026-01-01T10:30:00',
  lugar: 'Aula 101',
  estado: 'REGISTRADO',
  imagenUrl: 'https://img.test/mochila.png'
};

function montar(opciones: { id?: string | null; admin?: boolean; getById?: any; categorias?: any } = {}) {
  const objetoService = {
    getAll: vi.fn(() => of([])),
    getById: opciones.getById ?? vi.fn(() => of(objeto)),
    create: vi.fn(() => of({ ...objeto, id: 10 })),
    update: vi.fn(() => of(objeto)),
    patch: vi.fn(() => of(objeto)),
    delete: vi.fn(() => of(void 0))
  };
  const categoriaService = { getAll: opciones.categorias ?? vi.fn(() => of(categorias)) };
  const keycloak = { hasRole: vi.fn((rol: string) => !!opciones.admin && rol === 'ADMIN') };
  const router = { navigate: vi.fn(() => Promise.resolve(true)) };
  const message = { add: vi.fn() };
  const id = opciones.id === undefined ? null : opciones.id;

  TestBed.configureTestingModule({
    imports: [ObjetoForm],
    providers: [
      provideRouter([]),
      { provide: ObjetoService, useValue: objetoService },
      { provide: CategoriaService, useValue: categoriaService },
      { provide: KeycloakService, useValue: keycloak },
      { provide: ActivatedRoute, useValue: { snapshot: { paramMap: { get: () => id } } } },
      { provide: Router, useValue: router },
      { provide: MessageService, useValue: message }
    ]
  });

  const fixture = TestBed.createComponent(ObjetoForm);
  fixture.detectChanges();
  return { fixture, objetoService, categoriaService, keycloak, router, message };
}

function llenarFormulario(componente: ObjetoForm) {
  componente.form.setValue({
    titulo: 'Mochila',
    descripcion: 'Azul con cuadernos',
    tipo: 'PERDIDO',
    estado: 'REGISTRADO',
    categoriaId: 1,
    fechaEvento: '2026-01-01T10:00',
    lugar: 'Aula 101',
    imagenUrl: ''
  });
}

describe('ObjetoForm (cobertura)', () => {
  it('en modo registro carga las categorías y muestra el título correcto', () => {
    const { fixture, categoriaService } = montar();
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(categoriaService.getAll).toHaveBeenCalledTimes(1);
    expect(fixture.componentInstance.categorias).toEqual(categorias);
    expect(fixture.componentInstance.editMode).toBe(false);
    expect(texto).toContain('Registrar objeto');
  });

  it('usa una lista vacía de categorías si falla la consulta', () => {
    const { fixture } = montar({ categorias: () => throwError(() => new Error('500')) });

    expect(fixture.componentInstance.categorias).toEqual([]);
  });

  it('no registra si el formulario es inválido y marca los campos', () => {
    const { fixture, objetoService } = montar();
    const componente = fixture.componentInstance;

    componente.guardar();

    expect(objetoService.create).not.toHaveBeenCalled();
    expect(componente.form.get('titulo')?.touched).toBe(true);
    expect(componente.invalid('titulo')).toBe(true);
  });

  it('registra un objeto convirtiendo la fecha y limpiando la imagen vacía', () => {
    const { fixture, objetoService, router, message } = montar();
    const componente = fixture.componentInstance;
    llenarFormulario(componente);

    componente.guardar();

    expect(objetoService.create).toHaveBeenCalledWith({
      titulo: 'Mochila',
      descripcion: 'Azul con cuadernos',
      tipo: 'PERDIDO',
      categoriaId: 1,
      fechaEvento: '2026-01-01T10:00:00',
      lugar: 'Aula 101',
      imagenUrl: null
    });
    expect(message.add).toHaveBeenCalledWith(expect.objectContaining({ summary: 'Registrado' }));
    expect(router.navigate).toHaveBeenCalledWith(['/objetos', 10]);
  });

  it('informa el error al registrar un objeto', () => {
    const { fixture, objetoService } = montar();
    objetoService.create.mockReturnValue(throwError(() => new Error('500')));
    const componente = fixture.componentInstance;
    llenarFormulario(componente);

    componente.guardar();

    expect(componente.loading).toBe(false);
    expect(componente.error).toBe('No se pudo registrar el objeto.');
  });

  it('en modo edición carga el objeto y normaliza la fecha para el input', () => {
    const { fixture, objetoService } = montar({ id: '3' });
    const componente = fixture.componentInstance;
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(objetoService.getById).toHaveBeenCalledWith(3);
    expect(componente.editMode).toBe(true);
    expect(componente.objectId).toBe(3);
    expect(componente.estadoOriginal).toBe('REGISTRADO');
    expect(componente.form.get('fechaEvento')?.value).toBe('2026-01-01T10:30');
    expect(componente.form.get('imagenUrl')?.value).toBe('https://img.test/mochila.png');
    expect(texto).toContain('Editar objeto');
  });

  it('informa el error si no puede cargar el objeto a editar', () => {
    const { fixture } = montar({ id: '3', getById: () => throwError(() => new Error('404')) });

    expect(fixture.componentInstance.error).toBe('No se pudo cargar el objeto.');
  });

  it('un administrador puede cambiar el estado del objeto', () => {
    const { fixture, objetoService, router } = montar({ id: '3', admin: true });
    const componente = fixture.componentInstance;
    componente.form.patchValue({ estado: 'CERRADO' });

    componente.guardar();

    expect(objetoService.update).toHaveBeenCalledWith(3, expect.objectContaining({
      estado: 'CERRADO',
      fechaEvento: '2026-01-01T10:30:00',
      imagenUrl: 'https://img.test/mochila.png'
    }));
    expect(router.navigate).toHaveBeenCalledWith(['/objetos', 3]);
  });

  it('un administrador no envía el estado si no cambió', () => {
    const { fixture, objetoService } = montar({ id: '3', admin: true });

    fixture.componentInstance.guardar();

    expect(objetoService.update).toHaveBeenCalledWith(3, expect.objectContaining({ estado: undefined }));
  });

  it('un estudiante no puede cambiar el estado del objeto', () => {
    const { fixture, objetoService } = montar({ id: '3', admin: false });
    const componente = fixture.componentInstance;
    componente.form.patchValue({ estado: 'CERRADO' });

    componente.guardar();

    expect(objetoService.update).toHaveBeenCalledWith(3, expect.objectContaining({ estado: undefined }));
  });

  it('informa el error al actualizar un objeto', () => {
    const { fixture, objetoService } = montar({ id: '3', admin: true });
    objetoService.update.mockReturnValue(throwError(() => new Error('500')));

    fixture.componentInstance.guardar();

    expect(fixture.componentInstance.error).toBe('No se pudo actualizar el objeto.');
    expect(fixture.componentInstance.loading).toBe(false);
  });

  it('invalid devuelve falso mientras el campo no fue tocado', () => {
    const { fixture } = montar();

    expect(fixture.componentInstance.invalid('titulo')).toBe(false);
    expect(fixture.componentInstance.invalid('no-existe')).toBe(false);
  });
});
