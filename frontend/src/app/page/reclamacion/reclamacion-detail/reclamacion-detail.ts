import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { ConfirmationService, MessageService } from 'primeng/api';

import { Reclamacion } from '../../../models/reclamacion.model';
import { ReclamacionFacade } from '../../../facade/reclamacion.facade';
import { KeycloakService } from '../../../security/keycloak.service';

@Component({
  selector: 'app-reclamacion-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './reclamacion-detail.html',
  styleUrl: './reclamacion-detail.css'
})
export class ReclamacionDetail implements OnInit {
  reclamacion: Reclamacion | null = null;
  loading = false;
  error: string | null = null;
  isAdmin = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private reclamacionFacade: ReclamacionFacade,
    private keycloakService: KeycloakService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.isAdmin = this.keycloakService.hasRole('ADMIN');
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loading = true;
    this.reclamacionFacade.getById(id).subscribe({
      next: (data: Reclamacion) => {
        this.reclamacion = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'No se pudo cargar la reclamación.';
        this.loading = false;
      }
    });
  }

  resolver(estado: 'APROBADA' | 'RECHAZADA'): void {
    if (!this.reclamacion || !this.isAdmin) return;
    this.reclamacionFacade.resolver(this.reclamacion.id, { estado }).subscribe({
      next: (data: Reclamacion) => {
        this.reclamacion = data;
        this.messageService.add({ severity: 'success', summary: 'Resuelta', detail: 'Reclamación actualizada.' });
      },
      error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo resolver.' })
    });
  }
}
