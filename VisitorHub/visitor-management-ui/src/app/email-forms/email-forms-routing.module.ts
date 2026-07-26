import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { EmailFormsComponent } from './email-forms.component';

const routes: Routes = [
  {
    path: '',
    component: EmailFormsComponent
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class EmailFormsRoutingModule { }
