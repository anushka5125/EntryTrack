import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from 'src/app/services/auth.service';
import { ForgotPasswordService } from 'src/app/services/forgot-password.service';

@Component({
  selector: 'app-otp',
  templateUrl: './otp.component.html',
  styleUrls: ['./otp.component.css']
})
export class OtpComponent implements OnInit {

  otpCode: string[] = ['', '', '', '']; // Array to bind the OTP input fields
  timeLeft: number = 300; // Timer in seconds
  timer: any;
  isOtpExpired: boolean = false;
  email: string = '';
  otpSent = false;

  constructor(private router: Router, private forgotPasswordService: ForgotPasswordService) { }

  ngOnInit(): void {
    this.email = localStorage.getItem('email') || ''; // Ensure email is set
    if (!this.email) {
      this.router.navigate(['/login']); // Navigate to login if email is not found
      return;
    }

    // Start the timer when OTP page loads
    this.startTimer();
  }

  ngOnDestroy(): void {
    // Clear timer if component is destroyed
    if (this.timer) {
      clearInterval(this.timer);
    }
  }

  startTimer() {
    this.timer = setInterval(() => {
      if (this.timeLeft > 0) {
        this.timeLeft--;
      } else {
        this.isOtpExpired = true;
        clearInterval(this.timer);
      }
    }, 1000);
  }

  onSubmit(): void {
    const otp = this.otpCode.join('');
    if (otp.length === 4) {
      // Call the ForgotPasswordService to validate OTP
      this.forgotPasswordService.verifyOtp(this.email, otp).subscribe(
        (response) => {
          if (response.success) {
            // OTP is valid, route to New Password component
            this.router.navigate(['/new-password', { email: this.email }]);

            // Clear the email from localStorage once OTP is verified
            localStorage.removeItem('email');
          } else {
            alert('Invalid OTP. Please try again.');
          }
        },
        (error) => {
          alert('Error verifying OTP. Please try again.');
        }
      );
    } else {
      alert('OTP should be 4 digits long.');
    }
  }

  resendOtp(): void {
    // Resend OTP logic if the OTP expired
    if (this.isOtpExpired) {
      this.isOtpExpired = false;
      this.timeLeft = 300; // Reset timer for 5 more minutes
      this.forgotPasswordService.sendOtp(this.email).subscribe(response => {
        if (response.success) {
          this.otpSent = true; // Show OTP form
          alert('OTP has been resent.');
        } else {
          alert('Error sending OTP');
        }
      });
      this.startTimer();
    }
  }
}
