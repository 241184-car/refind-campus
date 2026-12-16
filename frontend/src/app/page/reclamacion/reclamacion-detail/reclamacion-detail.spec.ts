import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ActivatedRoute } from '@angular/router';
import { of } from 'rxjs';
import { MessageService } from 'primeng/api';

import { ReclamacionDetail } from './reclamacion-detail';
import { Reclamacion } from '../../../models/reclamacion.model';
import { ReclamacionFacade } from '../../../facade/reclamacion.facade';
import { KeycloakService } from '../../../services/keycloak.service';

const reclamacion: Reclamacion = {
  id: 1,
  objetoId: 1,
  usuarioId: 7,
  mensaje: 'Solicito la devolución del objeto.',
  estado: 'PENDIENTE',
  fechaReclamacion: '2026-01-01T10:00:00'
};

async function renderizar(esAdmin: boolean) {
  const resolverSpy = vi.fn(() => of({ ...reclamacion, estado: 'APROBADA' as const }));

  await TestBed.configureTestingModule({
    imports: [ReclamacionDetail],
    providers: [
      {
        provide: ReclamacionFacade,
        useValue: {
          getById: () => of(reclamacion),
          resolver: resolverSpy
        }
      },
      {
        provide: KeycloakService,
        useValue: {
          hasRole: vi.fn((rol: string) => esAdmin && rol === 'ADMIN')
        }
      },
      {
        provide: ActivatedRoute,
        useValue: { snapshot: { paramMap: { get: () => '1' } } }
      },
      MessageService,
      provideRouter([])
    ]
  }).compileComponents();

  const fixture = TestBed.createComponent(ReclamacionDetail);
  fixture.detectChanges();

  return { fixture, resolverSpy };
}

describe('ReclamacionDetail', () => {
  it('muestra Aprobar y Rechazar al administrador', async () => {
    const { fixture } = await renderizar(true);
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).toContain('Aprobar');
    expect(texto).toContain('Rechazar');
    expect(texto).toContain('Volver');
  });

  it('oculta Aprobar y Rechazar al estudiante', async () => {
    const { fixture } = await renderizar(false);
    const texto = (fixture.nativeElement as HTMLElement).textContent ?? '';

    expect(texto).not.toContain('Aprobar');
    expect(texto).not.toContain('Rechazar');
    expect(texto).toContain('Volver');
    expect(texto).toContain('PENDIENTE');
  });

  it('no ejecuta la resolucion cuando el usuario no es administrador', async () => {
    const { fixture, resolverSpy } = await renderizar(false);

    fixture.componentInstance.resolver('APROBADA');

    expect(resolverSpy).not.toHaveBeenCalled();
  });

  it('mantiene la resolucion para el administrador', async () => {
    const { fixture, resolverSpy } = await renderizar(true);

    fixture.componentInstance.resolver('RECHAZADA');

    expect(resolverSpy).toHaveBeenCalledWith(1, { estado: 'RECHAZADA' });
  });
});
