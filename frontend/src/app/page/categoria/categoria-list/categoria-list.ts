import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ConfirmationService, MessageService } from 'primeng/api';

import { CategoriaService } from '../../../services/categoria.service';
import { KeycloakService } from '../../../security/keycloak.service';
import { Categoria, CategoriaCreateRequest, CategoriaUpdateRequest } from '../../../models/categoria.model';

@Component({
  selector: 'app-categoria-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './categoria-list.html',
  styleUrl: './categoria-list.css'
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
