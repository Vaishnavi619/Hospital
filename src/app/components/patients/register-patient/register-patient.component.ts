import { Component, OnInit } from '@angular/core';
import { Patient } from '../../../models/patient';
import { PatientService } from '../../../services/patient.service';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from '../../shared/back-button/back-button.component';
import Swal from 'sweetalert2';

@Component({
  selector: 'app-register-patient',
  templateUrl: './register-patient.component.html',
  styleUrls: ['./register-patient.component.css'],
  standalone: true,
  imports: [FormsModule, CommonModule, BackButtonComponent]
})
export class RegisterPatientComponent implements OnInit {
  patient: Patient = {
    fullName: '',
    age: null as any,
    gender: '',
    phone: null as any,
    address: '',
    registeredDate: '',
    email: ''
  };

  todayDate = '';

  constructor(
    private patientService: PatientService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.todayDate = new Date().toISOString().split('T')[0];
    this.patient.registeredDate = this.todayDate;
  }

  onSubmit(): void {
    if (!this.patient.age || this.patient.age <= 0) {
      Swal.fire({
        icon: 'warning',
        title: 'Invalid Age',
        text: 'Please enter a valid age'
      });
      return;
    }

    this.patientService.registerPatient(this.patient).subscribe({
      next: () => {
        Swal.fire({
          icon: 'success',
          title: 'Success',
          text: 'Patient registered successfully!',
          confirmButtonText: 'OK'
        }).then(() => {
          this.router.navigate(['/view-patients']);
        });
      },
      error: () => {
        Swal.fire({
          icon: 'error',
          title: 'Registration Failed',
          text: 'Failed to register patient'
        });
      }
    });
  }

  allowOnlyDigits(event: KeyboardEvent): void {
    if (!/^[0-9]$/.test(event.key)) {
      event.preventDefault();
    }
  }
}
