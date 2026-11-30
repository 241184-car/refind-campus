import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ConfirmationService, MessageService } from 'primeng/api';

import { Usuario, UsuarioCreateRequest, UsuarioEstadoPatchRequest, UsuarioPerfilUpdateRequest } from '../../../models/usuario.model';
import { UsuarioFacade } from '../../../facade/usuario.facade';

@Component({
  selector: 'app-usuario-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="space-y-6">
      <div class="flex flex-col gap-4 rounded-3xl bg-white p-6 shadow-sm lg:flex-row lg:items-center lg:justify-between">
        <div>
          <h2 class="text-2xl font-bold text-[#102B50]">Gestión de usuarios</h2>
          <p class="text-slate-600">Administra perfiles sincronizados con Keycloak.</p>
        </div>
      </div>

      <div class="rf-card p-6">
        <h3 class="text-lg font-semibold text-[#102B50]">{{ editId ? 'Editar perfil' : 'Nuevo usuario' }}</h3>
        <form [formGroup]="form" (ngSubmit)="guardar()" class="mt-4 grid gap-4 md:grid-cols-2">
          <input formControlName="keycloakId" placeholder="Keycloak ID" class="rounded-xl border border-slate-300 px-4 py-2.5" [disabled]="!!editId" />
          <input formControlName="nombre" placeholder="Nombre" class="rounded-xl border border-slate-300 px-4 py-2.5" />
          <input formControlName="apellido" placeholder="Apellido" class="rounded-xl border border-slate-300 px-4 py-2.5" />
          <input formControlName="email" placeholder="Email" class="rounded-xl border border-slate-300 px-4 py-2.5" />
          <input formControlName="telefono" placeholder="Teléfono" class="rounded-xl border border-slate-300 px-4 py-2.5" />
          <div class="md:col-span-2 flex flex-wrap gap-3">
            <button type="submit" [disabled]="form.invalid || loading" class="rf-btn-primary disabled:opacity-50">
              {{ loading ? 'Guardando...' : 'Guardar' }}
            </button>
            <button type="button" (click)="limpiar()" class="rf-btn-secondary">Limpiar</button>
          </div>
          @if (error) {
            <div class="md:col-span-2 rounded-2xl border border-red-200 bg-red-50 p-3 text-red-700">{{ error }}</div>
          }
        </form>
      </div>

      @if (loadingList) {
        <div class="rf-card p-6 text-slate-500">Cargando usuarios...</div>
      } @else {
        <div class="overflow-hidden rounded-3xl bg-white shadow-sm">
          <table class="min-w-full text-sm">
            <thead class="bg-slate-100 text-left text-slate-700">
              <tr>
                <th class="px-4 py-3">Nombre</th>
                <th class="px-4 py-3">Email</th>
                <th class="px-4 py-3">Rol</th>
                <th class="px-4 py-3">Estado</th>
                <th class="px-4 py-3">Acciones</th>
              </tr>
            </thead>
            <tbody>
              @for (usuario of usuarios; track usuario.id) {
                <tr class="border-t border-slate-200 transition hover:bg-slate-50">
                  <td class="px-4 py-3 font-semibold text-[#102B50]">{{ usuario.nombre }} {{ usuario.apellido }}</td>
                  <td class="px-4 py-3 text-slate-600">{{ usuario.email }}</td>
                  <td class="px-4 py-3">
                    <span class="rf-chip bg-[#EAF3FC] text-[#1769AA]">{{ usuario.rol }}</span>
                  </td>
                  <td class="px-4 py-3">
                    <span class="rf-chip" [class]="usuario.estado === 'ACTIVO' ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-200 text-slate-600'">
                      {{ usuario.estado }}
                    </span>
                  </td>
                  <td class="px-4 py-3">
                    <div class="flex flex-wrap gap-2">
                      <button (click)="editar(usuario)" class="rf-btn-primary px-3 py-1.5 text-xs">Editar</button>
                      <button (click)="cambiarEstado(usuario)" class="rf-btn-secondary px-3 py-1.5 text-xs">Estado</button>
                      <button (click)="eliminar(usuario)" class="rounded-lg border border-red-600 px-3 py-1.5 text-xs font-semibold text-red-700 transition hover:bg-red-50">Eliminar</button>
                    </div>
                  </td>
                </tr>
              } @empty {
                <tr>
                  <td colspan="5" class="px-4 py-10 text-center text-slate-500">No hay usuarios registrados.</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      }
    </section>
  `
})
export class UsuarioList implements OnInit {
  usuarios: Usuario[] = [];
  editId: number | null = null;
  loading = false;
  loadingList = false;
  error: string | null = null;

  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private usuarioFacade: UsuarioFacade,
    private confirmationService: ConfirmationService,
    private messageService: MessageService
  ) {
    this.form = this.fb.group({
      keycloakId: ['', Validators.required],
      nombre: ['', Validators.required],
      apellido: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      telefono: ['']
    });
  }

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.loadingList = true;
    this.error = null;
    this.usuarioFacade.getAll().subscribe({
      next: (data: Usuario[]) => {
        this.usuarios = data;
        this.loadingList = false;
      },
      error: () => {
        this.error = 'No se pudo cargar los usuarios.';
        this.loadingList = false;
      }
    });
  }

  editar(usuario: Usuario): void {
    this.editId = usuario.id;
    this.form.patchValue({
      keycloakId: usuario.keycloakId,
      nombre: usuario.nombre,
      apellido: usuario.apellido,
      email: usuario.email,
      telefono: usuario.telefono || ''
    });
    this.form.get('keycloakId')?.disable();
  }

  limpiar(): void {
    this.editId = null;
    this.form.reset({ keycloakId: '', nombre: '', apellido: '', email: '', telefono: '' });
    this.form.get('keycloakId')?.enable();
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.loading = true;
    this.error = null;
    const value = this.form.getRawValue();

    if (this.editId) {
      const request: UsuarioPerfilUpdateRequest = {
        nombre: value.nombre!,
        apellido: value.apellido!,
        email: value.email!,
        telefono: value.telefono || null
      };
      this.usuarioFacade.updateProfile(this.editId, request).subscribe({
        next: () => {
          this.loading = false;
          this.messageService.add({ severity: 'success', summary: 'Actualizado', detail: 'Perfil actualizado.' });
          this.limpiar();
          this.cargar();
        },
        error: () => {
          this.loading = false;
          this.error = 'No se pudo actualizar el perfil.';
        }
      });
    } else {
      const request: UsuarioCreateRequest = {
        keycloakId: value.keycloakId!,
        nombre: value.nombre!,
        apellido: value.apellido!,
        email: value.email!,
        telefono: value.telefono || null
      };
      this.usuarioFacade.create(request).subscribe({
        next: () => {
          this.loading = false;
          this.messageService.add({ severity: 'success', summary: 'Creado', detail: 'Usuario creado.' });
          this.limpiar();
          this.cargar();
        },
        error: () => {
          this.loading = false;
          this.error = 'No se pudo crear el usuario.';
        }
      });
    }
  }

  cambiarEstado(usuario: Usuario): void {
    const nuevoEstado = usuario.estado === 'ACTIVO' ? 'INACTIVO' : 'ACTIVO';
    const request: UsuarioEstadoPatchRequest = { estado: nuevoEstado };
    this.usuarioFacade.updateEstado(usuario.id, request).subscribe({
      next: () => {
        this.messageService.add({ severity: 'success', summary: 'Estado', detail: 'Estado actualizado.' });
        this.cargar();
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo actualizar el estado.' })
    });
  }

  eliminar(usuario: Usuario): void {
    this.confirmationService.confirm({
      message: `¿Desea eliminar al usuario "${usuario.nombre}"?`,
      header: 'Confirmación',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.usuarioFacade.delete(usuario.id).subscribe({
          next: () => {
            this.messageService.add({ severity: 'success', summary: 'Eliminado', detail: 'Usuario eliminado.' });
            this.cargar();
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo eliminar el usuario.' })
        });
      }
    });
  }
}
