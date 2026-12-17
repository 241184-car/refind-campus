import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

import { ObjetoFacade } from '../../facade/objeto.facade';
import { CategoriaFacade } from '../../facade/categoria.facade';
import { CoincidenciaFacade } from '../../facade/coincidencia.facade';
import { ReclamacionFacade } from '../../facade/reclamacion.facade';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit {
  loading = false;
  totalObjetos = 0;
  objetosPerdidos = 0;
  objetosEncontrados = 0;
  objetosDevueltos = 0;
  totalCategorias = 0;
  totalCoincidencias = 0;
  reclamacionesPendientes = 0;

  constructor(
    private objetoFacade: ObjetoFacade,
    private categoriaFacade: CategoriaFacade,
    private coincidenciaFacade: CoincidenciaFacade,
    private reclamacionFacade: ReclamacionFacade
  ) {}

  ngOnInit(): void {
    this.loading = true;
    this.objetoFacade.getAll().subscribe({
      next: (data: any[]) => {
        this.totalObjetos = data.length;
        this.objetosPerdidos = data.filter((o) => o.tipo === 'PERDIDO').length;
        this.objetosEncontrados = data.filter((o) => o.tipo === 'ENCONTRADO').length;
        this.objetosDevueltos = data.filter((o) => o.estado === 'RECLAMADO' || o.estado === 'CERRADO').length;
        this.loading = false;
      },
      error: () => (this.loading = false)
    });
    this.categoriaFacade.getAll().subscribe({ next: (data: any[]) => (this.totalCategorias = data.length) });
    this.coincidenciaFacade.getAll().subscribe({ next: (data: any[]) => (this.totalCoincidencias = data.length) });
    this.reclamacionFacade.getAll('PENDIENTE').subscribe({ next: (data: any[]) => (this.reclamacionesPendientes = data.length) });
  }
}
