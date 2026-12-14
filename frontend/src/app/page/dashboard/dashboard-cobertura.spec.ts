import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, Subject, throwError } from 'rxjs';

import { ObjetoFacade } from '../../facade/objeto.facade';
import { CategoriaFacade } from '../../facade/categoria.facade';
import { CoincidenciaFacade } from '../../facade/coincidencia.facade';
import { ReclamacionFacade } from '../../facade/reclamacion.facade';

import { Dashboard } from './dashboard';

const objetos = [
  { id: 1, titulo: 'Mochila', descripcion: 'Azul', tipo: 'PERDIDO', categoriaId: 1, usuarioId: 1, fechaEvento: '2026-01-01T10:00:00', lugar: 'Aula 1', estado: 'REGISTRADO' },
  { id: 2, titulo: 'Celular', descripcion: 'Negro', tipo: 'PERDIDO', categoriaId: 2, usuarioId: 2, fechaEvento: '2026-01-02T10:00:00', lugar: 'Aula 2', estado: 'RECLAMADO' },
  { id: 3, titulo: 'Cuaderno', descripcion: 'Rojo', tipo: 'ENCONTRADO', categoriaId: 3, usuarioId: 3, fechaEvento: '2026-01-03T10:00:00', lugar: 'Aula 3', estado: 'CERRADO' },
  { id: 4, titulo: 'Llaves', descripcion: 'Plateadas', tipo: 'ENCONTRADO', categoriaId: 1, usuarioId: 4, fechaEvento: '2026-01-04T10:00:00', lugar: 'Aula 4', estado: 'REGISTRADO' }
];

async function renderizar(proveedores: {
  objetos?: () => any;
  categorias?: () => any;
  coincidencias?: () => any;
  reclamaciones?: () => any;
} = {}) {
  await TestBed.configureTestingModule({
    imports: [Dashboard],
    providers: [
      provideRouter([]),
      { provide: ObjetoFacade, useValue: { getAll: proveedores.objetos ?? (() => of(objetos)) } },
      { provide: CategoriaFacade, useValue: { getAll: proveedores.categorias ?? (() => of([{}, {}, {}])) } },
      { provide: CoincidenciaFacade, useValue: { getAll: proveedores.coincidencias ?? (() => of([{}, {}])) } },
      { provide: ReclamacionFacade, useValue: { getAll: proveedores.reclamaciones ?? (() => of([{}])) } }
    ]
  }).compileComponents();

  const fixture = TestBed.createComponent(Dashboard);
  fixture.detectChanges();
  return fixture;
}

describe('Dashboard (cobertura)', () => {
  it('calcula y muestra los indicadores a partir de los objetos recibidos', async () => {
    const fixture = await renderizar();
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(fixture.componentInstance.totalObjetos).toBe(4);
    expect(fixture.componentInstance.objetosPerdidos).toBe(2);
    expect(fixture.componentInstance.objetosEncontrados).toBe(2);
    expect(fixture.componentInstance.objetosDevueltos).toBe(2);
    expect(fixture.componentInstance.totalCategorias).toBe(3);
    expect(fixture.componentInstance.totalCoincidencias).toBe(2);
    expect(fixture.componentInstance.reclamacionesPendientes).toBe(1);
    expect(fixture.componentInstance.loading).toBe(false);
    expect(texto).toContain('Dashboard administrativo');
    expect(texto).toContain('Objetos registrados');
    expect(texto).toContain('Reclamaciones pendientes');
    expect(texto).toContain('4');
  });

  it('muestra el estado de carga mientras la consulta de objetos no responde', async () => {
    const pendiente = new Subject<any[]>();
    const fixture = await renderizar({ objetos: () => pendiente.asObservable() });
    const elemento = fixture.nativeElement as HTMLElement;

    expect(fixture.componentInstance.loading).toBe(true);
    expect(elemento.textContent).toContain('Cargando indicadores...');
  });

  it('finaliza la carga y conserva los indicadores en cero si falla la consulta de objetos', async () => {
    const fixture = await renderizar({
      objetos: () => throwError(() => new Error('fallo de red'))
    });
    const elemento = fixture.nativeElement as HTMLElement;

    expect(fixture.componentInstance.loading).toBe(false);
    expect(fixture.componentInstance.totalObjetos).toBe(0);
    expect(elemento.textContent).not.toContain('Cargando indicadores...');
  });

  it('expone los accesos rápidos a usuarios, categorías, coincidencias y reclamaciones', async () => {
    const fixture = await renderizar();
    const enlaces = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('a'))
      .map((enlace) => enlace.textContent?.trim());

    expect(enlaces).toEqual(expect.arrayContaining(['Usuarios', 'Categorías', 'Coincidencias', 'Reclamaciones']));
  });

  it('consulta las reclamaciones con estado PENDIENTE', async () => {
    const getAll = vi.fn(() => of([{}, {}]));
    await renderizar({ reclamaciones: getAll });

    expect(getAll).toHaveBeenCalledWith('PENDIENTE');
  });
});
