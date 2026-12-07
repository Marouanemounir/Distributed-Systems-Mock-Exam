import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { OrderStats } from '../models/models';
import { AuthService } from './auth.service';

@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private auth = inject(AuthService);

  /**
   * Flux SSE de analytics-service. EventSource ne sait pas envoyer d'en-tete Authorization :
   * le token est passe dans l'URL (parametre access_token accepte par le service).
   */
  stream(): Observable<OrderStats> {
    return new Observable<OrderStats>(subscriber => {
      let source: EventSource | undefined;
      let closed = false;
      const open = async () => {
        const token = await this.auth.freshToken();
        if (closed) return;
        source = new EventSource(`${environment.gatewayUrl}/ANALYTICS-SERVICE/analytics/stream?access_token=${token}`);
        source.onmessage = ev => subscriber.next(JSON.parse(ev.data));
        source.onerror = () => {   // token expire ou service redemarre : on se reconnecte
          source?.close();
          if (!closed) setTimeout(open, 2000);
        };
      };
      open();
      return () => { closed = true; source?.close(); };
    });
  }
}
