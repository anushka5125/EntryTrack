import { Component, HostListener, OnInit } from '@angular/core';
import { AuthService } from './services/auth.service';
import { NavigationStart, Router, Event } from '@angular/router';
import { filter } from 'rxjs';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit {
  title = 'visitor';
  isAdmin: boolean = false;
  isLoggedIn: boolean = false;

  constructor(private authService: AuthService, private router: Router) { }

  ngOnInit(): void {
    // // Listen for route changes, filtering only NavigationStart events
    // this.router.events.pipe(
    //   filter((event: Event) => event instanceof NavigationStart) // Filter only NavigationStart events
    // ).subscribe((event: Event) => {
    //   const navEvent = event as NavigationStart;
    //   const publicRoutes = ['/visitor-form', '/login']; // Add login route as public

    //   // Check if the user is authenticated and if the route is not public (i.e., login or visitor-form)
    //   if (!this.authService.isAuthenticated() && !publicRoutes.includes(navEvent.url)) {
    //     this.router.navigate(['/login']); // Redirect to login if not authenticated and not on a public route
    //   }
    // });
    this.router.events.pipe(
      filter((event: Event) => event instanceof NavigationStart) // Filter only NavigationStart events
    ).subscribe((event: Event) => {
      const navEvent = event as NavigationStart;
      const publicRoutes = ['/visitor-form', '/login', '/forgot-password', '/home']; // Add static public routes

      // Regex to match dynamic URL like /email-forms/32, /email-forms/abc, etc.
      const isEmailFormRoute = /^\/email-forms\/\d+$/; // Matches /email-forms/ followed by numbers
      const isDynamicEmailFormRoute = isEmailFormRoute.test(navEvent.url);

      // Check if the user is authenticated and if the route is not public
      const isPublicRoute = publicRoutes.includes(navEvent.url) || isDynamicEmailFormRoute;

      if (!this.authService.isAuthenticated() && !isPublicRoute) {
        this.router.navigate(['/login']); // Redirect to login if not authenticated and not on a public route
      }
    });

  }

  @HostListener('window:popstate', ['$event'])
  onPopState(event: any): void {
    // If the user is logged out and tries to go back, redirect to login
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/login']);
    }
  }
}
