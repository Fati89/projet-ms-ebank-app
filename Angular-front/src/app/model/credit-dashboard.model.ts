export interface CreditDashboard {
  pendingCount: number;
  acceptedCount: number;
  rejectedCount: number;
  averageDecisionDelayHours: number | null;
}
