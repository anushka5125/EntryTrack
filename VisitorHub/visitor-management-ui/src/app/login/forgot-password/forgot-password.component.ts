import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { ForgotPasswordService } from 'src/app/services/forgot-password.service';

@Component({
  selector: 'app-forgot-password',
  templateUrl: './forgot-password.component.html',
  styleUrls: ['./forgot-password.component.css']
})
export class ForgotPasswordComponent implements OnInit {
  forgotPasswordForm: FormGroup;
  otpSent = false;

  constructor(private fb: FormBuilder, private forgotPasswordService: ForgotPasswordService, private router: Router) {
    this.forgotPasswordForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]]
    });
  }

  ngOnInit(): void {
  }

  get email() {
    return this.forgotPasswordForm.get('email');
  }

  onSubmit() {
    if (this.forgotPasswordForm.valid) {
      const email = this.forgotPasswordForm.value.email;
      console.log('Email submitted:', email);
      this.forgotPasswordService.sendOtp(email).subscribe(response => {
        if (response.success) {
          this.otpSent = true; // Show OTP form
          this.router.navigate(['/otp']);
        } else {
          alert('Error sending OTP');
        }
      });
      // this.router.navigate(['/otp']);
    }
  }

}
