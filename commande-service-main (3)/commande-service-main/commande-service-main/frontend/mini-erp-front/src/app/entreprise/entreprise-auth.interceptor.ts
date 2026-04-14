import { HttpEvent, HttpHandlerFn, HttpRequest } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export function entrepriseAuthInterceptor(
  req: HttpRequest<unknown>, 
  next: HttpHandlerFn
): Observable<HttpEvent<unknown>> {

  // Match ANY request going to the entreprise service base URL
  const entrepriseBaseUrl = environment.api.entreprise; // 'http://localhost:8082/api/entreprises'
  
  if (!req.url.startsWith(entrepriseBaseUrl)) {
    return next(req);
  }

  const token = localStorage.getItem('token');
  if (!token) {
    console.warn('No token found for entreprise request:', req.url);
    return next(req);
  }

  console.log('Attaching token for:', req.method, req.url); // ← debug line

  return next(
    req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`,
      },
    })
  );
}