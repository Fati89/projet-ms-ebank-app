
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CreditService } from '../services/credit';
import { Credit } from '../model/credit.model';
import { TelegramLinkService } from '../services/telegram-link';

@Component({
  selector: 'app-credits',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './credits.html',
  styleUrl: './credits.css'
})
export class Credits implements OnInit {

  private creditService = inject(CreditService);
  private telegramLinkService = inject(TelegramLinkService);

  telegramLinkCode: string | null = null;
  telegramLinkError = '';

  generateTelegramLinkCode(): void {
    this.telegramLinkCode = null;
    this.telegramLinkError = '';

    this.telegramLinkService.generateCode().subscribe({
      next: response => this.telegramLinkCode = response.code,
      error: () => {
        this.telegramLinkError = 'Impossible de générer le code Telegram.';
      }
    });
  }

  amount: number | null = null;
  duration: number | null = null;

  credits: Credit[] = [];
  message = '';
  error = '';

  ngOnInit(): void {
    this.loadCredits();
  }

  loadCredits(): void {
    this.creditService.getMyCredits().subscribe({
      next: data => this.credits = data,
      error: () => this.error = 'Impossible de charger vos demandes.'
    });
  }

  submitCredit(): void {
    this.message = '';
    this.error = '';

    if (!this.amount || this.amount <= 0 ||
      !this.duration || this.duration <= 0) {
      this.error = 'Veuillez saisir un montant et une durée valides.';
      return;
    }

    this.creditService.addCredit({
      amount: this.amount,
      duration: this.duration
    }).subscribe({
      next: credit => {
        this.message = `Demande enregistrée. Référence : ${credit.reference}`;
        this.amount = null;
        this.duration = null;
        this.loadCredits();
      },
      error: () => {
        this.error = 'Une erreur est survenue lors du dépôt.';
      }
    });
  }
}
