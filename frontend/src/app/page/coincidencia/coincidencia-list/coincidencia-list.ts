import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ConfirmationService, MessageService } from 'primeng/api';

import { Coincidencia, CoincidenciaCreateRequest, CoincidenciaEstadoPatchRequest } from '../../../models/coincidencia.model';
import { Objeto } from '../../../models/objeto.model';
import { CoincidenciaFacade } from '../../../facade/coincidencia.facade';
import { ObjetoFacade } from '../../../facade/objeto.facade';
import { KeycloakService } from '../../../services/keycloak.service';

@Component({
  selector: 'app-coincidencia-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="space-y-6">
      <div class="rounded-3xl bg-white p-6 shadow-sm">
        <h2 class="text-2xl font-bold text-[#102B50]">Gestión de coincidencias</h2>
        <p class="text-slate-600">Relaciona objetos perdidos con objetos encontrados.</p>
      </div>

      <div class="rf-card p-6">
        <h3 class="text-lg font-semibold text-[#102B50]">Nueva coincidencia</h3>
        <form [formGroup]="form" (ngSubmit)="guardar()" class="mt-4 grid gap-4 md:grid-cols-3">
          <select formControlName="objetoPerdidoId" class="rounded-xl border border-slate-300 px-4 py-2.5">
            <option [ngValue]="null">Objeto perdido</option>
            <option *ngFor="let o of perdidos" [ngValue]="o.id">{{ o.titulo }}</option>
          </select>
          <select formControlName="objetoEncontradoId" class="rounded-xl border border-slate-300 px-4 py-2.5">
            <option [ngValue]="null">Objeto encontrado</option>
            <option *ngFor="let o of encontrados" [ngValue]="o.id">{{ o.titulo }}</option>
          </select>
          <input type="number" formControlName="puntaje" placeholder="Puntaje" class="rounded-xl border border-slate-300 px-4 py-2.5" />
          <div class="md:col-span-3">
            <button type="submit" [disabled]="form.invalid || loading" class="rf-btn-primary disabled:opacity-50">
              {{ loading ? 'Guardando...' : 'Crear coincidencia' }}
            </button>
          </div>
          @if (error) {
            <div class="md:col-span-3 rounded-2xl border border-red-200 bg-red-50 p-3 text-red-700">{{ error }}</div>
          }
        </form>
      </div>

      @if (loadingList) {
        <div class="rf-card p-6 text-slate-500">Cargando coincidencias...</div>
      } @else {
        <div class="overflow-hidden rounded-3xl bg-white shadow-sm">
          <table class="min-w-full text-sm">
            <thead class="bg-slate-100 text-left text-slate-700">
              <tr>
                <th class="px-4 py-3">Perdido</th>
                <th class="px-4 py-3">Encontrado</th>
                <th class="px-4 py-3">Puntaje</th>
                <th class="px-4 py-3">Estado</th>
                @if (esAdministrador) {
                  <th class="px-4 py-3">Acciones</th>
                }
              </tr>
            </thead>
            <tbody>
              @for (c of coincidencias; track c.id) {
                <tr class="border-t border-slate-200 transition hover:bg-slate-50">
                  <td class="px-4 py-3 font-semibold text-[#102B50]">{{ c.objetoPerdidoId }}</td>
                  <td class="px-4 py-3 font-semibold text-[#102B50]">{{ c.objetoEncontradoId }}</td>
                  <td class="px-4 py-3 text-slate-600">{{ c.puntaje }}</td>
                  <td class="px-4 py-3">
                    <span class="rf-chip" [class]="c.estado === 'CONFIRMADA' ? 'bg-emerald-100 text-emerald-700' : c.estado === 'RECHAZADA' ? 'bg-red-100 text-red-700' : 'bg-amber-100 text-amber-700'">
                      {{ c.estado }}
                    </span>
                  </td>
                  @if (esAdministrador) {
                  <td class="px-4 py-3">
                    <div class="flex flex-wrap gap-2">
                      @if (c.estado === 'SUGERIDA') {
                        <button type="button" (click)="confirmar(c)" class="rounded-lg bg-emerald-600 px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-emerald-700">Confirmar</button>
                        <button type="button" (click)="rechazar(c)" class="rounded-lg bg-amber-600 px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-amber-700">Rechazar</button>
                      }
                      <button type="button" (click)="eliminar(c)" class="rounded-lg border border-red-600 px-3 py-1.5 text-xs font-semibold text-red-700 transition hover:bg-red-50">Eliminar</button>
                    </div>
                  </td>
                  }
                </tr>
              } @empty {
                <tr>
                  <td [attr.colspan]="esAdministrador ? 5 : 4" class="px-4 py-10 text-center text-slate-500">No hay coincidencias registradas.</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </section>
  `
})
export class CoincidenciaList implements OnInit {
  coincidencias: Coincidencia[] = [];
  perdidos: Objeto[] = [];
  encontrados: Objeto[] = [];
  loading = false;
  loadingList = false;
  error: string | null = null;

  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private coincidenciaFacade: CoincidenciaFacade,
    private objetoFacade: ObjetoFacade,
    private confirmationService: ConfirmationService,
    private messageService: MessageService,
    private keycloakService: KeycloakService
  ) {
    this.form = this.fb.group({
      objetoPerdidoId: [null as number | null, Validators.required],
      objetoEncontradoId: [null as number | null, Validators.required],
      puntaje: [0]
    });
  }

  get esAdministrador(): boolean {
    return this.keycloakService.isAuthenticated() && this.keycloakService.hasRole('ADMIN');
  }

  ngOnInit(): void {
    this.objetoFacade.getAll().subscribe({
      next: (data: Objeto[]) => {
        this.perdidos = data.filter((o) => o.tipo === 'PERDIDO');
        this.encontrados = data.filter((o) => o.tipo === 'ENCONTRADO');
      }
    });
    this.cargar();
  }

  cargar(): void {
    this.loadingList = true;
    this.error = null;
    this.coincidenciaFacade.getAll().subscribe({
      next: (data: Coincidencia[]) => {
        this.coincidencias = data;
        this.loadingList = false;
      },
      error: () => {
        this.error = 'No se pudo cargar las coincidencias.';
        this.loadingList = false;
      }
    });
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading = true;
    const value = this.form.getRawValue();
    const request: CoincidenciaCreateRequest = {
      objetoPerdidoId: Number(value.objetoPerdidoId),
      objetoEncontradoId: Number(value.objetoEncontradoId),
      puntaje: value.puntaje
    };
    this.coincidenciaFacade.create(request).subscribe({
      next: () => {
        this.loading = false;
        this.messageService.add({ severity: 'success', summary: 'Creada', detail: 'Coincidencia creada.' });
        this.form.reset({ objetoPerdidoId: null, objetoEncontradoId: null, puntaje: 0 });
        this.cargar();
      },
      error: () => {
        this.loading = false;
        this.error = 'No se pudo crear la coincidencia.';
      }
    });
  }

  confirmar(coincidencia: Coincidencia): void {
    if (!this.esAdministrador || coincidencia.estado !== 'SUGERIDA') return;
    const request: CoincidenciaEstadoPatchRequest = { estado: 'CONFIRMADA' };
    this.coincidenciaFacade.updateEstado(coincidencia.id, request).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Confirmada', detail: 'Coincidencia confirmada.' });
        this.cargar();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo confirmar.' })
    });
  }

  rechazar(coincidencia: Coincidencia): void {
    if (!this.esAdministrador || coincidencia.estado !== 'SUGERIDA') return;
    const request: CoincidenciaEstadoPatchRequest = { estado: 'RECHAZADA' };
    this.coincidenciaFacade.updateEstado(coincidencia.id, request).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Rechazada', detail: 'Coincidencia rechazada.' });
        this.cargar();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo rechazar.' })
    });
  }

  eliminar(coincidencia: Coincidencia): void {
    if (!this.esAdministrador) return;
    this.confirmationService.confirm({
      message: '¿Desea eliminar esta coincidencia?',
      header: 'Confirmación',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        if (!this.esAdministrador) return;
        this.coincidenciaFacade.delete(coincidencia.id).subscribe({
          next: () => {
            this.messageService.add({ severity: 'success', summary: 'Eliminada', detail: 'Coincidencia eliminada.' });
            this.cargar();
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo eliminar.' })
        });
      }
    });
  }
}
