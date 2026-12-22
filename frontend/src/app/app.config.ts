import { ApplicationConfig, inject, provideAppInitializer, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptors } from '@angular/common/http';

import { routes } from './app.routes';

import { providePrimeNG } from 'primeng/config';
import { ConfirmationService, MessageService } from 'primeng/api';

import { KeycloakService } from './security/keycloak.service';
import { provideApiConfiguration } from './api/api-configuration';
import { environment } from './environments/environments';

import { authInterceptor } from './security/auth.interceptor';
import { errorInterceptor } from './security/error.interceptor';
import { loadingInterceptor } from './security/loading.interceptor';

import Aura from '@primeuix/themes/aura';
import { definePreset } from '@primeuix/themes';

const ReFindPreset = definePreset(Aura, {
  semantic: {
    primary: {
      50: '#EAF3FC',
      100: '#DCEAF8',
      200: '#BFD9F2',
      300: '#93C5FD',
      400: '#45A8E8',
      500: '#1769AA',
      600: '#145C95',
      700: '#102B50',
      800: '#0D2342',
      900: '#0A1B33',
      950: '#071326'
    }
  }
});

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideAppInitializer(() => {
      const keycloakService = inject(KeycloakService);
      return keycloakService.init();
    }),
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor, loadingInterceptor, errorInterceptor])),
    provideApiConfiguration(environment.urlBase),
    providePrimeNG({
      theme: {
        preset: ReFindPreset,
        options: {
          darkModeSelector: '.refind-dark'
        }
      }
    }),
    MessageService,
    ConfirmationService
  ]
};
