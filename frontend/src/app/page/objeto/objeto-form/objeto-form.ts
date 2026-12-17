import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MessageService } from 'primeng/api';

import { CategoriaService } from '../../../services/categoria.service';
import { KeycloakService } from '../../../security/keycloak.service';
import { ObjetoService } from '../../../services/objeto.service';
import { Categoria } from '../../../models/categoria.model';
import { EstadoObjeto, Objeto, TipoObjeto } from '../../../models/objeto.model';

@Component({
  selector: 'app-objeto-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './objeto-form.html',
  styleUrl: './objeto-form.css'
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
