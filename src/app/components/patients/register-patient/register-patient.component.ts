import { Component, OnInit } from '@angular/core';
import { Patient } from '../../../models/patient';
import { PatientService } from '../../../services/patient.service';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from '../../shared/back-button/back-button.component';

@Component({
  selector: 'app-register-patient',
  templateUrl: './register-patient.component.html',
  styleUrls: ['./register-patient.component.css'],
  standalone: true,
  imports: [FormsModule, CommonModule, BackButtonComponent]
})
export class RegisterPatientComponent implements OnInit {

  // ✅ START WITH EMPTY VALUES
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
  }

  onSubmit(): void {

    if (!this.patient.age || this.patient.age <= 0) {
      alert('⚠️ Please enter a valid age');
      return;
    }

    this.patientService.registerPatient(this.patient).subscribe({
      next: () => {
        alert('✅ Patient registered successfully!');
        this.router.navigate(['/view-patients']);
      },
      error: () => {
        alert('❌ Failed to register patient');
      }
    });
  }

  allowOnlyDigits(event: KeyboardEvent): void {
    if (!/^[0-9]$/.test(event.key)) {
      event.preventDefault();
    }
  }
}
