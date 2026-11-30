import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';

import { ObjetoFacade } from '../../facade/objeto.facade';
import { CategoriaFacade } from '../../facade/categoria.facade';

import { Home } from './home';

describe('Home', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({
      imports: [Home],
      providers: [
        provideRouter([]),
        { provide: ObjetoFacade, useValue: { getAll: () => of([]) } },
        { provide: CategoriaFacade, useValue: { getAll: () => of([]) } }
      ]
    }).compileComponents();
    const fixture = TestBed.createComponent(Home);
    expect(fixture.componentInstance).toBeTruthy();
  });
});
