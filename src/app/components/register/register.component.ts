import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { Router, RouterModule } from '@angular/router';
import { BackButtonComponent } from '../shared/back-button/back-button.component';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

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

    // Simple validation check before proceeding
    if (!this.username || !this.password || !this.email) {
      Swal.fire({
        icon: 'warning',
        title: 'Missing Information',
        text: 'Please fill in the basic account details first.',
        confirmButtonColor: '#3b82f6'
      });
      return;
    }

    if (this.role === 'PATIENT') {
      this.handlePatientRegistration();
    } else if (this.role) {
      this.handleStaffRegistration();
    } else {
      Swal.fire({
        icon: 'info',
        title: 'Select a Role',
        text: 'Please choose whether you are registering as a Patient or Staff.',
        confirmButtonColor: '#3b82f6'
      });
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
        // ✅ Replaced alert with SweetAlert
        Swal.fire({
          icon: 'error',
          title: 'Registration Failed',
          text: 'Username or Email might already exist.',
          confirmButtonColor: '#ef4444'
        });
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
        // ✅ Replaced alert with SweetAlert
        Swal.fire({
          icon: 'error',
          title: 'Patient Registration Failed',
          text: 'Please ensure all fields are correct and try again.',
          confirmButtonColor: '#ef4444'
        });
      }
    });
  }

  private handleSuccess() {
    // ✅ Replaced manual boolean/timer with SweetAlert auto-timer
    Swal.fire({
      icon: 'success',
      title: 'Registration Successful!',
      text: 'Redirecting you to the login page...',
      timer: 2500,
      timerProgressBar: true,
      showConfirmButton: false,
      didOpen: () => {
        Swal.showLoading();
      }
    }).then(() => {
      this.router.navigate(['/login']);
    });
  }
}