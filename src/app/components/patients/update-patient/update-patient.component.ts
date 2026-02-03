import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from '../../shared/back-button/back-button.component';

@Component({
  selector: 'app-update-patient',
  templateUrl: './update-patient.component.html',
  standalone: true,
  imports: [RouterModule, ReactiveFormsModule, CommonModule,BackButtonComponent]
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
      fullName: [
        '',
        [
          Validators.required,
          Validators.pattern(/^[A-Za-z ]+$/),
          Validators.minLength(3)
        ]
      ],
      age: [
        '',
        [
          Validators.required,
          Validators.min(1),
          Validators.max(120)
        ]
      ],
      gender: ['', Validators.required],
      phone: [
        '',
        [
          Validators.required,
          Validators.pattern(/^[0-9]{10}$/)
        ]
      ],
      address: [
        '',
        [
          Validators.required,
          Validators.minLength(5)
        ]
      ]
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
      error: () => alert('Failed to load patient details')
    });
  }

  onSubmit(): void {
    if (this.patientForm.invalid) {
      this.patientForm.markAllAsTouched();
      return;
    }

    this.http.put(
      `http://localhost:8081/api/patients/${this.patientId}`,
      this.patientForm.value
    ).subscribe({
      next: () => {
        alert('Patient updated successfully');
        this.router.navigate(['/view-patients']);
      },
      error: () => alert('Failed to update patient')
    });
  }

  /* ========= HELPERS ========= */

  isInvalid(control: string): boolean {
    const c = this.patientForm.get(control);
    return !!(c && c.invalid && (c.touched || c.dirty));
  }

  allowOnlyDigits(event: KeyboardEvent): void {
    if (!/[0-9]/.test(event.key)) {
      event.preventDefault();
    }
  }

  allowOnlyLetters(event: KeyboardEvent): void {
    if (!/[a-zA-Z ]/.test(event.key)) {
      event.preventDefault();
    }
  }

  preventInvalidAgeKeys(event: KeyboardEvent): void {
    if (['e', 'E', '+', '-'].includes(event.key)) {
      event.preventDefault();
    }
  }
}
