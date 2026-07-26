import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AppConfig } from '../app-config';

@Injectable({
  providedIn: 'root'
})
export class ForgotPasswordService {
  private otpServiceUrl = AppConfig.apiUrl + '/auth';

  constructor(private http: HttpClient) { }

  // Send OTP to the provided email
  sendOtp(email: string): Observable<any> {
    const finalApiUrl = this.otpServiceUrl + '/generate';
    return this.http.post<any>(finalApiUrl, { email });
  }

  // Verify OTP
  verifyOtp(email: string, otp: string): Observable<any> {
    const finalApiUrl = this.otpServiceUrl + '/verify';
    return this.http.post<any>(finalApiUrl, { email, otp });
  }

  updatePassword(email: string, password: string): Observable<any> {
    const apiUrl = `${this.otpServiceUrl}/reset-password`; // Ensure this URL matches the backend endpoint
    return this.http.post<any>(apiUrl, { email, password });
  }

}
