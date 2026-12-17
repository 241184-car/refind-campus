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
  templateUrl: './usuario-list.html',
  styleUrl: './usuario-list.css'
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
