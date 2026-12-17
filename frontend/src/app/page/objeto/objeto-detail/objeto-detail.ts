import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { ConfirmationService, MessageService } from 'primeng/api';

import { ObjetoService } from '../../../services/objeto.service';
import { ObjetoPermisosService } from '../../../services/objeto-permisos.service';
import { Objeto } from '../../../models/objeto.model';

@Component({
  selector: 'app-objeto-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './objeto-detail.html',
  styleUrl: './objeto-detail.css'
})
export class ObjetoDetail implements OnInit {
  objeto: Objeto | null = null;
  loading = false;
  error: string | null = null;
  puedeGestionar = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private objetoService: ObjetoService,
    private objetoPermisosService: ObjetoPermisosService,
    private confirmationService: ConfirmationService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loading = true;
    this.objetoService.getById(id).subscribe({
      next: (data) => {
        this.objeto = data;
        this.loading = false;
        this.resolverPermisos(data);
      },
      error: () => {
        this.objeto = null;
        this.puedeGestionar = false;
        this.error = 'No se pudo cargar el objeto.';
        this.loading = false;
      }
    });
  }

  private resolverPermisos(objeto: Objeto): void {
    this.objetoPermisosService.puedeGestionar(objeto.usuarioId).subscribe({
      next: (permitido) => (this.puedeGestionar = permitido),
      error: () => (this.puedeGestionar = false)
    });
  }

  eliminar(): void {
    if (!this.objeto || !this.puedeGestionar) return;
    this.confirmationService.confirm({
      message: '¿Desea eliminar este objeto?',
      header: 'Confirmación',
      icon: 'pi pi-exclamation-triangle',
      accept: () => {
        this.objetoService.delete(this.objeto!.id).subscribe({
          next: () => {
            this.messageService.add({ severity: 'success', summary: 'Eliminado', detail: 'Objeto eliminado correctamente.' });
            this.router.navigate(['/objetos']).catch(() => {
              this.messageService.add({
                severity: 'warn',
                summary: 'Navegación',
                detail: 'El objeto se eliminó, pero no se pudo volver al listado.'
              });
            });
          },
          error: () => this.messageService.add({ severity: 'error', summary: 'Error', detail: 'No se pudo eliminar el objeto.' })
        });
      }
    });
  }

  tipoClass(tipo: string): string {
    return tipo === 'PERDIDO' ? 'bg-amber-100 text-amber-700' : 'bg-emerald-100 text-emerald-700';
  }
}
