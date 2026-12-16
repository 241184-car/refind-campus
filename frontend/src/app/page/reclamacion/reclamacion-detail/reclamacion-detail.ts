import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { ConfirmationService, MessageService } from 'primeng/api';

import { Reclamacion } from '../../../models/reclamacion.model';
import { ReclamacionFacade } from '../../../facade/reclamacion.facade';
import { KeycloakService } from '../../../services/keycloak.service';

@Component({
  selector: 'app-reclamacion-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <section class="mx-auto max-w-3xl space-y-6">
      @if (loading) {
        <div class="rf-card p-8 text-center text-slate-500">Cargando reclamación...</div>
      } @else if (error) {
        <div class="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{{ error }}</div>
      } @else if (reclamacion) {
        <div class="rf-card p-8">
          <div class="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
            <div>
              <h2 class="text-2xl font-bold text-[#102B50]">Reclamación #{{ reclamacion.id }}</h2>
              <p class="mt-1 text-slate-600">Solicitud de recuperación de objeto.</p>
            </div>
            <span class="rf-chip" [class]="reclamacion.estado === 'APROBADA' ? 'bg-emerald-100 text-emerald-700' : reclamacion.estado === 'RECHAZADA' ? 'bg-red-100 text-red-700' : 'bg-amber-100 text-amber-700'">
              {{ reclamacion.estado }}
            </span>
          </div>

          <dl class="mt-6 grid gap-4 sm:grid-cols-2">
            <div class="rounded-2xl bg-slate-50 p-4">
              <dt class="text-xs font-semibold uppercase tracking-wide text-slate-500">Objeto</dt>
              <dd class="mt-1 font-semibold text-[#102B50]">{{ reclamacion.objetoId }}</dd>
            </div>
            <div class="rounded-2xl bg-slate-50 p-4">
              <dt class="text-xs font-semibold uppercase tracking-wide text-slate-500">Usuario</dt>
              <dd class="mt-1 font-semibold text-[#102B50]">{{ reclamacion.usuarioId }}</dd>
            </div>
            <div class="rounded-2xl bg-slate-50 p-4">
              <dt class="text-xs font-semibold uppercase tracking-wide text-slate-500">Fecha</dt>
              <dd class="mt-1 font-semibold text-[#102B50]">{{ reclamacion.fechaReclamacion }}</dd>
            </div>
            <div class="rounded-2xl bg-slate-50 p-4">
              <dt class="text-xs font-semibold uppercase tracking-wide text-slate-500">Resolución</dt>
              <dd class="mt-1 font-semibold text-[#102B50]">{{ reclamacion.fechaResolucion || 'Pendiente' }}</dd>
            </div>
            <div class="rounded-2xl bg-slate-50 p-4 sm:col-span-2">
              <dt class="text-xs font-semibold uppercase tracking-wide text-slate-500">Mensaje</dt>
              <dd class="mt-1 text-slate-700">{{ reclamacion.mensaje }}</dd>
            </div>
            @if (reclamacion.observacionResolucion) {
              <div class="rounded-2xl bg-slate-50 p-4 sm:col-span-2">
                <dt class="text-xs font-semibold uppercase tracking-wide text-slate-500">Observación</dt>
                <dd class="mt-1 text-slate-700">{{ reclamacion.observacionResolucion }}</dd>
              </div>
            }
          </dl>

          <div class="mt-8 flex flex-wrap gap-3">
            @if (isAdmin) {
              <button (click)="resolver('APROBADA')" class="rounded-lg bg-emerald-600 px-4 py-2 font-semibold text-white transition hover:bg-emerald-700">Aprobar</button>
              <button (click)="resolver('RECHAZADA')" class="rounded-lg bg-amber-600 px-4 py-2 font-semibold text-white transition hover:bg-amber-700">Rechazar</button>
            }
            <a routerLink="/reclamaciones" class="rf-btn-secondary">Volver</a>
          </div>
        </div>
      }
    </section>
  `
})
export class ReclamacionDetail implements OnInit {
  reclamacion: Reclamacion | null = null;
  loading = false;
  error: string | null = null;
  isAdmin = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private reclamacionFacade: ReclamacionFacade,
    private keycloakService: KeycloakService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.isAdmin = this.keycloakService.hasRole('ADMIN');
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loading = true;
    this.reclamacionFacade.getById(id).subscribe({
      next: (data: Reclamacion) => {
        this.reclamacion = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'No se pudo cargar la reclamación.';
        this.loading = false;
      }
    });
  }

  resolver(estado: 'APROBADA' | 'RECHAZADA'): void {
    if (!this.reclamacion || !this.isAdmin) return;
    this.reclamacionFacade.resolver(this.reclamacion.id, { estado }).subscribe({
      next: (data: Reclamacion) => {
        this.reclamacion = data;
        this.messageService.add({ severity: 'success', summary: 'Resuelta', detail: 'Reclamación actualizada.' });
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo resolver.' })
    });
  }
}
