import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AuthService } from '../services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {

  loginForm: FormGroup;
  errorMessage: string = '';

  constructor(private fb: FormBuilder, private authService: AuthService, private router: Router) {
    this.loginForm = this.fb.group({
      username: ['', Validators.required],
      password: ['', Validators.required]
    });
  }

  ngOnInit(): void {
  }

  // login(): void {
  //   console.log("Username:", this.username);
  //   console.log("Password:", this.password);
  //   this.authService.login(this.username, this.password).subscribe(
  //     (response: any) => {
  //       const token = response.token;
  //       this.authService.storeToken(token);

  //       const decodedToken: any = this.authService.decodeToken(token);
  //       const role = decodedToken.role;

  //       if (role === 'ROLE_ADMIN') {
  //         this.router.navigate(['/admin-dashboard']);
  //       } else if (role === 'ROLE_USER') {
  //         this.router.navigate(['/user-dashboard']);
  //       } else {
  //         this.router.navigate(['/access-denied']);
  //       }
  //     },
  //     (error: any) => {
  //       console.log("Error: {}", error);
  //       this.errorMessage = 'Invalid username or password';
  //     }
  //   );
  // }

  login(): void {
    console.log("Username:", this.loginForm.value.username);
    console.log("Password:", this.loginForm.value.password);
    if (this.loginForm.invalid) {
      this.errorMessage = 'Please fill out all required fields.';
      return;
    }

    const { username, password } = this.loginForm.value;
    // this.router.navigate(['layout']);

    // this.authService.login(username, password).subscribe(
    //   (response: any) => {
    //     const token = response.token;
    //     this.authService.storeToken(token);

    //     const decodedToken: any = this.authService.decodeToken(token);
    //     const role = decodedToken.role;

    //     // if (role === 'ROLE_ADMIN') {
    //     //   this.router.navigate(['adminDashboard']);
    //     // } else if (role === 'ROLE_USER') {
    //     //   this.router.navigate(['/user-dashboard']);
    //     // } else {
    //     //   this.router.navigate(['/access-denied']);
    //     // }
    //   },
    //   (error: any) => {
    //     this.errorMessage = 'Invalid username or password';
    //   }
    // );

    this.authService.login(username, password).subscribe(
      (response: any) => {
        const token = response.accessToken;
        this.authService.storeToken(token);

        const decodedToken: any = this.authService.decodeToken(token);
        const role = decodedToken.role;
        this.router.navigate(['layout']);
      },
      (error: any) => {
        this.errorMessage = 'Invalid username or password';
      }
    );
  }

}
