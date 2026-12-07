import { inject, Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private keycloak = inject(Keycloak);

  get username(): string {
    return (this.keycloak.tokenParsed?.['preferred_username'] as string) ?? '';
  }

  get roles(): string[] {
    return this.keycloak.realmAccess?.roles ?? [];
  }

  get isAdmin(): boolean {
    return this.roles.includes('ADMIN');
  }

  get token(): string | undefined {
    return this.keycloak.token;
  }

  async freshToken(): Promise<string | undefined> {
    await this.keycloak.updateToken(30);
    return this.keycloak.token;
  }

  logout(): void {
    this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
