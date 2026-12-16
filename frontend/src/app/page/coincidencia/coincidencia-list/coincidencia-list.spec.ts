import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';
import { vi } from 'vitest';

import { CoincidenciaList } from './coincidencia-list';
import { CoincidenciaFacade } from '../../../facade/coincidencia.facade';
import { ObjetoFacade } from '../../../facade/objeto.facade';
import { Coincidencia } from '../../../models/coincidencia.model';
import { KeycloakService } from '../../../services/keycloak.service';

describe('CoincidenciaList', () => {
  const coincidencia: Coincidencia = {
    id: 1, objetoPerdidoId: 2, objetoEncontradoId: 3, puntaje: 80, estado: 'SUGERIDA'
  };
  const updateEstado = vi.fn(() => of(coincidencia));
  const eliminar = vi.fn(() => of(void 0));

  async function preparar(admin: boolean, registro = coincidencia) {
    updateEstado.mockClear();
    eliminar.mockClear();
    await TestBed.configureTestingModule({
      imports: [CoincidenciaList],
      providers: [
        { provide: CoincidenciaFacade, useValue: { getAll: () => of([registro]), updateEstado, delete: eliminar } },
        { provide: ObjetoFacade, useValue: { getAll: () => of([]) } },
        { provide: KeycloakService, useValue: { isAuthenticated: () => true, hasRole: (rol: string) => admin && rol === 'ADMIN' } },
        MessageService,
        ConfirmationService
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(CoincidenciaList);
    fixture.detectChanges();
    return fixture;
  }

  it('permite al estudiante consultar sin mostrar ni ejecutar acciones administrativas', async () => {
    const fixture = await preparar(false);
    const confirmarEliminacion = vi.spyOn(TestBed.inject(ConfirmationService), 'confirm');
    const tabla = fixture.nativeElement.querySelector('table') as HTMLTableElement;

    expect(tabla.textContent).toContain('SUGERIDA');
    expect(tabla.textContent).not.toMatch(/Acciones|Confirmar|Rechazar|Eliminar/);
    fixture.componentInstance.confirmar(coincidencia);
    fixture.componentInstance.rechazar(coincidencia);
    fixture.componentInstance.eliminar(coincidencia);
    expect(updateEstado).not.toHaveBeenCalled();
    expect(confirmarEliminacion).not.toHaveBeenCalled();
    expect(eliminar).not.toHaveBeenCalled();
  });

  it('permite al administrador confirmar, rechazar y eliminar una sugerencia', async () => {
    const fixture = await preparar(true);
    const confirmarEliminacion = vi.spyOn(TestBed.inject(ConfirmationService), 'confirm');
    const tabla = fixture.nativeElement.querySelector('table') as HTMLTableElement;
    for (const texto of ['Confirmar', 'Rechazar', 'Eliminar']) {
      Array.from(tabla.querySelectorAll('button')).find(button => button.textContent.trim() === texto)?.click();
    }
    expect(updateEstado).toHaveBeenNthCalledWith(1, 1, { estado: 'CONFIRMADA' });
    expect(updateEstado).toHaveBeenNthCalledWith(2, 1, { estado: 'RECHAZADA' });
    expect(confirmarEliminacion).toHaveBeenCalledOnce();
    confirmarEliminacion.mock.calls[0][0].accept?.();
    expect(eliminar).toHaveBeenCalledWith(1);
  });

  it('oculta las decisiones que ya no aplican a una coincidencia resuelta', async () => {
    const fixture = await preparar(true, { ...coincidencia, estado: 'CONFIRMADA' });
    const tabla = fixture.nativeElement.querySelector('table') as HTMLTableElement;
    expect(tabla.textContent).not.toMatch(/Confirmar|Rechazar/);
    expect(tabla.textContent).toContain('Eliminar');
  });
});
