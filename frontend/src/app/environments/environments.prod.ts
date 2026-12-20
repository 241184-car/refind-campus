type RuntimeConfig = {
  urlBase?: string;
  keycloakUrl?: string;
  keycloakRealm?: string;
  keycloakClientId?: string;
};

declare global {
  interface Window {
    __REFIND_CONFIG__?: RuntimeConfig;
  }
}

const runtime = typeof window !== 'undefined' ? window.__REFIND_CONFIG__ : undefined;
const origin = typeof window !== 'undefined' ? window.location.origin : '';

/**
 * Configuracion de produccion. No contiene localhost: por defecto la API y
 * Keycloak se sirven bajo el mismo origen (`/api` y `/auth`) detras de un
 * reverse proxy. El despliegue puede inyectar `window.__REFIND_CONFIG__` en
 * `index.html` (o un `config.js` previo al bundle) para apuntar a otros dominios.
 */
export const environment = {
  production: true,
  urlBase: runtime?.urlBase ?? '',
  keycloakUrl: runtime?.keycloakUrl ?? `${origin}/auth`,
  keycloakRealm: runtime?.keycloakRealm ?? 'refind-campus',
  keycloakClientId: runtime?.keycloakClientId ?? 'refind-frontend'
};
