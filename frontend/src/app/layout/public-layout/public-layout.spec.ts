import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { PublicLayout } from './public-layout';

describe('PublicLayout', () => {
  it('should create', async () => {
    await TestBed.configureTestingModule({ imports: [PublicLayout], providers: [provideRouter([])] }).compileComponents();
    const fixture = TestBed.createComponent(PublicLayout);
    expect(fixture.componentInstance).toBeTruthy();
  });
});
