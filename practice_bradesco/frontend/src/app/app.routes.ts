import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: 'practice',
    loadComponent: () =>
      import('./practice/trades-page/trades-page').then((m) => m.TradesPageComponent),
  },
];
