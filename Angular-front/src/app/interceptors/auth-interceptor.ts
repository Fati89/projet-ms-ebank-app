import { HttpInterceptorFn } from '@angular/common/http';
import { keycloak } from '../keycloak.config';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const token = keycloak.token;

  if (token) {
    const authReq = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });

    return next(authReq);
  }

  return next(req);
};
