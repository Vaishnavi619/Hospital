import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { Router, RouterModule } from '@angular/router';
import { BackButtonComponent } from '../shared/back-button/back-button.component';

// Import bootstrap for modal triggering
declare var bootstrap: any;

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, BackButtonComponent, RouterModule],
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  // Account Fields (User Entity)
  username = '';
  password = '';
  email = '';
  role = ''; 

  // Patient Entity Fields
  patientDetails = {
    fullName: '',
    age: null as number | null,
    gender: '',
    phone: '',
    address: ''
  };

  showStaffOptions = false;
  showSuccessPopup = false;

  constructor(private authService: AuthService, private router: Router) {}

  /**
   * Selection logic: Disables main UI fields and opens modal if PATIENT is chosen.
   */
  selectRole(mainRole: string) {
    if (mainRole === 'STAFF') {
      this.showStaffOptions = !this.showStaffOptions;
      this.role = 'RECEPTIONIST'; // Default staff role
    } else {
      this.showStaffOptions = false;
      this.role = mainRole;
      
      if (mainRole === 'PATIENT') {
        // Open the modal immediately to collect all data there
        const modalElement = document.getElementById('patientModal');
        if (modalElement) {
          const modal = new bootstrap.Modal(modalElement);
          modal.show();
        }
      }
    }
  }

  /**
   * Main registration handler
   */
  onRegister() {
    // Clear old session data
    localStorage.removeItem('token');
    localStorage.removeItem('role');

    if (this.role === 'PATIENT') {
      this.handlePatientRegistration();
    } else {
      this.handleStaffRegistration();
    }
  }

  private handleStaffRegistration() {
    const userPayload = {
      username: this.username,
      password: this.password,
      email: this.email,
      role: this.role // RECEPTIONIST or ADMIN
    };

    this.authService.register(userPayload).subscribe({
      next: () => this.handleSuccess(),
      error: (err) => {
        console.error('Staff Reg Error:', err);
        alert('Registration failed. Username or Email might already exist.');
      }
    });
  }

  private handlePatientRegistration() {

  const payload = {
    username: this.username,
    password: this.password,
    email: this.email,

    fullName: this.patientDetails.fullName,
    age: this.patientDetails.age,
    gender: this.patientDetails.gender,
    phone: Number(this.patientDetails.phone),
    address: this.patientDetails.address
  };

  this.authService.registerPatient(payload).subscribe({
    next: () => this.handleSuccess(),
    error: (err) => {
      console.error('Patient Reg Error:', err);
      alert('Patient registration failed. Try again.');
    }
  });
}


  private handleSuccess() {
    this.showSuccessPopup = true;
    setTimeout(() => {
      this.showSuccessPopup = false;
      this.router.navigate(['/login']);
    }, 2500);
  }
}