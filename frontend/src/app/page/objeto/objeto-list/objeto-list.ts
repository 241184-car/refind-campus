import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { of, Subscription, switchMap, timer } from 'rxjs';

import { CategoriaService } from '../../../services/categoria.service';
import { ObjetoService } from '../../../services/objeto.service';
import { ObjetoPermisosService } from '../../../services/objeto-permisos.service';
import { Categoria } from '../../../models/categoria.model';
import { Objeto, ObjetoFiltros, TipoObjeto, EstadoObjeto } from '../../../models/objeto.model';
import { Usuario } from '../../../models/usuario.model';

@Component({
  selector: 'app-objeto-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  template: `
    <section class="space-y-6">
      <div class="flex flex-col gap-4 rounded-3xl bg-white p-6 shadow-sm lg:flex-row lg:items-end lg:justify-between">
        <div>
          <h2 class="text-2xl font-bold text-[#102B50]">Objetos perdidos y encontrados</h2>
          <p class="mt-1 text-slate-600">Consulta, filtra y administra los objetos registrados.</p>
        </div>
        <a routerLink="/objetos/nuevo" class="rf-btn-primary">Registrar objeto</a>
      </div>

      <div class="rounded-3xl bg-white p-6 shadow-sm">
        <div class="grid gap-3 md:grid-cols-4">
          <input [ngModel]="busqueda" (ngModelChange)="buscar($event)" placeholder="Buscar por título o descripción" class="rounded-xl border border-slate-300 px-4 py-2.5" />
          <select class="rounded-xl border border-slate-300 px-4 py-2.5" [(ngModel)]="filtros.categoriaId" (ngModelChange)="cargar()">
            <option [ngValue]="null">Todas las categorías</option>
            <option *ngFor="let c of categorias" [ngValue]="c.id">{{ c.nombre }}</option>
          </select>
          <select class="rounded-xl border border-slate-300 px-4 py-2.5" [(ngModel)]="filtros.tipo" (ngModelChange)="cargar()">
            <option [ngValue]="null">Todos los tipos</option>
            <option value="PERDIDO">Perdido</option>
            <option value="ENCONTRADO">Encontrado</option>
          </select>
          <select class="rounded-xl border border-slate-300 px-4 py-2.5" [(ngModel)]="filtros.estado" (ngModelChange)="cargar()">
            <option [ngValue]="null">Todos los estados</option>
            <option value="REGISTRADO">Registrado</option>
            <option value="EN_REVISION">En revisión</option>
            <option value="COINCIDENCIA">Coincidencia</option>
            <option value="RECLAMADO">Reclamado</option>
            <option value="CERRADO">Cerrado</option>
          </select>
        </div>
      </div>

      @if (loading) {
        <div class="rf-card p-8 text-center text-slate-500">Cargando objetos...</div>
      } @else if (error) {
        <div class="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{{ error }}</div>
      } @else if (objetos.length === 0) {
        <div class="rf-empty p-10 text-center text-slate-500">No se encontraron objetos con los filtros seleccionados.</div>
      } @else {
        <div class="grid gap-5 md:grid-cols-2 xl:grid-cols-3">
          @for (objeto of objetos; track objeto.id) {
            <article class="rf-card overflow-hidden transition hover:-translate-y-1 hover:shadow-md">
              <div class="h-36 bg-gradient-to-br from-[#EAF3FC] to-[#DCEAF8] p-5">
                <div class="flex h-full items-end justify-between">
                  <span class="rf-chip" [class]="objeto.tipo === 'PERDIDO' ? 'bg-amber-100 text-amber-700' : 'bg-emerald-100 text-emerald-700'">
                    {{ objeto.tipo }}
                  </span>
                  <i class="pi pi-box text-4xl text-[#1769AA]/70"></i>
                </div>
              </div>
              <div class="p-5">
                <h3 class="text-lg font-bold text-[#102B50]">{{ objeto.titulo }}</h3>
                <p class="mt-2 line-clamp-2 text-sm text-slate-600">{{ objeto.descripcion }}</p>
                <div class="mt-4 space-y-2 text-xs text-slate-500">
                  <p class="flex items-center gap-2"><i class="pi pi-tag"></i>{{ categoriaNombre(objeto.categoriaId) }}</p>
                  <p class="flex items-center gap-2"><i class="pi pi-map-marker"></i>{{ objeto.lugar }}</p>
                  <p class="flex items-center gap-2"><i class="pi pi-calendar"></i>{{ objeto.fechaEvento }}</p>
                </div>
                <div class="mt-5 flex gap-2">
                  <a [routerLink]="['/objetos', objeto.id]" class="rf-btn-primary px-3 py-2 text-xs">Ver detalle</a>
                  @if (puedeGestionar(objeto)) {
                    <a [routerLink]="['/objetos', objeto.id, 'editar']" class="rf-btn-secondary px-3 py-2 text-xs">Editar</a>
                  }
                </div>
              </div>
            </article>
          }
        </div>
      }
    </section>
  `
})
export class ObjetoList implements OnInit, OnDestroy {
  objetos: Objeto[] = [];
  categorias: Categoria[] = [];
  loading = false;
  error: string | null = null;
  busqueda = '';
  filtros: ObjetoFiltros = {};
  usuarioActual: Usuario | null = null;
  private carga?: Subscription;

  constructor(
    private objetoService: ObjetoService,
    private categoriaService: CategoriaService,
    private objetoPermisosService: ObjetoPermisosService
  ) {}

  ngOnInit(): void {
    this.categoriaService.getAll().subscribe({
      next: (data) => (this.categorias = data),
      error: () => (this.categorias = [])
    });
    this.objetoPermisosService.getUsuarioActual().subscribe({
      next: (usuario) => (this.usuarioActual = usuario),
      error: () => (this.usuarioActual = null)
    });
    this.cargar();
  }

  buscar(texto: string): void {
    this.busqueda = texto;
    this.cargar(250);
  }

  ngOnDestroy(): void {
    this.carga?.unsubscribe();
  }

  cargar(espera = 0): void {
    this.carga?.unsubscribe();
    this.loading = true;
    this.error = null;
    const filtros = { ...this.filtros, q: this.busqueda };
    this.carga = (espera ? timer(espera) : of(0)).pipe(
      switchMap(() => this.objetoService.getAll(filtros))
    ).subscribe({
      next: (data) => {
        this.objetos = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'No se pudo conectar con el backend. Verifique que el servicio esté disponible.';
        this.loading = false;
      }
    });
  }

  tipoClass(tipo: TipoObjeto): string {
    return tipo === 'PERDIDO' ? 'bg-amber-100 text-amber-700' : 'bg-emerald-100 text-emerald-700';
  }

  categoriaNombre(id: number): string {
    return this.categorias.find((categoria) => categoria.id === id)?.nombre ?? 'Sin categoría';
  }

  puedeGestionar(objeto: Objeto): boolean {
    return this.objetoPermisosService.puedeGestionarCon(objeto.usuarioId, this.usuarioActual);
  }
}
