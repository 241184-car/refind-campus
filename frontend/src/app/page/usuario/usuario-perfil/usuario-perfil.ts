import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { MessageService } from 'primeng/api';

import { Usuario, UsuarioPerfilUpdateRequest } from '../../../models/usuario.model';
import { UsuarioFacade } from '../../../facade/usuario.facade';
import { KeycloakService } from '../../../security/keycloak.service';

@Component({
  selector: 'app-usuario-perfil',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './usuario-perfil.html',
  styleUrl: './usuario-perfil.css'
})
export class UsuarioPerfil implements OnInit {
  usuario: Usuario | null = null;
  loading = false;
  saving = false;
  error: string | null = null;

  form!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private usuarioFacade: UsuarioFacade,
    private keycloakService: KeycloakService,
    private messageService: MessageService
  ) {
    this.form = this.fb.group({
      nombre: ['', Validators.required],
      apellido: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      telefono: ['']
    });
  }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loading = true;
    this.usuarioFacade.getMe().subscribe({
      next: (me) => {
        if (me.id === id) {
          this.aplicar(me);
          return;
        }
        if (!this.keycloakService.hasRole('ADMIN')) {
          void this.router.navigate(['/perfil', me.id]);
          this.aplicar(me);
          return;
        }
        this.usuarioFacade.getById(id).subscribe({
          next: (data) => this.aplicar(data),
          error: () => {
            this.error = 'No se pudo cargar el perfil.';
            this.loading = false;
          }
        });
      },
      error: () => {
        this.error = 'No se pudo cargar el perfil.';
        this.loading = false;
      }
    });
  }

  private aplicar(data: Usuario): void {
    this.usuario = data;
    this.form.patchValue({
      nombre: data.nombre,
      apellido: data.apellido,
      email: data.email,
      telefono: data.telefono || ''
    });
    this.loading = false;
    this.error = null;
  }

  guardar(): void {
    if (!this.usuario || this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving = true;
    const value = this.form.getRawValue();
    const request: UsuarioPerfilUpdateRequest = {
      nombre: value.nombre!,
      apellido: value.apellido!,
      email: value.email!,
      telefono: value.telefono || null
    };
    this.usuarioFacade.updateProfile(this.usuario.id, request).subscribe({
      next: (data: Usuario) => {
        this.usuario = data;
        this.saving = false;
        this.messageService.add({ severity: 'success', summary: 'Actualizado', detail: 'Perfil actualizado.' });
      },
      error: () => {
        this.saving = false;
        this.error = 'No se pudo actualizar el perfil.';
      }
    });
  }
}
