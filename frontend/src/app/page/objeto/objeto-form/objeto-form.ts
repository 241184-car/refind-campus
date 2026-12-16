import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MessageService } from 'primeng/api';

import { CategoriaService } from '../../../services/categoria.service';
import { KeycloakService } from '../../../services/keycloak.service';
import { ObjetoService } from '../../../services/objeto.service';
import { Categoria } from '../../../models/categoria.model';
import { EstadoObjeto, Objeto, TipoObjeto } from '../../../models/objeto.model';

@Component({
  selector: 'app-objeto-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <section class="mx-auto max-w-3xl">
      <div class="rf-card p-8">
        <h2 class="text-2xl font-bold text-[#102B50]">{{ editMode ? 'Editar objeto' : 'Registrar objeto' }}</h2>
        <p class="mt-1 text-slate-600">Complete la información del objeto perdido o encontrado.</p>

        <form [formGroup]="form" (ngSubmit)="guardar()" class="mt-6 grid gap-4 md:grid-cols-2">
          <div class="md:col-span-2">
            <label class="mb-1 block text-sm font-semibold text-slate-700">Título</label>
            <input formControlName="titulo" class="w-full rounded-xl border border-slate-300 px-4 py-2.5" />
            <small *ngIf="invalid('titulo')" class="mt-1 block text-red-600">El título es obligatorio.</small>
          </div>

          <div class="md:col-span-2">
            <label class="mb-1 block text-sm font-semibold text-slate-700">Descripción</label>
            <textarea formControlName="descripcion" rows="3" class="w-full rounded-xl border border-slate-300 px-4 py-2.5"></textarea>
            <small *ngIf="invalid('descripcion')" class="mt-1 block text-red-600">La descripción es obligatoria.</small>
          </div>

          <div>
            <label class="mb-1 block text-sm font-semibold text-slate-700">Tipo</label>
            <select formControlName="tipo" class="w-full rounded-xl border border-slate-300 px-4 py-2.5">
              <option value="PERDIDO">Perdido</option>
              <option value="ENCONTRADO">Encontrado</option>
            </select>
          </div>

          @if (editMode && estadoOriginal && keycloakService.hasRole('ADMIN')) {
            <div>
              <label for="estadoObjeto" class="mb-1 block text-sm font-semibold text-slate-700">Estado</label>
              <select id="estadoObjeto" formControlName="estado" class="w-full rounded-xl border border-slate-300 px-4 py-2.5">
                <option [value]="estadoOriginal">{{ estadoOriginal }}</option>
                @if (estadoOriginal === 'REGISTRADO') {
                  <option value="EN_REVISION">En revisión</option>
                } @else if (estadoOriginal === 'EN_REVISION') {
                  <option value="REGISTRADO">Registrado</option>
                }
                @if (estadoOriginal !== 'CERRADO') {
                  <option value="CERRADO">Cerrado</option>
                }
              </select>
            </div>
          }

          <div>
            <label class="mb-1 block text-sm font-semibold text-slate-700">Categoría</label>
            <select formControlName="categoriaId" class="w-full rounded-xl border border-slate-300 px-4 py-2.5">
              <option *ngFor="let c of categorias" [value]="c.id">{{ c.nombre }}</option>
            </select>
          </div>

          <div>
            <label class="mb-1 block text-sm font-semibold text-slate-700">Fecha del evento</label>
            <input type="datetime-local" formControlName="fechaEvento" class="w-full rounded-xl border border-slate-300 px-4 py-2.5" />
          </div>

          <div>
            <label class="mb-1 block text-sm font-semibold text-slate-700">Lugar</label>
            <input formControlName="lugar" class="w-full rounded-xl border border-slate-300 px-4 py-2.5" />
            <small *ngIf="invalid('lugar')" class="mt-1 block text-red-600">El lugar es obligatorio.</small>
          </div>

          <div class="md:col-span-2">
            <label class="mb-1 block text-sm font-semibold text-slate-700">URL de imagen</label>
            <input formControlName="imagenUrl" class="w-full rounded-xl border border-slate-300 px-4 py-2.5" />
          </div>

          @if (error) {
            <div class="md:col-span-2 rounded-2xl border border-red-200 bg-red-50 p-4 text-red-700">{{ error }}</div>
          }

          <div class="md:col-span-2 flex flex-wrap gap-3">
            <button type="submit" [disabled]="form.invalid || loading" class="rf-btn-primary disabled:opacity-50">
              {{ loading ? 'Guardando...' : 'Guardar' }}
            </button>
            <a routerLink="/objetos" class="rf-btn-secondary">Cancelar</a>
          </div>
        </form>
      </div>
    </section>
  `
})
export class ObjetoForm implements OnInit {
  editMode = false;
  objectId: number | null = null;
  estadoOriginal: EstadoObjeto | null = null;
  categorias: Categoria[] = [];
  loading = false;
  error: string | null = null;

  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private objetoService: ObjetoService,
    private categoriaService: CategoriaService,
    private messageService: MessageService,
    public keycloakService: KeycloakService
  ) {
    this.form = this.fb.group({
      titulo: ['', Validators.required],
      descripcion: ['', Validators.required],
      tipo: ['PERDIDO' as TipoObjeto, Validators.required],
      estado: ['REGISTRADO'],
      categoriaId: [null as number | null, Validators.required],
      fechaEvento: ['', Validators.required],
      lugar: ['', Validators.required],
      imagenUrl: ['']
    });
  }

  ngOnInit(): void {
    this.categoriaService.getAll().subscribe({
      next: (data: Categoria[]) => (this.categorias = data),
      error: () => (this.categorias = [])
    });

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.editMode = true;
      this.objectId = Number(idParam);
      this.objetoService.getById(this.objectId).subscribe({
        next: (objeto: Objeto) => this.patchForm(objeto),
        error: () => (this.error = 'No se pudo cargar el objeto.')
      });
    }
  }

  patchForm(objeto: Objeto): void {
    this.estadoOriginal = objeto.estado;
    this.form.patchValue({
      titulo: objeto.titulo,
      descripcion: objeto.descripcion,
      tipo: objeto.tipo,
      estado: objeto.estado,
      categoriaId: objeto.categoriaId,
      fechaEvento: this.toDateTimeLocal(objeto.fechaEvento),
      lugar: objeto.lugar,
      imagenUrl: objeto.imagenUrl || ''
    });
  }

  invalid(control: string): boolean {
    const c = this.form.get(control);
    return !!c && c.invalid && (c.dirty || c.touched);
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading = true;
    this.error = null;
    const value = this.form.getRawValue();

    if (this.editMode && this.objectId) {
      const request = {
        titulo: value.titulo!,
        descripcion: value.descripcion!,
        tipo: value.tipo as TipoObjeto,
        categoriaId: Number(value.categoriaId),
        fechaEvento: this.toIso(value.fechaEvento!),
        lugar: value.lugar!,
        estado: this.keycloakService.hasRole('ADMIN') && value.estado !== this.estadoOriginal
          ? value.estado as EstadoObjeto
          : undefined,
        imagenUrl: value.imagenUrl || null
      };
      this.objetoService.update(this.objectId, request).subscribe({
        next: () => {
          this.loading = false;
          this.messageService.add({ severity: 'success', summary: 'Actualizado', detail: 'Objeto actualizado correctamente.' });
          this.irAlDetalle(this.objectId!);
        },
        error: () => {
          this.loading = false;
          this.error = 'No se pudo actualizar el objeto.';
        }
      });
    } else {
      const request = {
        titulo: value.titulo!,
        descripcion: value.descripcion!,
        tipo: value.tipo as TipoObjeto,
        categoriaId: Number(value.categoriaId),
        fechaEvento: this.toIso(value.fechaEvento!),
        lugar: value.lugar!,
        imagenUrl: value.imagenUrl || null
      };
      this.objetoService.create(request).subscribe({
        next: (objeto: Objeto) => {
          this.loading = false;
          this.messageService.add({ severity: 'success', summary: 'Registrado', detail: 'Objeto registrado correctamente.' });
          this.irAlDetalle(objeto.id);
        },
        error: () => {
          this.loading = false;
          this.error = 'No se pudo registrar el objeto.';
        }
      });
    }
  }

  private irAlDetalle(objetoId: number): void {
    this.router.navigate(['/objetos', objetoId]).catch(() => {
      this.error = 'El objeto se guardó, pero no se pudo abrir su detalle.';
    });
  }

  private toDateTimeLocal(value: string): string {
    if (!value) return '';
    return value.length > 16 ? value.substring(0, 16) : value;
  }

  private toIso(value: string): string {
    return value.length === 16 ? `${value}:00` : value;
  }
}
