import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { ForgotPasswordService } from 'src/app/services/forgot-password.service';

@Component({
  selector: 'app-new-password',
  templateUrl: './new-password.component.html',
  styleUrls: ['./new-password.component.css']
})
export class NewPasswordComponent implements OnInit {

  email: string = '';
  password: string = '';
  confirmPassword: string = '';

  constructor(private router: Router, private forgotPasswordService: ForgotPasswordService) { }

  ngOnInit(): void {
    // Safely get the email from navigation state
    const navigation = this.router.getCurrentNavigation();
    if (navigation?.extras.state?.['email']) {
      this.email = navigation.extras.state['email'];
    } else {
      alert('Email not found');
      this.router.navigate(['/login']);
    }
  }

  // Check if the passwords are valid and match
  formValid(): boolean {
    // Ensure the expression results in a boolean value
    return !!(this.password && this.confirmPassword && this.password === this.confirmPassword);
  }



  onSubmit(): void {
    if (this.formValid()) {
      // Call the service to update the password
      this.forgotPasswordService.updatePassword(this.email, this.password).subscribe(
        (response) => {
          alert('Password updated successfully');
          this.router.navigate(['/login']); // Redirect to login page after successful password reset
        },
        (error) => {
          alert('Error updating password. Please try again.');
        }
      );
    } else {
      alert('Passwords do not match or invalid input.');
    }
  }
}
