import { Routes } from '@angular/router';
import { Accounts } from './accounts/accounts';
import { BotUi } from './bot-ui/bot-ui';
import { roleGuard } from './guards/role-guard';
import { Unauthorized } from './unauthorized/unauthorized';

export const routes: Routes = [
  {
    path: 'accounts',
    component: Accounts,
    canActivate: [roleGuard],
    data: { role: 'CLIENT' }
  },
  {
    path: 'bot',
    component: BotUi,
    canActivate: [roleGuard],
    data: { role: 'CLIENT' }
  },
  {
    path: 'unauthorized',
    component: Unauthorized
  }
];
