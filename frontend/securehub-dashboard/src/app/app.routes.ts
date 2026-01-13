import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './auth/login/login.component';
import { UserListComponent } from './dashboard/users/user-list/user-list.component';
import { UserFormComponent } from './dashboard/users/user-form/user-form.component';
import { ProductListComponent } from './dashboard/products/product-list/product-list.component';
import { ProductFormComponent } from './dashboard/products/product-form/product-form.component';
import { EmailValidationDemoComponent } from './dashboard/email-validation-demo/email-validation-demo.component';
import { AuthGuard } from './auth/guards/auth.guard';
import { DashboardComponent } from './dashboard/dashboard/dashboard.component';

export const routes: Routes = [
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  {
    path: 'dashboard',
    component: DashboardComponent,
    canActivate: [AuthGuard],
    children: [
      {
        path: 'users',
        component: UserListComponent,
        canActivate: [AuthGuard]
      },
      {
        path: 'users/new',
        component: UserFormComponent,
        canActivate: [AuthGuard]
      },
      {
        path: 'users/:id',
        component: UserFormComponent,
        canActivate: [AuthGuard]
      },
      {
        path: 'products',
        component: ProductListComponent,
        canActivate: [AuthGuard]
      },
      {
        path: 'products/new',
        component: ProductFormComponent,
        canActivate: [AuthGuard]
      },
      {
        path: 'products/:id',
        component: ProductFormComponent,
        canActivate: [AuthGuard]
      },
      {
        path: 'email-validation-demo',
        component: EmailValidationDemoComponent,
        canActivate: [AuthGuard]
      },

    ]
  },
  { path: '**', redirectTo: '/login' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
