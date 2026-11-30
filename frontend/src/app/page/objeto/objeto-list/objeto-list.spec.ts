import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';

import { ObjetoList } from './objeto-list';
import { ObjetoFacade } from '../../../facade/objeto.facade';
import { CategoriaFacade } from '../../../facade/categoria.facade';

describe('ObjetoList', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [ObjetoList],
      providers: [
        { provide: ObjetoFacade, useValue: { getAll: () => of([]) } },
        { provide: CategoriaFacade, useValue: { getAll: () => of([]) } },
        MessageService,
        ConfirmationService,
        provideRouter([])
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(ObjetoList);
    expect(fixture.componentInstance).toBeTruthy();
  });
});
