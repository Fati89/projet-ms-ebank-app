import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CreditDashboard } from '../model/credit-dashboard.model';
import { CreditService } from '../services/credit';

@Component({
  selector: 'app-credit-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './credit-dashboard.html'
})
export class CreditDashboardPage implements OnInit {
  private readonly creditService = inject(CreditService);

  fromDate = '';
  toDate = '';
  dashboard: CreditDashboard | null = null;
  loading = false;
  error = '';

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.error = '';

    if (this.fromDate && this.toDate && this.fromDate > this.toDate) {
      this.error = 'La date de début doit précéder la date de fin.';
      return;
    }

    this.loading = true;
    this.dashboard = null;

    this.creditService
      .getDashboard(this.fromDate || undefined, this.toDate || undefined)
      .subscribe({
        next: data => {
          this.dashboard = data;
          this.loading = false;
        },
        error: () => {
          this.error = 'Impossible de charger le tableau de bord.';
          this.loading = false;
        }
      });
  }

  clearFilters(): void {
    this.fromDate = '';
    this.toDate = '';
    this.loadDashboard();
  }
}
