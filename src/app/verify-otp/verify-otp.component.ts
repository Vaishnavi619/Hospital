import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { BackButtonComponent } from '../components/shared/back-button/back-button.component';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-verify-otp',
  standalone: true,
  imports: [CommonModule, FormsModule, BackButtonComponent],
  templateUrl: './verify-otp.component.html',
  styleUrls: ['./verify-otp.component.css']
})
export class VerifyOtpComponent implements OnInit {
  otpCode: string = ''; 
  displayEmail: string = '';
  showSuccessPopup: boolean = false;

  constructor(private authService: AuthService, private router: Router) {}

  ngOnInit() {
    const email = localStorage.getItem('otpEmail');
    if (email) {
      this.displayEmail = email;
    } else {
      this.router.navigate(['/login']);
    }
  }

  verifyOtp() {
    if (!this.displayEmail) {
      // ✅ Replaced alert with SweetAlert
      Swal.fire({
        icon: 'error',
        title: 'Session Expired',
        text: 'Please login again to request a new OTP.',
        confirmButtonColor: '#3b82f6'
      }).then(() => {
        this.router.navigate(['/login']);
      });
      return;
    }

    const otpData = {
      email: this.displayEmail,
      otp: this.otpCode 
    };

    // Show a loading state while verifying
    Swal.fire({
      title: 'Verifying...',
      allowOutsideClick: false,
      didOpen: () => {
        Swal.showLoading();
      }
    });

    this.authService.verifyOtp(otpData).subscribe({
  next: (res: any) => {
    Swal.close();

    // ✅ CORRECT RESPONSE ACCESS
    this.authService.saveToken(res.token);
this.authService.saveRole(res.role);

if (res.patientId) {
  localStorage.setItem('patientId', res.patientId.toString());
}
if (res.doctorId) {
  localStorage.setItem('doctorId', res.doctorId.toString());
}


    localStorage.removeItem('otpEmail');

    Swal.fire({
      icon: 'success',
      title: 'Verified!',
      text: 'Welcome back to CityCare.',
      timer: 2000,
      showConfirmButton: false,
      timerProgressBar: true
    }).then(() => {
      this.router.navigate(['/dashboard']);
    });
  },
  error: (err) => {
    console.error('OTP Verification Failed:', err);
    Swal.fire({
      icon: 'error',
      title: 'Verification Failed',
      text: 'Invalid OTP. Please check your email and try again.',
      confirmButtonColor: '#ef4444'
    });
  }
});

  }
}