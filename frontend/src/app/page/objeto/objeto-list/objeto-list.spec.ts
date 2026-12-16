import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';

import { ObjetoList } from './objeto-list';
import { Objeto } from '../../../models/objeto.model';
import { Usuario } from '../../../models/usuario.model';
import { CategoriaService } from '../../../services/categoria.service';
import { ObjetoPermisosService } from '../../../services/objeto-permisos.service';
import { ObjetoService } from '../../../services/objeto.service';

const objeto: Objeto = {
  id: 1,
  titulo: 'Mochila azul',
  descripcion: 'Mochila con cuadernos',
  tipo: 'PERDIDO',
  categoriaId: 1,
  usuarioId: 7,
  fechaEvento: '2026-01-01T10:00:00',
  lugar: 'Aula 101',
  estado: 'REGISTRADO'
};

const usuario = (id: number): Usuario => ({
  id,
  keycloakId: `keycloak-${id}`,
  nombre: 'Nombre',
  apellido: 'Apellido',
  email: `usuario${id}@refindcampus.com`,
  rol: 'ESTUDIANTE',
  estado: 'ACTIVO'
});

async function renderizar(usuarioActual: Usuario | null) {
  await TestBed.configureTestingModule({
    imports: [ObjetoList],
    providers: [
      { provide: ObjetoService, useValue: { getAll: () => of([objeto]) } },
      { provide: CategoriaService, useValue: { getAll: () => of([]) } },
      {
        provide: ObjetoPermisosService,
        useValue: {
          getUsuarioActual: () => of(usuarioActual),
          puedeGestionarCon: (usuarioIdPropietario: number, usuarioLogueado: Usuario | null) =>
            usuarioLogueado?.id === usuarioIdPropietario
        }
      },
      MessageService,
      ConfirmationService,
      provideRouter([])
    ]
  }).compileComponents();

  const fixture = TestBed.createComponent(ObjetoList);
  fixture.detectChanges();

  return fixture;
}

describe('ObjetoList', () => {
  it('muestra Editar al propietario del objeto', async () => {
    const fixture = await renderizar(usuario(7));
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).toContain('Editar');
  });

  it('oculta Editar a otro estudiante autenticado', async () => {
    const fixture = await renderizar(usuario(8));
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).not.toContain('Editar');
  });

  it('oculta Editar a un visitante anonimo', async () => {
    const fixture = await renderizar(null);
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).not.toContain('Editar');
  });
});
