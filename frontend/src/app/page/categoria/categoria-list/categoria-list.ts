import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ConfirmationService, MessageService } from 'primeng/api';

import { CategoriaService } from '../../../services/categoria.service';
import { KeycloakService } from '../../../services/keycloak.service';
import { Categoria, CategoriaCreateRequest, CategoriaUpdateRequest } from '../../../models/categoria.model';

@Component({
  selector: 'app-categoria-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  template: `
    <section class="space-y-6">
      <div class="flex flex-col gap-4 rounded-3xl bg-white p-6 shadow-sm lg:flex-row lg:items-center lg:justify-between">
        <div>
          <h2 class="text-2xl font-bold text-[#102B50]">{{ esAdministrador ? 'Gestión de categorías' : 'Categorías' }}</h2>
          <p class="text-slate-600">{{ esAdministrador ? 'Organiza las categorías utilizadas para clasificar objetos.' : 'Consulta las categorías utilizadas para clasificar objetos.' }}</p>
        </div>
      </div>

      @if (esAdministrador) {
      <div class="rf-card p-6">
        <h3 class="text-lg font-semibold text-[#102B50]">{{ editId ? 'Editar categoría' : 'Nueva categoría' }}</h3>
        <form [formGroup]="form" (ngSubmit)="guardar()" class="mt-4 grid gap-4 md:grid-cols-3">
          <input formControlName="nombre" placeholder="Nombre" class="rounded-xl border border-slate-300 px-4 py-2.5" />
          <input formControlName="descripcion" placeholder="Descripción" class="rounded-xl border border-slate-300 px-4 py-2.5" />
          <label class="flex items-center gap-2 rounded-xl border border-slate-300 px-4 py-2.5 text-sm font-semibold text-slate-700">
            <input type="checkbox" formControlName="activo" /> Activa
          </label>
          <div class="md:col-span-3 flex flex-wrap gap-3">
            <button type="submit" [disabled]="form.invalid || loading" class="rf-btn-primary disabled:opacity-50">
              {{ loading ? 'Guardando...' : 'Guardar' }}
            </button>
            <button type="button" (click)="limpiar()" class="rf-btn-secondary">Limpiar</button>
          </div>
        </form>
      </div>
      }

      @if (error) {
        <div role="alert" class="rounded-2xl border border-red-200 bg-red-50 p-3 text-red-700">{{ error }}</div>
      }

      @if (loadingList) {
        <div class="rf-card p-6 text-slate-500">Cargando categorías...</div>
      } @else {
        <div class="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          @for (categoria of categorias; track categoria.id) {
            <article class="rf-card p-6 transition hover:-translate-y-1">
              <div class="flex items-start justify-between gap-3">
                <div>
                  <h3 class="text-lg font-bold text-[#102B50]">{{ categoria.nombre }}</h3>
                  <p class="mt-1 text-sm text-slate-600">{{ categoria.descripcion || 'Sin descripción' }}</p>
                </div>
                <span class="rf-chip" [class]="categoria.activo ? 'bg-emerald-100 text-emerald-700' : 'bg-slate-200 text-slate-600'">
                  {{ categoria.activo ? 'Activa' : 'Inactiva' }}
                </span>
              </div>
              @if (esAdministrador) {
                <div class="mt-5 flex gap-2">
                  <button type="button" (click)="editar(categoria)" class="rf-btn-primary px-3 py-2 text-xs">Editar</button>
                  <button type="button" (click)="eliminar(categoria)" class="rf-btn-secondary px-3 py-2 text-xs border-red-600 text-red-700 hover:bg-red-50">Eliminar</button>
                </div>
              }
            </article>
          } @empty {
            <div class="rf-empty md:col-span-3 p-10 text-center text-slate-500">No hay categorías registradas.</div>
          }
        </div>
      }
    </section>
  `
})
export class CategoriaList implements OnInit {
  categorias: Categoria[] = [];
  editId: number | null = null;
  loading = false;
  loadingList = false;
  error: string | null = null;

  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private categoriaService: CategoriaService,
    private confirmationService: ConfirmationService,
    private messageService: MessageService,
    private keycloakService: KeycloakService
  ) {
    this.form = this.fb.group({
      nombre: ['', Validators.required],
      descripcion: [''],
      activo: [true]
    });
  }

  get esAdministrador(): boolean {
    return this.keycloakService.isAuthenticated() && this.keycloakService.hasRole('ADMIN');
  }

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.loadingList = true;
    this.categoriaService.getAll().subscribe({
      next: (data: Categoria[]) => {
        this.categorias = data;
        this.loadingList = false;
      },
      error: () => {
        this.error = 'No se pudo cargar las categorías.';
        this.loadingList = false;
      }
    });
  }

  editar(categoria: Categoria): void {
    if (!this.esAdministrador) return;
    this.editId = categoria.id;
    this.form.patchValue({
      nombre: categoria.nombre,
      descripcion: categoria.descripcion || '',
      activo: categoria.activo
    });
  }

  limpiar(): void {
    this.editId = null;
    this.form.reset({ nombre: '', descripcion: '', activo: true });
  }

  guardar(): void {
    if (!this.esAdministrador) return;
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.error = null;
    const value = this.form.getRawValue();

    if (this.editId) {
      const request: CategoriaUpdateRequest = {
        nombre: value.nombre!,
        descripcion: value.descripcion || null,
        activo: !!value.activo
      };
      this.categoriaService.update(this.editId, request).subscribe({
        next: () => {
          this.loading = false;
          this.messageService.add({ severity: 'success', summary: 'Actualizado', detail: 'Categoría actualizada.' });
          this.limpiar();
          this.cargar();
        },
        error: () => {
          this.loading = false;
          this.error = 'No se pudo actualizar la categoría.';
        }
      });
    } else {
      const request: CategoriaCreateRequest = {
        nombre: value.nombre!,
        descripcion: value.descripcion || null,
        activo: !!value.activo
      };
      this.categoriaService.create(request).subscribe({
        next: () => {
          this.loading = false;
          this.messageService.add({ severity: 'success', summary: 'Creada', detail: 'Categoría creada.' });
          this.limpiar();
          this.cargar();
        },
        error: () => {
          this.loading = false;
          this.error = 'No se pudo crear la categoría.';
        }
      });
    }
  }

  eliminar(categoria: Categoria): void {
    if (!this.esAdministrador) return;
    this.confirmationService.confirm({
      message: `¿Desea eliminar la categoría "${categoria.nombre}"?`,
      header: 'Confirmación',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        if (!this.esAdministrador) return;
        this.categoriaService.delete(categoria.id).subscribe({
          next: () => {
            this.messageService.add({ severity: 'success', summary: 'Eliminada', detail: 'Categoría eliminada.' });
            this.cargar();
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo eliminar la categoría. Verifique que no tenga objetos asociados.' })
        });
      }
    });
  }
}
