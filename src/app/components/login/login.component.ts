import { Component } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { BackButtonComponent } from '../shared/back-button/back-button.component';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, BackButtonComponent],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  email: string = '';

  constructor(private authService: AuthService, private router: Router) {}

  sendOtp() {
    if (this.email) {
      // ✅ Added Loading State
      Swal.fire({
        title: 'Sending OTP...',
        text: 'Please wait while we secure your session.',
        allowOutsideClick: false,
        didOpen: () => {
          Swal.showLoading();
        }
      });

      this.authService.sendOtp(this.email).subscribe({
        next: () => {
          // ✅ Close loading and show success toast
          Swal.close();
          
          localStorage.setItem('otpEmail', this.email); 
          
          const Toast = Swal.mixin({
            toast: true,
            position: 'top-end',
            showConfirmButton: false,
            timer: 2000,
            timerProgressBar: true,
          });

          Toast.fire({
            icon: 'success',
            title: 'OTP sent to your email'
          });

          this.router.navigate(['/verify-otp']);
        },
        error: (err: any) => {
          console.error('OTP Send Error:', err);
          // ✅ Replaced alert with SweetAlert Error Modal
          Swal.fire({
            icon: 'error',
            title: 'Account Not Found',
            text: 'We couldn’t find an account with that email. Please check and try again.',
            confirmButtonColor: '#3b82f6'
          });
        }
      });
    } else {
      // ✅ Added validation alert if email is empty
      Swal.fire({
        icon: 'warning',
        title: 'Email Required',
        text: 'Please enter your email address to receive an OTP.',
        confirmButtonColor: '#3b82f6'
      });
    }
  }
}