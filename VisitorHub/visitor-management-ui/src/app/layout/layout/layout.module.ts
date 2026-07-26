import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { LayoutRoutingModule } from './layout-routing.module';
import { LayoutComponent } from './layout.component';
import { LeftbarComponent } from 'src/app/common-component/leftbar/leftbar.component';
import { HeaderModule } from 'src/app/common-component/header/header.module';


@NgModule({
  declarations: [
    LayoutComponent,
    LeftbarComponent
  ],
  imports: [
    CommonModule,
    LayoutRoutingModule,
    HeaderModule

  ]
})
export class LayoutModule { }
