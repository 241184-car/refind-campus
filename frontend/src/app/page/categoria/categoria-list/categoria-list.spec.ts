import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ConfirmationService, MessageService } from 'primeng/api';

import { CategoriaList } from './categoria-list';
import { CategoriaFacade } from '../../../facade/categoria.facade';

describe('CategoriaList', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [CategoriaList],
      providers: [
        { provide: CategoriaFacade, useValue: { getAll: () => of([]), create: () => of({}), update: () => of({}), delete: () => of(void 0) } },
        MessageService,
        ConfirmationService
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(CategoriaList);
    expect(fixture.componentInstance).toBeTruthy();
  });
});
