import { Routes } from '@angular/router';
import { Accounts } from './accounts/accounts';
import { BotUi } from './bot-ui/bot-ui';
import { roleGuard } from './guards/role-guard';
import { Unauthorized } from './unauthorized/unauthorized';
import { Credits } from './credits/credits';
import { CreditManagement } from './credit-management/credit-management';
import { CreditDashboardPage } from './credit-dashboard/credit-dashboard';
import {NotificationListComponent} from './notifications/components/notification-list/notification-list';

export const routes: Routes = [
  {
    path: 'accounts',
    component: Accounts,
    canActivate: [roleGuard],
    data: { role: 'CONSEILLER' }
  },
  {
    path: 'bot',
    component: BotUi,
    canActivate: [roleGuard],
    data: { role: 'CONSEILLER' }
  },
  {
    path: 'unauthorized',
    component: Unauthorized
  },
  {
    path: 'credits',
    component: Credits,
    canActivate: [roleGuard],
    data: { role: 'CLIENT' }
  },
  {
    path: 'credit-management',
    component: CreditManagement,
    canActivate: [roleGuard],
    data: { role: 'CONSEILLER' }
  },
  {
    path: 'credit-dashboard',
    component: CreditDashboardPage,
    canActivate: [roleGuard],
    data: { role: 'CONSEILLER' }
  },
  {path: 'notifications', component: NotificationListComponent ,canActivate: [roleGuard],
    data: { role: 'CLIENT' }},
];
