import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';

import { UsuarioList } from './usuario-list';
import { UsuarioFacade } from '../../../facade/usuario.facade';

describe('UsuarioList', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [UsuarioList],
      providers: [
        { provide: UsuarioFacade, useValue: { getAll: () => of([]), create: () => of({}), updateProfile: () => of({}), updateEstado: () => of({}), delete: () => of(void 0) } },
        MessageService,
        ConfirmationService
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(UsuarioList);
    expect(fixture.componentInstance).toBeTruthy();
  });
});
