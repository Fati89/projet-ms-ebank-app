
import { HttpInterceptorFn } from '@angular/common/http';
import { from, switchMap } from 'rxjs';
import { keycloak } from '../keycloak.config';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  return from(keycloak.updateToken(30)).pipe(
    switchMap(() => {

      const token = keycloak.token;

      console.log("KEYCLOAK TOKEN :", token ? "Présent" : "Absent");

      if (!token) {
        return next(req);
      }

      console.log("Envoi de la requête avec JWT :", req.url);

      const authReq = req.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      });

      return next(authReq);
    })
  );
};
