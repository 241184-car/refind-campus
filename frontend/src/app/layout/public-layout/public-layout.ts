import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { KeycloakService } from '../../services/keycloak.service';

@Component({
  selector: 'app-public-layout',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  template: `
    <div class="min-h-screen bg-slate-50">
      <header class="sticky top-0 z-40 border-b border-slate-200 bg-white/95 backdrop-blur">
        <div class="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-4 px-4 py-4 sm:px-6 lg:px-8">
          <a routerLink="/" class="flex items-center gap-3">
            <span class="flex h-10 w-10 items-center justify-center rounded-xl bg-[#1769AA] text-white shadow-sm">
              <i class="pi pi-search"></i>
            </span>
            <span>
              <span class="block text-lg font-bold leading-tight text-[#102B50]">ReFind Campus</span>
              <span class="block text-xs font-medium text-slate-500">UNAMBA · Objetos perdidos y encontrados</span>
            </span>
          </a>

          <nav class="flex flex-wrap items-center gap-2 text-sm font-medium">
            <a routerLink="/" routerLinkActive="bg-[#EAF3FC] text-[#1769AA]" [routerLinkActiveOptions]="{ exact: true }"
               class="rounded-lg px-3 py-2 text-slate-600 transition hover:bg-slate-100 hover:text-[#1769AA]">Inicio</a>
            <a routerLink="/objetos" routerLinkActive="bg-[#EAF3FC] text-[#1769AA]"
               class="rounded-lg px-3 py-2 text-slate-600 transition hover:bg-slate-100 hover:text-[#1769AA]">Objetos</a>

            @if (keycloakService.isAuthenticated()) {
              @if (keycloakService.hasRole('ADMIN')) {
                <a routerLink="/dashboard" routerLinkActive="bg-[#EAF3FC] text-[#1769AA]"
                   class="rounded-lg px-3 py-2 text-slate-600 transition hover:bg-slate-100 hover:text-[#1769AA]">Dashboard</a>
                <a routerLink="/usuarios" routerLinkActive="bg-[#EAF3FC] text-[#1769AA]"
                   class="rounded-lg px-3 py-2 text-slate-600 transition hover:bg-slate-100 hover:text-[#1769AA]">Usuarios</a>
              }
              @if (keycloakService.hasRole('ADMIN') || keycloakService.hasRole('ESTUDIANTE')) {
                <a routerLink="/categorias" routerLinkActive="bg-[#EAF3FC] text-[#1769AA]"
                    class="rounded-lg px-3 py-2 text-slate-600 transition hover:bg-slate-100 hover:text-[#1769AA]">Categorías</a>
              }
              <a routerLink="/coincidencias" routerLinkActive="bg-[#EAF3FC] text-[#1769AA]"
                 class="rounded-lg px-3 py-2 text-slate-600 transition hover:bg-slate-100 hover:text-[#1769AA]">Coincidencias</a>
              <a routerLink="/reclamaciones" routerLinkActive="bg-[#EAF3FC] text-[#1769AA]"
                 class="rounded-lg px-3 py-2 text-slate-600 transition hover:bg-slate-100 hover:text-[#1769AA]">Reclamaciones</a>
              <a routerLink="/objetos/nuevo" routerLinkActive="bg-[#EAF3FC] text-[#1769AA]"
                 class="rounded-lg px-3 py-2 text-slate-600 transition hover:bg-slate-100 hover:text-[#1769AA]">Registrar</a>
              <div class="ml-2 flex items-center gap-3 rounded-xl border border-slate-200 bg-slate-50 px-3 py-2">
                <span class="text-xs font-semibold text-[#102B50]">{{ keycloakService.getUsername() || 'Usuario' }}</span>
                <button type="button" (click)="keycloakService.logout()"
                        class="text-xs font-semibold text-[#1769AA] transition hover:text-[#102B50]">
                  Salir
                </button>
              </div>
            } @else {
              <button type="button" (click)="keycloakService.login()"
                      class="rounded-lg bg-[#1769AA] px-4 py-2 text-white transition hover:bg-[#145C95]">
                Ingresar
              </button>
              <button type="button" (click)="keycloakService.register()"
                      class="rounded-lg border border-[#1769AA] px-4 py-2 text-[#1769AA] transition hover:bg-[#EAF3FC]">
                Registrarse
              </button>
            }
          </nav>
        </div>
      </header>

      <main class="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
        <router-outlet></router-outlet>
      </main>
    </div>
  `
})
export class PublicLayout {
  constructor(public keycloakService: KeycloakService) {}
}
