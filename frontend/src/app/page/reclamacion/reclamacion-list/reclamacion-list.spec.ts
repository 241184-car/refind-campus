import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';

import { ReclamacionList } from './reclamacion-list';
import { Reclamacion } from '../../../models/reclamacion.model';
import { ReclamacionFacade } from '../../../facade/reclamacion.facade';
import { ObjetoFacade } from '../../../facade/objeto.facade';
import { UsuarioFacade } from '../../../facade/usuario.facade';
import { KeycloakService } from '../../../services/keycloak.service';

const reclamacion: Reclamacion = {
  id: 1,
  objetoId: 1,
  usuarioId: 7,
  mensaje: 'Solicito la devolución del objeto.',
  estado: 'PENDIENTE'
};

function crearComponente(esAdmin: boolean) {
  const resolverSpy = vi.fn(() => of(reclamacion));

  TestBed.configureTestingModule({
    imports: [ReclamacionList],
    providers: [
      {
        provide: ReclamacionFacade,
        useValue: {
          getAll: () => of([]),
          getByUsuario: () => of([]),
          create: () => of(reclamacion),
          resolver: resolverSpy,
          delete: () => of(void 0)
        }
      },
      { provide: ObjetoFacade, useValue: { getAll: () => of([]) } },
      {
        provide: UsuarioFacade,
        useValue: {
          getMe: () => of({
            id: 7,
            keycloakId: 'kc-7',
            nombre: 'Ana',
            apellido: 'Quispe',
            email: 'ana@test.com',
            rol: 'ESTUDIANTE',
            estado: 'ACTIVO'
          })
        }
      },
      {
        provide: KeycloakService,
        useValue: {
          hasRole: vi.fn((rol: string) => esAdmin && rol === 'ADMIN'),
          getSubject: () => 'kc-7'
        }
      },
      MessageService,
      ConfirmationService
    ]
  });

  const fixture = TestBed.createComponent(ReclamacionList);
  fixture.componentInstance.isAdmin = esAdmin;
  return { fixture, resolverSpy };
}

describe('ReclamacionList', () => {
  it('no permite aprobar a un estudiante', () => {
    const { fixture, resolverSpy } = crearComponente(false);

    fixture.componentInstance.aprobar(reclamacion);

    expect(resolverSpy).not.toHaveBeenCalled();
  });

  it('no permite rechazar a un estudiante', () => {
    const { fixture, resolverSpy } = crearComponente(false);

    fixture.componentInstance.rechazar(reclamacion);

    expect(resolverSpy).not.toHaveBeenCalled();
  });

  it('mantiene la aprobacion para el administrador', () => {
    const { fixture, resolverSpy } = crearComponente(true);

    fixture.componentInstance.aprobar(reclamacion);

    expect(resolverSpy).toHaveBeenCalledWith(1, { estado: 'APROBADA' });
  });

  it('mantiene el rechazo para el administrador', () => {
    const { fixture, resolverSpy } = crearComponente(true);

    fixture.componentInstance.rechazar(reclamacion);

    expect(resolverSpy).toHaveBeenCalledWith(1, { estado: 'RECHAZADA' });
  });
});
