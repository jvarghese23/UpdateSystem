import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideRouter ,withHashLocation} from '@angular/router';
// WICHTIG: Diese Importe für HTTP müssen da sein
import { provideHttpClient, withInterceptorsFromDi, withFetch } from '@angular/common/http';

import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),

    // BASE_PATH vorerst auskommentiert, bis der API-Client generiert/importiert ist:
    // { provide: BASE_PATH, useValue: 'http://localhost:8080' },

    // Hier war der Syntaxfehler (Klammerung korrigiert):
    provideHttpClient(withInterceptorsFromDi(), withFetch())
  ],
};
