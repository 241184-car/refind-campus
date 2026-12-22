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
import { KeycloakService } from '../../../security/keycloak.service';
import { confirmarEliminacion } from '../../../utils/delete-confirmation';
import { DataTableShell } from '../../../components/data-table-shell/data-table-shell';
import { StatusChip } from '../../../components/status-chip/status-chip';
import { ejecutarAccionEstado } from '../../../shared/ejecutar-accion';

@Component({
  selector: 'app-reclamacion-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, DataTableShell, StatusChip],
  templateUrl: './reclamacion-list.html',
  styleUrl: './reclamacion-list.css'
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
    ejecutarAccionEstado({
      observable: this.reclamacionFacade.resolver(reclamacion.id, request),
      messageService: this.messageService,
      successSummary: 'Aprobada',
      successDetail: 'Reclamación aprobada.',
      errorDetail: 'No se pudo aprobar.',
      reload: () => this.cargar()
    });
  }

  rechazar(reclamacion: Reclamacion): void {
    if (!this.isAdmin) return;
    const request: ReclamacionResolverRequest = { estado: 'RECHAZADA' };
    ejecutarAccionEstado({
      observable: this.reclamacionFacade.resolver(reclamacion.id, request),
      messageService: this.messageService,
      successSummary: 'Rechazada',
      successDetail: 'Reclamación rechazada.',
      errorDetail: 'No se pudo rechazar.',
      reload: () => this.cargar()
    });
  }

  eliminar(reclamacion: Reclamacion): void {
    confirmarEliminacion(
      this.confirmationService,
      '¿Desea eliminar esta reclamación?',
      () => {
        this.reclamacionFacade.delete(reclamacion.id).subscribe({
          next: () => {
            this.messageService.add({ severity: 'success', summary: 'Eliminada', detail: 'Reclamación eliminada.' });
            this.cargar();
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo eliminar.' })
        });
      }
    );
  }
}
