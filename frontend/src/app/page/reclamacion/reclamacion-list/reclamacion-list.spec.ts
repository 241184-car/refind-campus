import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';

import { ReclamacionList } from './reclamacion-list';
import { ReclamacionFacade } from '../../../facade/reclamacion.facade';
import { ObjetoFacade } from '../../../facade/objeto.facade';
import { UsuarioFacade } from '../../../facade/usuario.facade';
import { KeycloakService } from '../../../services/keycloak.service';

describe('ReclamacionList', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [ReclamacionList],
      providers: [
        { provide: ReclamacionFacade, useValue: { getAll: () => of([]), getByUsuario: () => of([]), create: () => of({}), resolver: () => of({}), delete: () => of(void 0) } },
        { provide: ObjetoFacade, useValue: { getAll: () => of([]) } },
        { provide: UsuarioFacade, useValue: { getMe: () => of({ id: 1, keycloakId: 'kc-1', nombre: 'Ana', apellido: 'Quispe', email: 'a@test.com', rol: 'ESTUDIANTE', estado: 'ACTIVO' }) } },
        { provide: KeycloakService, useValue: { hasRole: () => false, getSubject: () => 'kc-1' } },
        MessageService,
        ConfirmationService
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(ReclamacionList);
    expect(fixture.componentInstance).toBeTruthy();
  });
});
