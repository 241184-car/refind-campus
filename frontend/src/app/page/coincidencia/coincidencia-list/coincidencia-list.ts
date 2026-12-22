import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ConfirmationService, MessageService } from 'primeng/api';

import { Coincidencia, CoincidenciaCreateRequest, CoincidenciaEstadoPatchRequest } from '../../../models/coincidencia.model';
import { Objeto } from '../../../models/objeto.model';
import { CoincidenciaFacade } from '../../../facade/coincidencia.facade';
import { ObjetoFacade } from '../../../facade/objeto.facade';
import { KeycloakService } from '../../../security/keycloak.service';
import { confirmarEliminacion } from '../../../utils/delete-confirmation';
import { DataTableShell } from '../../../components/data-table-shell/data-table-shell';
import { StatusChip } from '../../../components/status-chip/status-chip';
import { ejecutarAccionEstado } from '../../../shared/ejecutar-accion';

@Component({
  selector: 'app-coincidencia-list',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, DataTableShell, StatusChip],
  templateUrl: './coincidencia-list.html',
  styleUrl: './coincidencia-list.css'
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
    ejecutarAccionEstado({
      observable: this.coincidenciaFacade.updateEstado(coincidencia.id, request),
      messageService: this.messageService,
      successSummary: 'Confirmada',
      successDetail: 'Coincidencia confirmada.',
      errorDetail: 'No se pudo confirmar.',
      reload: () => this.cargar()
    });
  }

  rechazar(coincidencia: Coincidencia): void {
    if (!this.esAdministrador || coincidencia.estado !== 'SUGERIDA') return;
    const request: CoincidenciaEstadoPatchRequest = { estado: 'RECHAZADA' };
    ejecutarAccionEstado({
      observable: this.coincidenciaFacade.updateEstado(coincidencia.id, request),
      messageService: this.messageService,
      successSummary: 'Rechazada',
      successDetail: 'Coincidencia rechazada.',
      errorDetail: 'No se pudo rechazar.',
      reload: () => this.cargar()
    });
  }

  eliminar(coincidencia: Coincidencia): void {
    if (!this.esAdministrador) return;
    confirmarEliminacion(
      this.confirmationService,
      '¿Desea eliminar esta coincidencia?',
      () => {
        if (!this.esAdministrador) return;
        this.coincidenciaFacade.delete(coincidencia.id).subscribe({
          next: () => {
            this.messageService.add({ severity: 'success', summary: 'Eliminada', detail: 'Coincidencia eliminada.' });
            this.cargar();
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo eliminar.' })
        });
      }
    );
  }
}
