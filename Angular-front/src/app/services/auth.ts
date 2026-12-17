import { Injectable } from '@angular/core';
import { keycloak } from '../keycloak.config';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  isLoggedIn(): boolean {
    return keycloak.authenticated ?? false;
  }

  getUsername(): string {
    return keycloak.tokenParsed?.["preferred_username"] ?? '';
  }

  getRoles(): string[] {
    return keycloak.tokenParsed?.realm_access?.roles ?? [];
  }

  hasRole(role: string): boolean {
    return this.getRoles().includes(role);
  }

  isClient(): boolean {
    return this.hasRole('CLIENT');
  }

  isConseiller(): boolean {
    return this.hasRole('CONSEILLER');
  }

  logout(): void {
    keycloak.logout({
      redirectUri: window.location.origin
    });
  }
}
