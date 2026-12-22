import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface TelegramLinkCode {
  code: string;
}

@Injectable({
  providedIn: 'root'
})
export class TelegramLinkService {
  private readonly http = inject(HttpClient);
  private readonly api =
    'http://localhost:9999/CUSTOMER-SERVICE/customers/telegram';

  generateCode(): Observable<TelegramLinkCode> {
    return this.http.post<TelegramLinkCode>(
      `${this.api}/generate-code`,
      {}
    );
  }
}
