import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ActivatedRoute } from '@angular/router';
import { MessageService } from 'primeng/api';

import { UsuarioPerfil } from './usuario-perfil';
import { UsuarioFacade } from '../../../facade/usuario.facade';
import { KeycloakService } from '../../../security/keycloak.service';

describe('UsuarioPerfil', () => {
  it('should create', async () => {
    const perfil = { id: 1, keycloakId: 'kc-1', nombre: 'Ana', apellido: 'Quispe', email: 'a@test.com', rol: 'ESTUDIANTE', estado: 'ACTIVO' };
    await TestBed.configureTestingModule({
      imports: [UsuarioPerfil],
      providers: [
        {
          provide: UsuarioFacade,
          useValue: {
            getMe: () => of(perfil),
            getById: () => of(perfil),
            updateProfile: () => of({})
          }
        },
        { provide: KeycloakService, useValue: { hasRole: () => false } },
        { provide: ActivatedRoute, useValue: { snapshot: { paramMap: { get: () => '1' } } } },
        MessageService
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(UsuarioPerfil);
    expect(fixture.componentInstance).toBeTruthy();
  });
});
