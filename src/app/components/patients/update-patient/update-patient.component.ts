import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from '../../shared/back-button/back-button.component';
import Swal from 'sweetalert2'; // Added SweetAlert2

@Component({
  selector: 'app-update-patient',
  templateUrl: './update-patient.component.html',
  standalone: true,
  imports: [RouterModule, ReactiveFormsModule, CommonModule, BackButtonComponent],
  styles: [`
    .bg-primary { background-color: #3b82f6 !important; }
    .text-primary { color: #3b82f6 !important; }
    .form-control:focus, .form-select:focus {
      box-shadow: none;
      border-color: #3b82f6;
    }
    .input-group-text { border: 1px solid #dee2e6; }
  `]
})
export class UpdatePatientComponent implements OnInit {

  patientForm!: FormGroup;
  patientId!: number;

  constructor(
    private fb: FormBuilder,
    private http: HttpClient,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.patientId = +this.route.snapshot.paramMap.get('patientId')!;

    this.patientForm = this.fb.group({
      fullName: ['', [Validators.required, Validators.pattern(/^[A-Za-z ]+$/), Validators.minLength(3)]],
      age: ['', [Validators.required, Validators.min(1), Validators.max(120)]],
      gender: ['', Validators.required],
      phone: ['', [Validators.required, Validators.pattern(/^[0-9]{10}$/)]],
      address: ['', [Validators.required, Validators.minLength(5)]]
    });

    this.loadPatientData();
  }

  loadPatientData(): void {
    const token = localStorage.getItem('token');

    this.http.get<any>(
      `http://localhost:8081/api/patients/${this.patientId}`,
      { headers: { Authorization: `Bearer ${token}` } }
    ).subscribe({
      next: (res) => this.patientForm.patchValue(res.data),
      error: () => {
        Swal.fire({
          icon: 'error',
          title: 'Error',
          text: 'Failed to load patient details.',
          confirmButtonColor: '#3b82f6'
        });
      }
    });
  }

  onSubmit(): void {
    if (this.patientForm.invalid) {
      this.patientForm.markAllAsTouched();
      return;
    }

    // Showing a loading state
    Swal.fire({
      title: 'Updating...',
      didOpen: () => { Swal.showLoading(); }
    });

    this.http.put(
      `http://localhost:8081/api/patients/${this.patientId}`,
      this.patientForm.value
    ).subscribe({
      next: () => {
        Swal.fire({
          icon: 'success',
          title: 'Success!',
          text: 'Patient profile has been updated.',
          timer: 2000,
          showConfirmButton: false
        }).then(() => {
          this.router.navigate(['/view-patients']);
        });
      },
      error: () => {
        Swal.fire({
          icon: 'error',
          title: 'Update Failed',
          text: 'Something went wrong while updating the record.',
          confirmButtonColor: '#3b82f6'
        });
      }
    });
  }

  /* ========= HELPERS ========= */
  isInvalid(control: string): boolean {
    const c = this.patientForm.get(control);
    return !!(c && c.invalid && (c.touched || c.dirty));
  }

  allowOnlyDigits(event: KeyboardEvent): void {
    if (!/[0-9]/.test(event.key)) { event.preventDefault(); }
  }

  allowOnlyLetters(event: KeyboardEvent): void {
    if (!/[a-zA-Z ]/.test(event.key)) { event.preventDefault(); }
  }

  preventInvalidAgeKeys(event: KeyboardEvent): void {
    if (['e', 'E', '+', '-'].includes(event.key)) { event.preventDefault(); }
  }
}