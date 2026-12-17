
export type CreditStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED';

export interface Credit {
  id: number;
  reference: string;
  customerId: number;
  amount: number;
  duration: number;
  status: CreditStatus;
  decisionReason?: string;
  createdAt: string;
  decisionAt?: string;
}

export interface CreditRequest {
  amount: number;
  duration: number;
}

export interface CreditDecision {
  status: 'ACCEPTED' | 'REJECTED';
  decisionReason: string;
}
