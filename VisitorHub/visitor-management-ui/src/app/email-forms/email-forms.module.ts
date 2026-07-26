import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { EmailFormsRoutingModule } from './email-forms-routing.module';
import { EmailFormsComponent } from './email-forms.component';
import { LoaderModule } from '../common-component/loader/loader.module';


@NgModule({
  declarations: [
    EmailFormsComponent
  ],
  imports: [
    CommonModule,
    EmailFormsRoutingModule,
    LoaderModule
  ]
})
export class EmailFormsModule { }
