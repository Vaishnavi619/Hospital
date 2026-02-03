import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { BackButtonComponent } from '../components/shared/back-button/back-button.component';

@Component({
  selector: 'app-verify-otp',
  standalone: true,
  imports: [CommonModule, FormsModule, BackButtonComponent],
  templateUrl: './verify-otp.component.html',
  styleUrls: ['./verify-otp.component.css']
})
export class VerifyOtpComponent implements OnInit {
  // Variables updated to match your HTML [(ngModel)] and {{interpolation}}
  otpCode: string = ''; 
  displayEmail: string = '';
  showSuccessPopup: boolean = false;

  constructor(private authService: AuthService, private router: Router) {}

  ngOnInit() {
    // Retrieve email from storage to show the user where the code was sent
    const email = localStorage.getItem('otpEmail');
    if (email) {
      this.displayEmail = email;
    } else {
      // If someone refreshes or lands here without an email, send them back
      this.router.navigate(['/login']);
    }
  }

  verifyOtp() {
    if (!this.displayEmail) {
      alert('Session expired. Please login again.');
      this.router.navigate(['/login']);
      return;
    }

    const otpData = {
      email: this.displayEmail,
      otp: this.otpCode // Maps the aesthetic input to your backend requirement
    };

    this.authService.verifyOtp(otpData).subscribe({
      next: (res: any) => {
        // Save security credentials
        this.authService.saveToken(res.token);
        this.authService.saveRole(res.role);

        // Save specific IDs for dashboard logic
        if (res.patientId) {
          localStorage.setItem('patientId', res.patientId.toString());
        }
        if (res.doctorId) {
          localStorage.setItem('doctorId', res.doctorId.toString());
        }

        // Trigger aesthetic success feedback
        this.showSuccessPopup = true;
        localStorage.removeItem('otpEmail');

        // Smooth delay to let the user see the success message
        setTimeout(() => {
          this.showSuccessPopup = false;
          this.router.navigate(['/dashboard']);
        }, 2000);
      },
      error: (err) => {
        console.error('OTP Verification Failed:', err);
        alert('Invalid OTP. Please check your email and try again.');
      }
    });
  }
}