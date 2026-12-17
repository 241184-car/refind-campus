import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';
import { vi } from 'vitest';

import { CategoriaList } from './categoria-list';
import { CategoriaService } from '../../../services/categoria.service';
import { KeycloakService } from '../../../security/keycloak.service';

describe('CategoriaList', () => {
  const categoria = { id: 1, nombre: 'Electrónica', descripcion: 'Dispositivos', activo: true };
  const crear = vi.fn(() => of(categoria));
  const actualizar = vi.fn(() => of(categoria));
  const eliminar = vi.fn(() => of(void 0));

  async function preparar(rol: 'ADMIN' | 'ESTUDIANTE') {
    vi.clearAllMocks();
    await TestBed.configureTestingModule({
      imports: [CategoriaList],
      providers: [
        { provide: CategoriaService, useValue: { getAll: () => of([categoria]), create: crear, update: actualizar, delete: eliminar } },
        { provide: KeycloakService, useValue: { isAuthenticated: () => true, hasRole: (valor: string) => valor === rol } },
        MessageService,
        ConfirmationService
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(CategoriaList);
    fixture.detectChanges();
    return fixture;
  }

  it('permite al estudiante consultar sin mostrar ni ejecutar acciones administrativas', async () => {
    const fixture = await preparar('ESTUDIANTE');
    const vista = fixture.nativeElement as HTMLElement;
    const componente = fixture.componentInstance;
    const confirmacion = vi.spyOn(TestBed.inject(ConfirmationService), 'confirm');
    expect(vista.querySelector('article')?.textContent).toContain('Electrónica');
    expect(vista.querySelector('form')).toBeNull();
    expect(vista.querySelector('article button')).toBeNull();

    componente.form.patchValue({ nombre: 'Sin permiso' });
    componente.editar(categoria);
    componente.guardar();
    componente.eliminar(categoria);
    expect(componente.editId).toBeNull();
    expect(crear).not.toHaveBeenCalled();
    expect(actualizar).not.toHaveBeenCalled();
    expect(confirmacion).not.toHaveBeenCalled();
    expect(eliminar).not.toHaveBeenCalled();
  });

  it('permite al administrador crear, editar, cambiar el estado y eliminar', async () => {
    const fixture = await preparar('ADMIN');
    const vista = fixture.nativeElement as HTMLElement;
    const componente = fixture.componentInstance;
    const confirmacion = vi.spyOn(TestBed.inject(ConfirmationService), 'confirm');
    expect(vista.querySelector('form')).not.toBeNull();
    expect(vista.querySelector('input[type="checkbox"]')).not.toBeNull();
    expect(vista.querySelector('article')?.textContent).toMatch(/Editar.*Eliminar/s);

    componente.form.patchValue({ nombre: 'Nueva' });
    componente.guardar();
    expect(crear).toHaveBeenCalledWith({ nombre: 'Nueva', descripcion: null, activo: true });

    for (const activo of [false, true]) {
      componente.editar(categoria);
      componente.form.patchValue({ nombre: 'Editada', activo });
      componente.guardar();
      expect(actualizar).toHaveBeenLastCalledWith(1, { nombre: 'Editada', descripcion: 'Dispositivos', activo });
    }

    componente.eliminar(categoria);
    confirmacion.mock.calls[0][0].accept?.();
    expect(eliminar).toHaveBeenCalledWith(1);
  });
});
