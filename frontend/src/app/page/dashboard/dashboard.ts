import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

import { ObjetoFacade } from '../../facade/objeto.facade';
import { CategoriaFacade } from '../../facade/categoria.facade';
import { CoincidenciaFacade } from '../../facade/coincidencia.facade';
import { ReclamacionFacade } from '../../facade/reclamacion.facade';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <section class="space-y-6">
      <div class="rounded-3xl bg-white p-8 shadow-sm">
        <h1 class="text-3xl font-bold text-[#102B50]">Dashboard administrativo</h1>
        <p class="mt-2 text-slate-600">Indicadores generales de ReFind Campus.</p>
      </div>

      @if (loading) {
        <div class="rf-card p-8 text-center text-slate-500">Cargando indicadores...</div>
      } @else {
        <div class="grid gap-4 md:grid-cols-2 xl:grid-cols-4">
          <div class="rf-card p-6">
            <p class="text-sm font-semibold uppercase tracking-wide text-slate-500">Objetos registrados</p>
            <p class="mt-2 text-3xl font-bold text-[#102B50]">{{ totalObjetos }}</p>
          </div>
          <div class="rf-card p-6">
            <p class="text-sm font-semibold uppercase tracking-wide text-slate-500">Objetos perdidos</p>
            <p class="mt-2 text-3xl font-bold text-amber-600">{{ objetosPerdidos }}</p>
          </div>
          <div class="rf-card p-6">
            <p class="text-sm font-semibold uppercase tracking-wide text-slate-500">Objetos encontrados</p>
            <p class="mt-2 text-3xl font-bold text-emerald-600">{{ objetosEncontrados }}</p>
          </div>
          <div class="rf-card p-6">
            <p class="text-sm font-semibold uppercase tracking-wide text-slate-500">Objetos devueltos</p>
            <p class="mt-2 text-3xl font-bold text-[#1769AA]">{{ objetosDevueltos }}</p>
          </div>
        </div>

        <div class="grid gap-4 md:grid-cols-3">
          <div class="rf-card p-6">
            <p class="text-sm font-semibold uppercase tracking-wide text-slate-500">Categorías</p>
            <p class="mt-2 text-3xl font-bold text-[#102B50]">{{ totalCategorias }}</p>
          </div>
          <div class="rf-card p-6">
            <p class="text-sm font-semibold uppercase tracking-wide text-slate-500">Coincidencias</p>
            <p class="mt-2 text-3xl font-bold text-[#102B50]">{{ totalCoincidencias }}</p>
          </div>
          <div class="rf-card p-6">
            <p class="text-sm font-semibold uppercase tracking-wide text-slate-500">Reclamaciones pendientes</p>
            <p class="mt-2 text-3xl font-bold text-[#102B50]">{{ reclamacionesPendientes }}</p>
          </div>
        </div>

        <div class="rf-card p-6">
          <h2 class="text-xl font-bold text-[#102B50]">Accesos rápidos</h2>
          <div class="mt-4 flex flex-wrap gap-3">
            <a routerLink="/usuarios" class="rf-btn-primary">Usuarios</a>
            <a routerLink="/categorias" class="rf-btn-secondary">Categorías</a>
            <a routerLink="/coincidencias" class="rf-btn-secondary">Coincidencias</a>
            <a routerLink="/reclamaciones" class="rf-btn-secondary">Reclamaciones</a>
          </div>
        </div>
      }
    </section>
  `
})
export class Dashboard implements OnInit {
  loading = false;
  totalObjetos = 0;
  objetosPerdidos = 0;
  objetosEncontrados = 0;
  objetosDevueltos = 0;
  totalCategorias = 0;
  totalCoincidencias = 0;
  reclamacionesPendientes = 0;

  constructor(
    private objetoFacade: ObjetoFacade,
    private categoriaFacade: CategoriaFacade,
    private coincidenciaFacade: CoincidenciaFacade,
    private reclamacionFacade: ReclamacionFacade
  ) {}

  ngOnInit(): void {
    this.loading = true;
    this.objetoFacade.getAll().subscribe({
      next: (data: any[]) => {
        this.totalObjetos = data.length;
        this.objetosPerdidos = data.filter((o) => o.tipo === 'PERDIDO').length;
        this.objetosEncontrados = data.filter((o) => o.tipo === 'ENCONTRADO').length;
        this.objetosDevueltos = data.filter((o) => o.estado === 'RECLAMADO' || o.estado === 'CERRADO').length;
        this.loading = false;
      },
      error: () => (this.loading = false)
    });
    this.categoriaFacade.getAll().subscribe({ next: (data: any[]) => (this.totalCategorias = data.length) });
    this.coincidenciaFacade.getAll().subscribe({ next: (data: any[]) => (this.totalCoincidencias = data.length) });
    this.reclamacionFacade.getAll('PENDIENTE').subscribe({ next: (data: any[]) => (this.reclamacionesPendientes = data.length) });
  }
}
