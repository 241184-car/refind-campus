import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

import { Objeto, ObjetoFiltros } from '../../models/objeto.model';
import { Categoria } from '../../models/categoria.model';
import { ObjetoFacade } from '../../facade/objeto.facade';
import { CategoriaFacade } from '../../facade/categoria.facade';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class Home implements OnInit {
  objetos: Objeto[] = [];
  categorias: Categoria[] = [];
  loading = false;
  error: string | null = null;

  constructor(
    private objetoFacade: ObjetoFacade,
    private categoriaFacade: CategoriaFacade
  ) {}

  ngOnInit(): void {
    this.loading = true;
    this.categoriaFacade.getAll().subscribe({
      next: (data: Categoria[]) => (this.categorias = data),
      error: () => (this.categorias = [])
    });
    this.objetoFacade.getAll().subscribe({
      next: (data: Objeto[]) => {
        this.objetos = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'No se pudo cargar la información del sistema.';
        this.loading = false;
      }
    });
  }

  get perdidos(): number {
    return this.objetos.filter((objeto) => objeto.tipo === 'PERDIDO').length;
  }

  get encontrados(): number {
    return this.objetos.filter((objeto) => objeto.tipo === 'ENCONTRADO').length;
  }

  get devueltos(): number {
    return this.objetos.filter((objeto) => objeto.estado === 'RECLAMADO' || objeto.estado === 'CERRADO').length;
  }

  get recientes(): Objeto[] {
    return [...this.objetos].slice(0, 6);
  }

  categoriaNombre(id: number): string {
    return this.categorias.find((categoria) => categoria.id === id)?.nombre ?? 'Sin categoría';
  }
}
