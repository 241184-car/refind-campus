import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { of, Subscription, switchMap, timer } from 'rxjs';

import { CategoriaService } from '../../../services/categoria.service';
import { ObjetoService } from '../../../services/objeto.service';
import { ObjetoPermisosService } from '../../../services/objeto-permisos.service';
import { Categoria } from '../../../models/categoria.model';
import { Objeto, ObjetoFiltros, TipoObjeto, EstadoObjeto } from '../../../models/objeto.model';
import { Usuario } from '../../../models/usuario.model';

@Component({
  selector: 'app-objeto-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './objeto-list.html',
  styleUrl: './objeto-list.css'
})
export class ObjetoList implements OnInit, OnDestroy {
  objetos: Objeto[] = [];
  categorias: Categoria[] = [];
  loading = false;
  error: string | null = null;
  busqueda = '';
  filtros: ObjetoFiltros = {};
  usuarioActual: Usuario | null = null;
  private carga?: Subscription;

  constructor(
    private objetoService: ObjetoService,
    private categoriaService: CategoriaService,
    private objetoPermisosService: ObjetoPermisosService
  ) {}

  ngOnInit(): void {
    this.categoriaService.getAll().subscribe({
      next: (data) => (this.categorias = data),
      error: () => (this.categorias = [])
    });
    this.objetoPermisosService.getUsuarioActual().subscribe({
      next: (usuario) => (this.usuarioActual = usuario),
      error: () => (this.usuarioActual = null)
    });
    this.cargar();
  }

  buscar(texto: string): void {
    this.busqueda = texto;
    this.cargar(250);
  }

  ngOnDestroy(): void {
    this.carga?.unsubscribe();
  }

  cargar(espera = 0): void {
    this.carga?.unsubscribe();
    this.loading = true;
    this.error = null;
    const filtros = { ...this.filtros, q: this.busqueda };
    this.carga = (espera ? timer(espera) : of(0)).pipe(
      switchMap(() => this.objetoService.getAll(filtros))
    ).subscribe({
      next: (data) => {
        this.objetos = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'No se pudo conectar con el backend. Verifique que el servicio esté disponible.';
        this.loading = false;
      }
    });
  }

  tipoClass(tipo: TipoObjeto): string {
    return tipo === 'PERDIDO' ? 'bg-amber-100 text-amber-700' : 'bg-emerald-100 text-emerald-700';
  }

  categoriaNombre(id: number): string {
    return this.categorias.find((categoria) => categoria.id === id)?.nombre ?? 'Sin categoría';
  }

  puedeGestionar(objeto: Objeto): boolean {
    return this.objetoPermisosService.puedeGestionarCon(objeto.usuarioId, this.usuarioActual);
  }
}
