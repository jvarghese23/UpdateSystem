
// src/app/app.routes.ts
import { Routes } from '@angular/router';
import { Home } from './views/home_view/home/home';
import { RuleListComponent } from './views/rule_view/rule-list/rule-list';
import { SoftwareversionList } from './views/softwareversion_view/softwareversion-list/softwareversion-list';
import { ModelList } from './views/model_view/model-list/model-list';


export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'home', component: Home },
  { path: 'rules', component: RuleListComponent },
  { path: 'softwareversions', component: SoftwareversionList },
  { path: 'models', component: ModelList },
  { path: '**', redirectTo: 'home' }
];

