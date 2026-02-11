import { Component, OnInit } from '@angular/core';
import { Router, NavigationEnd, RouterModule } from '@angular/router';
import { AuthService } from '../../../services/auth.service';
import { filter } from 'rxjs/operators';
import { CommonModule } from '@angular/common';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-navbar',
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.css'],
  standalone: true,
  imports: [CommonModule, RouterModule]
})

export class NavbarComponent implements OnInit {

  isLoggedIn = false;

  constructor(
    public router: Router,
    public authService: AuthService
  ) {}

  ngOnInit(): void {
    // Initial check
    this.checkLoginStatus();

    // Re-check on every route change
    this.router.events
      .pipe(filter(event => event instanceof NavigationEnd))
      .subscribe(() => {
        this.checkLoginStatus();
      });
  }

  private checkLoginStatus() {
    this.isLoggedIn = this.authService.isLoggedIn();
  }

  isAuthPage(): boolean {
    const path = this.router.url;
    return path.includes('login') || path.includes('signup') || path.includes('register');
  }

  logout(): void {
    // ✅ Replaced confirm() with SweetAlert2 Professional Modal
    Swal.fire({
      title: 'Logout of CityCare?',
      text: "You will need to verify your identity again to access your medical dashboard.",
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#3b82f6', // CityCare Primary Blue
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, Logout',
      cancelButtonText: 'Stay Logged In',
      reverseButtons: true
    }).then((result) => {
      if (result.isConfirmed) {
        // Execute logout logic
        this.authService.logout();
        this.isLoggedIn = false;

        // ✅ Optional: Success Toast feedback
        const Toast = Swal.mixin({
          toast: true,
          position: 'top-end',
          showConfirmButton: false,
          timer: 3000,
          timerProgressBar: true,
        });

        Toast.fire({
          icon: 'success',
          title: 'Logged out successfully'
        });
      }
    });
  }
}