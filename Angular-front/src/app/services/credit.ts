
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import {
  Credit,
  CreditRequest,
  CreditDecision
} from '../model/credit.model';

// import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class CreditService {

  private http = inject(HttpClient);

  private api = `http://localhost:9999/CREDIT-SERVICE/credits`;

  // Déposer une demande
  addCredit(data: CreditRequest): Observable<Credit> {
    return this.http.post<Credit>(`${this.api}/add`, data);
  }

  // Consulter ses propres demandes
  getMyCredits(): Observable<Credit[]> {
    return this.http.get<Credit[]>(`${this.api}/my-credits`);
  }

  // Consulter toutes les demandes (conseiller)
  getAllCredits(): Observable<Credit[]> {
    return this.http.get<Credit[]>(this.api);
  }

  // Consulter une demande par référence
  getCreditByReference(reference: string): Observable<Credit> {
    return this.http.get<Credit>(`${this.api}/${reference}`);
  }

  // Accepter ou refuser une demande
  makeDecision(
    reference: string,
    data: CreditDecision
  ): Observable<Credit> {
    return this.http.put<Credit>(
      `${this.api}/${reference}/decision`,
      data
    );
  }
}
