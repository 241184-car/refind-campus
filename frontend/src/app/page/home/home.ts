import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

import { Objeto, ObjetoFiltros } from '../../models/objeto.model';
import { Categoria } from '../../models/categoria.model';
import { ObjetoFacade } from '../../facade/objeto.facade';
import { CategoriaFacade } from '../../facade/categoria.facade';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <section class="space-y-8">
      <div class="overflow-hidden rounded-3xl bg-white shadow-sm">
        <div class="grid gap-8 px-6 py-10 lg:grid-cols-2 lg:px-10 lg:py-14">
          <div class="flex flex-col justify-center">
            <span class="mb-4 inline-flex w-fit rounded-full bg-[#EAF3FC] px-4 py-2 text-sm font-semibold text-[#1769AA]">
              Universidad Nacional Micaela Bastidas de Apurímac
            </span>
            <h1 class="text-4xl font-bold leading-tight text-[#102B50] sm:text-5xl">
              ¿Perdiste algo en la universidad?
            </h1>
            <p class="mt-4 text-xl font-semibold text-[#1769AA]">Te ayudamos a encontrarlo y recuperarlo.</p>
            <p class="mt-4 max-w-xl text-base leading-7 text-slate-600">
              ReFind Campus centraliza el registro de objetos perdidos y encontrados para que la comunidad universitaria
              pueda reportar, consultar, relacionar y recuperar pertenencias de forma ordenada.
            </p>
            <div class="mt-8 flex flex-wrap gap-3">
              <a routerLink="/objetos" class="rf-btn-primary">Explorar objetos</a>
              <a routerLink="/objetos/nuevo" class="rf-btn-secondary">Registrar objeto</a>
            </div>
          </div>
          <div class="flex items-center justify-center">
            <div class="relative w-full max-w-md rounded-3xl bg-[#EAF3FC] p-8">
              <div class="grid grid-cols-2 gap-4">
                <div class="rounded-2xl bg-white p-5 shadow-sm">
                  <i class="pi pi-search text-3xl text-[#1769AA]"></i>
                  <p class="mt-3 font-semibold text-[#102B50]">Busca</p>
                  <p class="text-sm text-slate-500">Consulta objetos publicados.</p>
                </div>
                <div class="rounded-2xl bg-white p-5 shadow-sm">
                  <i class="pi pi-plus-circle text-3xl text-[#1769AA]"></i>
                  <p class="mt-3 font-semibold text-[#102B50]">Registra</p>
                  <p class="text-sm text-slate-500">Reporta un hallazgo.</p>
                </div>
                <div class="rounded-2xl bg-white p-5 shadow-sm">
                  <i class="pi pi-link text-3xl text-[#1769AA]"></i>
                  <p class="mt-3 font-semibold text-[#102B50]">Relaciona</p>
                  <p class="text-sm text-slate-500">Identifica coincidencias.</p>
                </div>
                <div class="rounded-2xl bg-white p-5 shadow-sm">
                  <i class="pi pi-check-circle text-3xl text-[#1769AA]"></i>
                  <p class="mt-3 font-semibold text-[#102B50]">Recupera</p>
                  <p class="text-sm text-slate-500">Gestiona reclamaciones.</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="grid gap-4 md:grid-cols-3">
        <div class="rf-card p-6">
          <p class="text-sm font-semibold uppercase tracking-wide text-slate-500">Objetos perdidos</p>
          <p class="mt-2 text-3xl font-bold text-[#102B50]">{{ perdidos }}</p>
        </div>
        <div class="rf-card p-6">
          <p class="text-sm font-semibold uppercase tracking-wide text-slate-500">Objetos encontrados</p>
          <p class="mt-2 text-3xl font-bold text-[#102B50]">{{ encontrados }}</p>
        </div>
        <div class="rf-card p-6">
          <p class="text-sm font-semibold uppercase tracking-wide text-slate-500">Objetos devueltos</p>
          <p class="mt-2 text-3xl font-bold text-[#102B50]">{{ devueltos }}</p>
        </div>
      </div>

      <div class="rf-card p-6">
        <div class="flex items-center justify-between gap-4">
          <div>
            <h2 class="text-2xl font-bold text-[#102B50]">Objetos recientes</h2>
            <p class="text-slate-600">Últimos registros disponibles en el sistema.</p>
          </div>
          <a routerLink="/objetos" class="rf-btn-secondary">Ver todos</a>
        </div>

        @if (loading) {
          <p class="mt-6 text-slate-500">Cargando objetos...</p>
        } @else if (error) {
          <p class="mt-6 text-red-600">{{ error }}</p>
        } @else if (recientes.length === 0) {
          <div class="rf-empty mt-6 p-8 text-center text-slate-500">No hay objetos registrados todavía.</div>
        } @else {
          <div class="mt-6 grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            @for (objeto of recientes; track objeto.id) {
              <article class="rounded-2xl border border-slate-200 bg-white p-5 transition hover:shadow-md">
                <div class="flex items-start justify-between gap-3">
                  <h3 class="font-semibold text-[#102B50]">{{ objeto.titulo }}</h3>
                  <span class="rf-chip" [class]="objeto.tipo === 'PERDIDO' ? 'bg-amber-100 text-amber-700' : 'bg-emerald-100 text-emerald-700'">
                    {{ objeto.tipo }}
                  </span>
                </div>
                <p class="mt-2 text-sm text-slate-600">{{ objeto.descripcion }}</p>
                <div class="mt-4 space-y-1 text-xs text-slate-500">
                  <p><i class="pi pi-tag mr-1"></i>{{ categoriaNombre(objeto.categoriaId) }}</p>
                  <p><i class="pi pi-map-marker mr-1"></i>{{ objeto.lugar }}</p>
                  <p><i class="pi pi-calendar mr-1"></i>{{ objeto.fechaEvento }}</p>
                </div>
                <a [routerLink]="['/objetos', objeto.id]" class="mt-4 inline-block text-sm font-semibold text-[#1769AA] hover:text-[#102B50]">
                  Ver detalle
                </a>
              </article>
            }
          </div>
        }
      </div>

      <div class="rf-card p-6">
        <h2 class="text-2xl font-bold text-[#102B50]">¿Cómo funciona?</h2>
        <div class="mt-6 grid gap-4 md:grid-cols-4">
          <div class="rounded-2xl bg-[#EAF3FC] p-5">
            <span class="flex h-10 w-10 items-center justify-center rounded-full bg-[#1769AA] font-bold text-white">1</span>
            <h3 class="mt-4 font-semibold text-[#102B50]">Registra</h3>
            <p class="mt-2 text-sm text-slate-600">Publica un objeto perdido o encontrado.</p>
          </div>
          <div class="rounded-2xl bg-[#EAF3FC] p-5">
            <span class="flex h-10 w-10 items-center justify-center rounded-full bg-[#1769AA] font-bold text-white">2</span>
            <h3 class="mt-4 font-semibold text-[#102B50]">Consulta</h3>
            <p class="mt-2 text-sm text-slate-600">Revisa los objetos publicados.</p>
          </div>
          <div class="rounded-2xl bg-[#EAF3FC] p-5">
            <span class="flex h-10 w-10 items-center justify-center rounded-full bg-[#1769AA] font-bold text-white">3</span>
            <h3 class="mt-4 font-semibold text-[#102B50]">Identifica</h3>
            <p class="mt-2 text-sm text-slate-600">Relaciona posibles coincidencias.</p>
          </div>
          <div class="rounded-2xl bg-[#EAF3FC] p-5">
            <span class="flex h-10 w-10 items-center justify-center rounded-full bg-[#1769AA] font-bold text-white">4</span>
            <h3 class="mt-4 font-semibold text-[#102B50]">Recupera</h3>
            <p class="mt-2 text-sm text-slate-600">Realiza el proceso de reclamación.</p>
          </div>
        </div>
      </div>
    </section>
  `
})
export class Home implements OnInit {
  objetos: Objeto[] = [];
  categorias: Categoria[] = [];
  loading = false;
  error: string | null = null;

  constructor(
    private objetoFacade: ObjetoFacade,
    private categoriaFacade: CategoriaFacade
  ) {}

  ngOnInit(): void {
    this.loading = true;
    this.categoriaFacade.getAll().subscribe({
      next: (data: Categoria[]) => (this.categorias = data),
      error: () => (this.categorias = [])
    });
    this.objetoFacade.getAll().subscribe({
      next: (data: Objeto[]) => {
        this.objetos = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'No se pudo cargar la información del sistema.';
        this.loading = false;
      }
    });
  }

  get perdidos(): number {
    return this.objetos.filter((objeto) => objeto.tipo === 'PERDIDO').length;
  }

  get encontrados(): number {
    return this.objetos.filter((objeto) => objeto.tipo === 'ENCONTRADO').length;
  }

  get devueltos(): number {
    return this.objetos.filter((objeto) => objeto.estado === 'RECLAMADO' || objeto.estado === 'CERRADO').length;
  }

  get recientes(): Objeto[] {
    return [...this.objetos].slice(0, 6);
  }

  categoriaNombre(id: number): string {
    return this.categorias.find((categoria) => categoria.id === id)?.nombre ?? 'Sin categoría';
  }
}
