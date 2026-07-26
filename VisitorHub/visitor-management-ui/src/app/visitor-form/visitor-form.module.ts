import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { VisitorFormRoutingModule } from './visitor-form-routing.module';
import { VisitorFormComponent } from './visitor-form.component';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { LoaderModule } from '../common-component/loader/loader.module';


@NgModule({
  declarations: [
    VisitorFormComponent,
  ],
  imports: [
    CommonModule,
    VisitorFormRoutingModule,
    ReactiveFormsModule,
    FormsModule,
    LoaderModule
  ]
})
export class VisitorFormModule { }
