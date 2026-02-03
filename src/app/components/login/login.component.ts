import { Component } from '@angular/core';
import { Router, RouterModule } from '@angular/router'; // Added RouterModule
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { BackButtonComponent } from '../shared/back-button/back-button.component';


@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule,BackButtonComponent], // Added RouterModule
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {
  email: string = '';

  constructor(private authService: AuthService, private router: Router) {}

 sendOtp() {
  if (this.email) {
    this.authService.sendOtp(this.email).subscribe({
      next: () => {
        // Save email for the next step so the user doesn't have to re-type it
        localStorage.setItem('otpEmail', this.email); 
        
        // Navigate to the route: { path: 'verify-otp', component: VerifyOtpComponent }
        this.router.navigate(['/verify-otp']);
      },
      error: (err: any) => {
        console.error('OTP Send Error:', err);
        alert('❌ We couldn’t find an account with that email.');
      }
    });
  }
}
}