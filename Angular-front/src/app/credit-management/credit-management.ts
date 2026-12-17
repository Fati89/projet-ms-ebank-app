
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CreditService } from '../services/credit';
import { Credit } from '../model/credit.model';

@Component({
  selector: 'app-credit-management',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './credit-management.html',
  styleUrl: './credit-management.css'
})
export class CreditManagement implements OnInit {

  private creditService = inject(CreditService);

  credits: Credit[] = [];
  selectedCredit: Credit | null = null;

  decisionReason = '';
  decisionStatus: 'ACCEPTED' | 'REJECTED' = 'ACCEPTED';

  message = '';
  error = '';

  ngOnInit(): void {
    this.loadCredits();
  }

  loadCredits(): void {
    this.creditService.getAllCredits().subscribe({
      next: data => this.credits = data,
      error: () => this.error = 'Impossible de charger les demandes.'
    });
  }

  selectCredit(credit: Credit): void {
    this.selectedCredit = credit;
    this.decisionReason = '';
    this.decisionStatus = 'ACCEPTED';
    this.message = '';
    this.error = '';
  }

  submitDecision(): void {
    if (!this.selectedCredit || !this.decisionReason.trim()) {
      this.error = 'Veuillez renseigner le motif de décision.';
      return;
    }

    this.creditService.makeDecision(
      this.selectedCredit.reference,
      {
        status: this.decisionStatus,
        decisionReason: this.decisionReason
      }
    ).subscribe({
      next: () => {
        this.message = 'Décision enregistrée avec succès.';
        this.selectedCredit = null;
        this.loadCredits();
      },
      error: () => this.error = 'Erreur lors de l’enregistrement de la décision.'
    });
  }
}
