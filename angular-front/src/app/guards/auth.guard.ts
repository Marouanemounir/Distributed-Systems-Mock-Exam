import { ActivatedRouteSnapshot, CanActivateFn, RouterStateSnapshot, UrlTree } from '@angular/router';
import { AuthGuardData, createAuthGuard } from 'keycloak-angular';

/** Exige une session Keycloak et, si la route le precise, un des roles de data.roles. */
const isAccessAllowed = async (route: ActivatedRouteSnapshot, _: RouterStateSnapshot,
                               authData: AuthGuardData): Promise<boolean | UrlTree> => {
  const { authenticated, grantedRoles, keycloak } = authData;
  if (!authenticated) {
    await keycloak.login({ redirectUri: window.location.href });
    return false;
  }
  const required = route.data['roles'] as string[] | undefined;
  if (!required || required.length === 0) return true;
  return required.some(role => grantedRoles.realmRoles.includes(role));
};

export const authGuard = createAuthGuard<CanActivateFn>(isAccessAllowed);
