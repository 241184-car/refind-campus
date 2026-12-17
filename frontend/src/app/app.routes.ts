import { Routes } from '@angular/router';

import { authGuard } from './security/auth.guard';
import { objetoEdicionGuard } from './security/objeto-edicion.guard';
import { roleGuard } from './security/role.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () => import('./layout/public-layout/public-layout').then(m => m.PublicLayout),
    children: [
      {
        path: '',
        pathMatch: 'full',
        loadComponent: () => import('./page/home/home').then(m => m.Home)
      },
      {
        path: 'dashboard',
        canActivate: [authGuard, roleGuard('ADMIN')],
        loadComponent: () => import('./page/dashboard/dashboard').then(m => m.Dashboard)
      },
      {
        path: 'objetos',
        loadComponent: () => import('./page/objeto/objeto-list/objeto-list').then(m => m.ObjetoList)
      },
      {
        path: 'objetos/nuevo',
        canActivate: [authGuard],
        loadComponent: () => import('./page/objeto/objeto-form/objeto-form').then(m => m.ObjetoForm)
      },
      {
        path: 'objetos/:id/editar',
        canActivate: [authGuard, objetoEdicionGuard],
        loadComponent: () => import('./page/objeto/objeto-form/objeto-form').then(m => m.ObjetoForm)
      },
      {
        path: 'objetos/:id',
        loadComponent: () => import('./page/objeto/objeto-detail/objeto-detail').then(m => m.ObjetoDetail)
      },
      {
        path: 'categorias',
        canActivate: [authGuard, roleGuard('ADMIN', 'ESTUDIANTE')],
        loadComponent: () => import('./page/categoria/categoria-list/categoria-list').then(m => m.CategoriaList)
      },
      {
        path: 'usuarios',
        canActivate: [authGuard, roleGuard('ADMIN')],
        loadComponent: () => import('./page/usuario/usuario-list/usuario-list').then(m => m.UsuarioList)
      },
      {
        path: 'perfil/:id',
        canActivate: [authGuard],
        loadComponent: () => import('./page/usuario/usuario-perfil/usuario-perfil').then(m => m.UsuarioPerfil)
      },
      {
        path: 'coincidencias',
        canActivate: [authGuard],
        loadComponent: () => import('./page/coincidencia/coincidencia-list/coincidencia-list').then(m => m.CoincidenciaList)
      },
      {
        path: 'reclamaciones',
        canActivate: [authGuard],
        loadComponent: () => import('./page/reclamacion/reclamacion-list/reclamacion-list').then(m => m.ReclamacionList)
      },
      {
        path: 'reclamaciones/:id',
        canActivate: [authGuard],
        loadComponent: () => import('./page/reclamacion/reclamacion-detail/reclamacion-detail').then(m => m.ReclamacionDetail)
      },
      {
        path: '**',
        redirectTo: ''
      }
    ]
  }
];
