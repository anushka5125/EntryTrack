import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
// import { LeftbarComponent } from './common-component/leftbar/leftbar.component';
// import { HeaderComponent } from './common-component/header/header.component';
import { FooterComponent } from './common-component/footer/footer.component';
import { DashboardComponent } from './layout/dashboard/dashboard.component';
import { ReportComponent } from './layout/report/report.component';
import { LoginComponent } from './login/login.component';
import { HTTP_INTERCEPTORS, HttpClientModule } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { AuthInterceptor } from './services/auth.interceptor';
import { NgxPaginationModule } from 'ngx-pagination';
import { DatePipe } from '@angular/common';
import { ConfirmationMessageComponent } from './shared/confirmation-message/confirmation-message.component';
import { LoginRoutingModule } from './login/login-routing.module';
import { OtpRoutingModule } from './login/otp/otp-routing.module';
import { NewPasswordRoutingModule } from './login/new-password/new-password-routing.module';
import { LoginModule } from './login/login.module';
import { MatNativeDateModule } from '@angular/material/core';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatInputModule } from '@angular/material/input';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatDatepickerToggle } from '@angular/material/datepicker';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations'; // Import animations module
import { ToastrModule } from 'ngx-toastr';
import { LoaderModule } from './common-component/loader/loader.module';

@NgModule({
  declarations: [
    AppComponent,
    // LeftbarComponent,
    // HeaderComponent,
    FooterComponent,
    DashboardComponent,
    ReportComponent,

    // LoginComponent,
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    HttpClientModule,
    ReactiveFormsModule,
    FormsModule,
    // LoginModule,
    NgxPaginationModule,
    BrowserAnimationsModule,
    ToastrModule.forRoot(),
    MatNativeDateModule,
    MatDatepickerModule,
    MatInputModule,
    MatFormFieldModule,
    LoaderModule
    // LoginRoutingModule,
    // OtpRoutingModule,
    // NewPasswordRoutingModule,
  ],
  providers: [{ provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true }, DatePipe],
  bootstrap: [AppComponent]
})
export class AppModule { }
