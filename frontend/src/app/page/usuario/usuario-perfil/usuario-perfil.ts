import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MessageService } from 'primeng/api';

import { Usuario, UsuarioPerfilUpdateRequest } from '../../../models/usuario.model';
import { UsuarioFacade } from '../../../facade/usuario.facade';

@Component({
  selector: 'app-usuario-perfil',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="mx-auto max-w-2xl space-y-6">
      @if (loading) {
        <div class="rf-card p-8 text-center text-slate-500">Cargando perfil...</div>
      } @else if (error) {
        <div class="rounded-3xl border border-red-200 bg-red-50 p-6 text-red-700">{{ error }}</div>
      } @else if (usuario) {
        <div class="rf-card p-8">
          <div class="flex items-center gap-4">
            <span class="flex h-16 w-16 items-center justify-center rounded-2xl bg-[#EAF3FC] text-2xl font-bold text-[#1769AA]">
              {{ usuario.nombre.charAt(0) }}{{ usuario.apellido.charAt(0) }}
            </span>
            <div>
              <h2 class="text-2xl font-bold text-[#102B50]">{{ usuario.nombre }} {{ usuario.apellido }}</h2>
              <p class="text-slate-600">{{ usuario.keycloakId }}</p>
            </div>
          </div>

          <form [formGroup]="form" (ngSubmit)="guardar()" class="mt-6 grid gap-4">
            <input formControlName="nombre" placeholder="Nombre" class="rounded-xl border border-slate-300 px-4 py-2.5" />
            <input formControlName="apellido" placeholder="Apellido" class="rounded-xl border border-slate-300 px-4 py-2.5" />
            <input formControlName="email" placeholder="Email" class="rounded-xl border border-slate-300 px-4 py-2.5" />
            <input formControlName="telefono" placeholder="Teléfono" class="rounded-xl border border-slate-300 px-4 py-2.5" />
            <div class="flex gap-3">
              <button type="submit" [disabled]="form.invalid || saving" class="rf-btn-primary disabled:opacity-50">
                {{ saving ? 'Guardando...' : 'Guardar' }}
              </button>
            </div>
            @if (error) {
              <div class="rounded-2xl border border-red-200 bg-red-50 p-3 text-red-700">{{ error }}</div>
            }
          </form>
        </div>
      }
    </section>
  `
})
export class UsuarioPerfil implements OnInit {
  usuario: Usuario | null = null;
  loading = false;
  saving = false;
  error: string | null = null;

  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private usuarioFacade: UsuarioFacade,
    private messageService: MessageService
  ) {
    this.form = this.fb.group({
      nombre: ['', Validators.required],
      apellido: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      telefono: ['']
    });
  }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loading = true;
    this.usuarioFacade.getById(id).subscribe({
      next: (data: Usuario) => {
        this.usuario = data;
        this.form.patchValue({
          nombre: data.nombre,
          apellido: data.apellido,
          email: data.email,
          telefono: data.telefono || ''
        });
        this.loading = false;
      },
      error: () => {
        this.error = 'No se pudo cargar el perfil.';
        this.loading = false;
      }
    });
  }

  guardar(): void {
    if (!this.usuario || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving = true;
    const value = this.form.getRawValue();
    const request: UsuarioPerfilUpdateRequest = {
      nombre: value.nombre!,
      apellido: value.apellido!,
      email: value.email!,
      telefono: value.telefono || null
    };
    this.usuarioFacade.updateProfile(this.usuario.id, request).subscribe({
      next: (data: Usuario) => {
        this.usuario = data;
        this.saving = false;
        this.messageService.add({ severity: 'success', summary: 'Actualizado', detail: 'Perfil actualizado.' });
      },
      error: () => {
        this.saving = false;
        this.error = 'No se pudo actualizar el perfil.';
      }
    });
  }
}
