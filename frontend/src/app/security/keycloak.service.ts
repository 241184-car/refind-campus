import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';
import type { KeycloakConfig } from 'keycloak-js';

import { environment } from '../environments/environments';

@Injectable({ providedIn: 'root' })
export class KeycloakService {
  private keycloak?: Keycloak;

  /**
   * Construye el cliente de Keycloak. Se aísla en un método protegido para que
   * las pruebas puedan sustituirlo sin instanciar un cliente real.
   */
  protected createKeycloak(config: KeycloakConfig): Keycloak {
    return new Keycloak(config);
  }

  async init(): Promise<boolean> {
    this.keycloak = this.createKeycloak({
      url: environment.keycloakUrl,
      realm: environment.keycloakRealm,
      clientId: environment.keycloakClientId
    });

    return this.keycloak.init({
      onLoad: 'check-sso',
      pkceMethod: 'S256',
      checkLoginIframe: false
    });
  }

  login(redirectUri?: string): Promise<void> {
    return this.keycloak?.login({ redirectUri: redirectUri ?? window.location.origin }) ?? Promise.resolve();
  }

  register(redirectUri?: string): Promise<void> {
    return this.keycloak?.register({ redirectUri: redirectUri ?? window.location.origin }) ?? Promise.resolve();
  }

  logout(redirectUri?: string): Promise<void> {
    return this.keycloak?.logout({ redirectUri: redirectUri ?? window.location.origin }) ?? Promise.resolve();
  }

  getToken(): string | undefined {
    const session = this.keycloak;
    if (!session?.authenticated || !session.token || session.isTokenExpired(0)) {
      return undefined;
    }
    return session.token;
  }

  async updateToken(minValidity = 30): Promise<boolean> {
    if (!this.keycloak) {
      return false;
    }

    try {
      return await this.keycloak.updateToken(minValidity);
    } catch {
      return false;
    }
  }

  isAuthenticated(): boolean {
    return this.keycloak?.authenticated ?? false;
  }

  getSubject(): string | undefined {
    return this.keycloak?.subject ?? (this.keycloak?.tokenParsed?.['sub'] as string | undefined);
  }

  getUsername(): string | undefined {
    return this.keycloak?.tokenParsed?.['preferred_username'] as string | undefined;
  }

  getRoles(): string[] {
    return this.keycloak?.realmAccess?.roles ?? [];
  }

  hasRole(role: string): boolean {
    return this.keycloak?.hasRealmRole(role) ?? false;
  }
}
