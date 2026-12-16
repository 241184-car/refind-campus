import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { ConfirmationService, MessageService } from 'primeng/api';

import { ObjetoService } from '../../../services/objeto.service';
import { ObjetoPermisosService } from '../../../services/objeto-permisos.service';
import { Objeto } from '../../../models/objeto.model';

@Component({
  selector: 'app-objeto-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <section class="mx-auto max-w-4xl space-y-6">
      @if (loading) {
        <div class="rf-card p-8 text-center text-slate-500">Cargando objeto...</div>
      } @else if (error) {
        <div class="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{{ error }}</div>
      } @else if (objeto) {
        <div class="rf-card overflow-hidden">
          <div class="grid gap-0 lg:grid-cols-[280px_1fr]">
            <div class="bg-gradient-to-br from-[#EAF3FC] to-[#DCEAF8] p-8">
              <div class="flex h-full flex-col items-center justify-center text-center">
                <i class="pi pi-box text-6xl text-[#1769AA]"></i>
                <span class="rf-chip mt-5" [class]="objeto.tipo === 'PERDIDO' ? 'bg-amber-100 text-amber-700' : 'bg-emerald-100 text-emerald-700'">
                  {{ objeto.tipo }}
                </span>
                <span class="mt-3 rounded-full bg-white px-3 py-1 text-xs font-semibold text-slate-600 shadow-sm">{{ objeto.estado }}</span>
              </div>
            </div>
            <div class="p-8">
              <h2 class="text-3xl font-bold text-[#102B50]">{{ objeto.titulo }}</h2>
              <p class="mt-3 text-slate-600">{{ objeto.descripcion }}</p>

              <dl class="mt-6 grid gap-4 sm:grid-cols-2">
                <div class="rounded-2xl bg-slate-50 p-4">
                  <dt class="text-xs font-semibold uppercase tracking-wide text-slate-500">Categoría</dt>
                  <dd class="mt-1 font-semibold text-[#102B50]">{{ objeto.categoriaId }}</dd>
                </div>
                <div class="rounded-2xl bg-slate-50 p-4">
                  <dt class="text-xs font-semibold uppercase tracking-wide text-slate-500">Usuario</dt>
                  <dd class="mt-1 font-semibold text-[#102B50]">{{ objeto.usuarioId }}</dd>
                </div>
                <div class="rounded-2xl bg-slate-50 p-4">
                  <dt class="text-xs font-semibold uppercase tracking-wide text-slate-500">Ubicación</dt>
                  <dd class="mt-1 font-semibold text-[#102B50]">{{ objeto.lugar }}</dd>
                </div>
                <div class="rounded-2xl bg-slate-50 p-4">
                  <dt class="text-xs font-semibold uppercase tracking-wide text-slate-500">Fecha del evento</dt>
                  <dd class="mt-1 font-semibold text-[#102B50]">{{ objeto.fechaEvento }}</dd>
                </div>
                <div class="rounded-2xl bg-slate-50 p-4 sm:col-span-2">
                  <dt class="text-xs font-semibold uppercase tracking-wide text-slate-500">Imagen</dt>
                  <dd class="mt-1 font-semibold text-[#102B50]">{{ objeto.imagenUrl || 'Sin imagen registrada' }}</dd>
                </div>
              </dl>

              <div class="mt-8 flex flex-wrap gap-3">
                @if (puedeGestionar) {
                  <a [routerLink]="['/objetos', objeto.id, 'editar']" class="rf-btn-primary">Editar</a>
                  <button (click)="eliminar()" class="rf-btn-secondary border-red-600 text-red-700 hover:bg-red-50">Eliminar</button>
                }
                <a routerLink="/objetos" class="rf-btn-secondary">Volver</a>
              </div>
            </div>
          </div>
        </div>
      }
    </section>
  `
})
export class ObjetoDetail implements OnInit {
  objeto: Objeto | null = null;
  loading = false;
  error: string | null = null;
  puedeGestionar = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private objetoService: ObjetoService,
    private objetoPermisosService: ObjetoPermisosService,
    private confirmationService: ConfirmationService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loading = true;
    this.objetoService.getById(id).subscribe({
      next: (data) => {
        this.objeto = data;
        this.loading = false;
        this.resolverPermisos(data);
      },
      error: () => {
        this.objeto = null;
        this.puedeGestionar = false;
        this.error = 'No se pudo cargar el objeto.';
        this.loading = false;
      }
    });
  }

  private resolverPermisos(objeto: Objeto): void {
    this.objetoPermisosService.puedeGestionar(objeto.usuarioId).subscribe({
      next: (permitido) => (this.puedeGestionar = permitido),
      error: () => (this.puedeGestionar = false)
    });
  }

  eliminar(): void {
    if (!this.objeto || !this.puedeGestionar) return;
    this.confirmationService.confirm({
      message: '¿Desea eliminar este objeto?',
      header: 'Confirmación',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.objetoService.delete(this.objeto!.id).subscribe({
          next: () => {
            this.messageService.add({ severity: 'success', summary: 'Eliminado', detail: 'Objeto eliminado correctamente.' });
            this.router.navigate(['/objetos']).catch(() => {
              this.messageService.add({
                severity: 'warn',
                summary: 'Navegación',
                detail: 'El objeto se eliminó, pero no se pudo volver al listado.'
              });
            });
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo eliminar el objeto.' })
        });
      }
    });
  }

  tipoClass(tipo: string): string {
    return tipo === 'PERDIDO' ? 'bg-amber-100 text-amber-700' : 'bg-emerald-100 text-emerald-700';
  }
}
