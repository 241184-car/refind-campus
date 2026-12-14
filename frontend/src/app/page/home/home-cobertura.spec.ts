import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, Subject, throwError } from 'rxjs';

import { Categoria } from '../../models/categoria.model';
import { Objeto } from '../../models/objeto.model';
import { ObjetoFacade } from '../../facade/objeto.facade';
import { CategoriaFacade } from '../../facade/categoria.facade';

import { Home } from './home';

const categorias: Categoria[] = [
  { id: 1, nombre: 'Electrónica', activo: true },
  { id: 2, nombre: 'Útiles', activo: true }
];

const objetos: Objeto[] = [
  { id: 1, titulo: 'Mochila', descripcion: 'Azul', tipo: 'PERDIDO', categoriaId: 1, usuarioId: 1, fechaEvento: '2026-01-01T10:00:00', lugar: 'Aula 1', estado: 'REGISTRADO' },
  { id: 2, titulo: 'Celular', descripcion: 'Negro', tipo: 'ENCONTRADO', categoriaId: 2, usuarioId: 2, fechaEvento: '2026-01-02T10:00:00', lugar: 'Aula 2', estado: 'RECLAMADO' },
  { id: 3, titulo: 'Cuaderno', descripcion: 'Rojo', tipo: 'PERDIDO', categoriaId: 1, usuarioId: 3, fechaEvento: '2026-01-03T10:00:00', lugar: 'Aula 3', estado: 'CERRADO' },
  { id: 4, titulo: 'Llaves', descripcion: 'Plateadas', tipo: 'ENCONTRADO', categoriaId: 2, usuarioId: 4, fechaEvento: '2026-01-04T10:00:00', lugar: 'Aula 4', estado: 'REGISTRADO' },
  { id: 5, titulo: 'Gorra', descripcion: 'Negra', tipo: 'PERDIDO', categoriaId: 9, usuarioId: 5, fechaEvento: '2026-01-05T10:00:00', lugar: 'Aula 5', estado: 'REGISTRADO' },
  { id: 6, titulo: 'Libro', descripcion: 'Blanco', tipo: 'ENCONTRADO', categoriaId: 1, usuarioId: 6, fechaEvento: '2026-01-06T10:00:00', lugar: 'Aula 6', estado: 'REGISTRADO' },
  { id: 7, titulo: 'Audífonos', descripcion: 'Grises', tipo: 'PERDIDO', categoriaId: 2, usuarioId: 7, fechaEvento: '2026-01-07T10:00:00', lugar: 'Aula 7', estado: 'REGISTRADO' }
];

function montar(opciones: { objetos?: any; categorias?: any } = {}) {
  const objetoFacade = { getAll: opciones.objetos ?? vi.fn(() => of(objetos)) };
  const categoriaFacade = { getAll: opciones.categorias ?? vi.fn(() => of(categorias)) };

  TestBed.configureTestingModule({
    imports: [Home],
    providers: [
      provideRouter([]),
      { provide: ObjetoFacade, useValue: objetoFacade },
      { provide: CategoriaFacade, useValue: categoriaFacade }
    ]
  });

  const fixture = TestBed.createComponent(Home);
  fixture.detectChanges();
  return { fixture, objetoFacade, categoriaFacade };
}

describe('Home (cobertura)', () => {
  it('calcula los indicadores y muestra solo los seis objetos más recientes', () => {
    const { fixture } = montar();
    const componente = fixture.componentInstance;
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(componente.perdidos).toBe(4);
    expect(componente.encontrados).toBe(3);
    expect(componente.devueltos).toBe(2);
    expect(componente.recientes).toHaveLength(6);
    expect(componente.recientes.map((objeto) => objeto.id)).toEqual([1, 2, 3, 4, 5, 6]);
    expect(texto).toContain('Mochila');
    expect(texto).toContain('Objetos perdidos');
    expect(texto).toContain('Objetos encontrados');
    expect(texto).toContain('Objetos devueltos');
  });

  it('resuelve el nombre de la categoría y usa un texto por defecto', () => {
    const { fixture } = montar();
    const componente = fixture.componentInstance;

    expect(componente.categoriaNombre(1)).toBe('Electrónica');
    expect(componente.categoriaNombre(2)).toBe('Útiles');
    expect(componente.categoriaNombre(99)).toBe('Sin categoría');
  });

  it('muestra el estado de carga mientras responde la consulta', () => {
    const pendiente = new Subject<Objeto[]>();
    const { fixture } = montar({ objetos: () => pendiente.asObservable() });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(fixture.componentInstance.loading).toBe(true);
    expect(texto).toContain('Cargando objetos...');
  });

  it('muestra un error si falla la consulta de objetos', () => {
    const { fixture } = montar({ objetos: () => throwError(() => new Error('500')) });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(fixture.componentInstance.loading).toBe(false);
    expect(fixture.componentInstance.error).toBe('No se pudo cargar la información del sistema.');
    expect(texto).toContain('No se pudo cargar la información del sistema.');
  });

  it('muestra el estado vacío cuando no hay objetos', () => {
    const { fixture } = montar({ objetos: () => of([]) });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).toContain('No hay objetos registrados todavía.');
    expect(fixture.componentInstance.recientes).toEqual([]);
  });

  it('usa una lista vacía de categorías si falla la consulta', () => {
    const { fixture } = montar({ categorias: () => throwError(() => new Error('500')) });

    expect(fixture.componentInstance.categorias).toEqual([]);
    expect(fixture.componentInstance.categoriaNombre(1)).toBe('Sin categoría');
  });
});
