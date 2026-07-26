import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './login/login.component';
import { ForgotPasswordComponent } from './login/forgot-password/forgot-password.component';
import { AuthGuard } from './services/auth.guard';  // Importing AuthGuard for other routes that need authentication

const publicRoutes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'forgot-password', component: ForgotPasswordComponent },
  { path: 'visitor-form', loadChildren: () => import('./visitor-form/visitor-form.module').then(m => m.VisitorFormModule) },
  { path: 'home', loadChildren: () => import('./home/home.module').then(m => m.HomeModule) },
  { path: 'email-forms/:visitorId', loadChildren: () => import('./email-forms/email-forms.module').then(m => m.EmailFormsModule) },
];

const protectedRoutes: Routes = [
  {
    path: 'layout',
    loadChildren: () => import('../app/layout/layout/layout.module').then(m => m.LayoutModule),
    canActivate: [AuthGuard]
  },
];

const routes: Routes = [
  ...publicRoutes,
  ...protectedRoutes,
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: '**', redirectTo: '/login' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
