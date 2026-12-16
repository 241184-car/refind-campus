import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';

import { ObjetoDetail } from './objeto-detail';
import { UsuarioFacade } from '../../../facade/usuario.facade';
import { Objeto } from '../../../models/objeto.model';
import { Usuario } from '../../../models/usuario.model';
import { KeycloakService } from '../../../services/keycloak.service';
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

async function renderizar(opciones: { autenticado: boolean; admin: boolean; idUsuarioActual: number }) {
  const deleteSpy = vi.fn(() => of(void 0));

  await TestBed.configureTestingModule({
    imports: [ObjetoDetail],
    providers: [
      {
        provide: ObjetoService,
        useValue: {
          getById: () => of(objeto),
          delete: deleteSpy
        }
      },
      {
        provide: KeycloakService,
        useValue: {
          isAuthenticated: vi.fn(() => opciones.autenticado),
          hasRole: vi.fn((rol: string) => opciones.admin && rol === 'ADMIN')
        }
      },
      {
        provide: UsuarioFacade,
        useValue: {
          getMe: vi.fn(() => of(usuario(opciones.idUsuarioActual)))
        }
      },
      {
        provide: ActivatedRoute,
        useValue: { snapshot: { paramMap: { get: () => '1' } } }
      },
      MessageService,
      ConfirmationService,
      provideRouter([])
    ]
  }).compileComponents();

  const fixture = TestBed.createComponent(ObjetoDetail);
  fixture.detectChanges();

  return { fixture, deleteSpy };
}

describe('ObjetoDetail', () => {
  it('muestra Editar y Eliminar al propietario del objeto', async () => {
    const { fixture } = await renderizar({ autenticado: true, admin: false, idUsuarioActual: 7 });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).toContain('Editar');
    expect(texto).toContain('Eliminar');
  });

  it('oculta Editar y Eliminar a otro estudiante autenticado', async () => {
    const { fixture } = await renderizar({ autenticado: true, admin: false, idUsuarioActual: 8 });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).not.toContain('Editar');
    expect(texto).not.toContain('Eliminar');
    expect(texto).toContain('Volver');
  });

  it('muestra Editar y Eliminar al administrador de cualquier objeto', async () => {
    const { fixture } = await renderizar({ autenticado: true, admin: true, idUsuarioActual: 99 });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).toContain('Editar');
    expect(texto).toContain('Eliminar');
  });

  it('oculta Editar y Eliminar a un visitante anonimo', async () => {
    const { fixture } = await renderizar({ autenticado: false, admin: false, idUsuarioActual: 0 });
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).not.toContain('Editar');
    expect(texto).not.toContain('Eliminar');
    expect(texto).toContain('Volver');
  });

  it('no permite eliminar cuando el usuario no puede gestionar el objeto', async () => {
    const { fixture, deleteSpy } = await renderizar({ autenticado: true, admin: false, idUsuarioActual: 8 });

    fixture.componentInstance.eliminar();

    expect(deleteSpy).not.toHaveBeenCalled();
  });
});
