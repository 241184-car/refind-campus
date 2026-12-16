import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';

import { Reclamacion, ReclamacionCreateRequest, ReclamacionResolverRequest } from '../../../models/reclamacion.model';
import { Objeto } from '../../../models/objeto.model';
import { Usuario } from '../../../models/usuario.model';
import { ReclamacionFacade } from '../../../facade/reclamacion.facade';
import { ObjetoFacade } from '../../../facade/objeto.facade';
import { UsuarioFacade } from '../../../facade/usuario.facade';
import { KeycloakService } from '../../../services/keycloak.service';

@Component({
  selector: 'app-reclamacion-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <section class="space-y-6">
      <div class="rounded-3xl bg-white p-6 shadow-sm">
        <h2 class="text-2xl font-bold text-[#102B50]">{{ isAdmin ? 'Gestión de reclamaciones' : 'Mis reclamaciones' }}</h2>
        <p class="text-slate-600">{{ isAdmin ? 'Consulta y resuelve solicitudes de recuperación.' : 'Solicita la recuperación de un objeto y consulta el estado de tus solicitudes.' }}</p>
      </div>

      @if (!isAdmin) {
        <div class="rf-card p-6">
          <h3 class="text-lg font-semibold text-[#102B50]">Nueva reclamación</h3>
          <form [formGroup]="form" (ngSubmit)="guardar()" class="mt-4 grid gap-4 md:grid-cols-2">
            <select formControlName="objetoId" class="rounded-xl border border-slate-300 px-4 py-2.5">
              <option [ngValue]="null">Seleccione un objeto disponible</option>
              <option *ngFor="let objeto of objetosDisponibles" [ngValue]="objeto.id">{{ objeto.titulo }}</option>
            </select>
            <input formControlName="mensaje" placeholder="Motivo o mensaje" class="rounded-xl border border-slate-300 px-4 py-2.5" />
            <div class="md:col-span-2">
              <button type="submit" [disabled]="form.invalid || loading || currentUserId === null" class="rf-btn-primary disabled:opacity-50">
                {{ loading ? 'Enviando...' : 'Enviar reclamación' }}
              </button>
            </div>
            @if (error) {
              <div class="md:col-span-2 rounded-2xl border border-red-200 bg-red-50 p-3 text-red-700">{{ error }}</div>
            }
          </form>
        </div>
      }

      @if (loadingList) {
        <div class="rf-card p-6 text-slate-500">Cargando reclamaciones...</div>
      } @else {
        <div class="overflow-hidden rounded-3xl bg-white shadow-sm">
          <table class="min-w-full text-sm">
            <thead class="bg-slate-100 text-left text-slate-700">
              <tr>
                <th class="px-4 py-3">ID</th>
                <th class="px-4 py-3">Objeto</th>
                @if (isAdmin) {
                  <th class="px-4 py-3">Usuario</th>
                }
                <th class="px-4 py-3">Estado</th>
                <th class="px-4 py-3">Acciones</th>
              </tr>
            </thead>
            <tbody>
              @for (r of reclamaciones; track r.id) {
                <tr class="border-t border-slate-200 transition hover:bg-slate-50">
                  <td class="px-4 py-3 font-semibold text-[#102B50]">{{ r.id }}</td>
                  <td class="px-4 py-3 text-slate-600">{{ r.objetoId }}</td>
                  @if (isAdmin) {
                    <td class="px-4 py-3 text-slate-600">{{ r.usuarioId }}</td>
                  }
                  <td class="px-4 py-3">
                    <span class="rf-chip" [class]="r.estado === 'APROBADA' ? 'bg-emerald-100 text-emerald-700' : r.estado === 'RECHAZADA' ? 'bg-red-100 text-red-700' : 'bg-amber-100 text-amber-700'">
                      {{ r.estado }}
                    </span>
                  </td>
                  <td class="px-4 py-3">
                    <div class="flex flex-wrap gap-2">
                      <a [routerLink]="['/reclamaciones', r.id]" class="rf-btn-primary px-3 py-1.5 text-xs">Ver</a>
                      @if (isAdmin) {
                        <button (click)="aprobar(r)" class="rounded-lg bg-emerald-600 px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-emerald-700">Aprobar</button>
                        <button (click)="rechazar(r)" class="rounded-lg bg-amber-600 px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-amber-700">Rechazar</button>
                        <button (click)="eliminar(r)" class="rounded-lg border border-red-600 px-3 py-1.5 text-xs font-semibold text-red-700 transition hover:bg-red-50">Eliminar</button>
                      }
                    </div>
                  </td>
                </tr>
              } @empty {
                <tr>
                  <td [attr.colspan]="isAdmin ? 5 : 4" class="px-4 py-10 text-center text-slate-500">No hay reclamaciones registradas.</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </section>
  `
})
export class ReclamacionList implements OnInit {
  reclamaciones: Reclamacion[] = [];
  objetos: Objeto[] = [];
  currentUser: Usuario | null = null;
  isAdmin = false;
  currentUserId: number | null = null;
  loading = false;
  loadingList = false;
  error: string | null = null;

  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private reclamacionFacade: ReclamacionFacade,
    private objetoFacade: ObjetoFacade,
    private usuarioFacade: UsuarioFacade,
    private keycloakService: KeycloakService,
    private confirmationService: ConfirmationService,
    private messageService: MessageService
  ) {
    this.form = this.fb.group({
      objetoId: [null as number | null, Validators.required],
      mensaje: ['', Validators.required]
    });
  }

  ngOnInit(): void {
    this.isAdmin = this.keycloakService.hasRole('ADMIN');

    if (this.isAdmin) {
      this.cargar();
    } else {
      this.usuarioFacade.getMe().subscribe({
        next: (usuario: Usuario) => {
          this.currentUser = usuario;
          this.currentUserId = usuario.id;
          this.cargar();
          this.cargarObjetos();
        },
        error: () => {
          this.error = 'No se pudo cargar el perfil del usuario.';
        }
      });
    }

    if (this.isAdmin) {
      this.cargarObjetos();
    }
  }

  get objetosDisponibles(): Objeto[] {
    return this.objetos.filter((objeto) => objeto.estado !== 'RECLAMADO' && objeto.estado !== 'CERRADO');
  }

  cargar(): void {
    this.loadingList = true;
    this.error = null;

    const request = this.isAdmin
      ? this.reclamacionFacade.getAll()
      : this.currentUserId
        ? this.reclamacionFacade.getByUsuario(this.currentUserId)
        : null;

    if (!request) {
      this.loadingList = false;
      return;
    }

    request.subscribe({
      next: (data: Reclamacion[]) => {
        this.reclamaciones = data;
        this.loadingList = false;
      },
      error: () => {
        this.error = 'No se pudo cargar las reclamaciones.';
        this.loadingList = false;
      }
    });
  }

  cargarObjetos(): void {
    this.objetoFacade.getAll().subscribe({
      next: (data: Objeto[]) => (this.objetos = data),
      error: () => (this.objetos = [])
    });
  }

  guardar(): void {
    if (this.form.invalid || this.currentUserId === null) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading = true;
    const value = this.form.getRawValue();
    const request: ReclamacionCreateRequest = {
      objetoId: Number(value.objetoId),
      usuarioId: this.currentUserId,
      mensaje: value.mensaje!
    };
    this.reclamacionFacade.create(request).subscribe({
      next: () => {
        this.loading = false;
        this.messageService.add({ severity: 'success', summary: 'Creada', detail: 'Reclamación enviada.' });
        this.form.reset({ objetoId: null, mensaje: '' });
        this.cargar();
      },
      error: () => {
        this.loading = false;
        this.error = 'No se pudo crear la reclamación.';
      }
    });
  }

  aprobar(reclamacion: Reclamacion): void {
    if (!this.isAdmin) return;
    const request: ReclamacionResolverRequest = { estado: 'APROBADA' };
    this.reclamacionFacade.resolver(reclamacion.id, request).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Aprobada', detail: 'Reclamación aprobada.' });
        this.cargar();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo aprobar.' })
    });
  }

  rechazar(reclamacion: Reclamacion): void {
    if (!this.isAdmin) return;
    const request: ReclamacionResolverRequest = { estado: 'RECHAZADA' };
    this.reclamacionFacade.resolver(reclamacion.id, request).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Rechazada', detail: 'Reclamación rechazada.' });
        this.cargar();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo rechazar.' })
    });
  }

  eliminar(reclamacion: Reclamacion): void {
    this.confirmationService.confirm({
      message: '¿Desea eliminar esta reclamación?',
      header: 'Confirmación',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.reclamacionFacade.delete(reclamacion.id).subscribe({
          next: () => {
            this.messageService.add({ severity: 'success', summary: 'Eliminada', detail: 'Reclamación eliminada.' });
            this.cargar();
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo eliminar.' })
        });
      }
    });
  }
}
