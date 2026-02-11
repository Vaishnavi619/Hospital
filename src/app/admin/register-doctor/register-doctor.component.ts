import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import Swal from 'sweetalert2';
import { BackButtonComponent } from '../../components/shared/back-button/back-button.component';

@Component({
  selector: 'app-register-doctor',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, BackButtonComponent],
  templateUrl: './register-doctor.component.html',
  styleUrls: ['./register-doctor.component.css']
})
export class RegisterDoctorComponent implements OnInit {

  doctorForm!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private http: HttpClient,
    private router: Router
  ) {}

ngOnInit(): void {
  this.doctorForm = this.fb.group({
    doctorName: [
      '',
      [Validators.required, Validators.pattern('^[A-Za-z ]+$')]
    ],
    specialization: ['', Validators.required],
    experience: [
      '',
      [Validators.required, Validators.min(1), Validators.max(50)]
    ],
    medicalLicenseNumber: [
      '',
      [
        Validators.required,
        Validators.pattern('^[A-Z]{2}\\/[0-9]{4,6}\\/[0-9]{4}$')
      ]
    ],
    contactNumber: [
      '',
      [Validators.required, Validators.pattern('^[0-9]{10}$')]
    ],
    email: ['', [Validators.required, Validators.email]]
  });
}



  onSubmit(): void {

    if (this.doctorForm.invalid) {
      Swal.fire({
        icon: 'warning',
        title: 'Incomplete Form',
        text: 'Please fill all required fields properly'
      });
      return;
    }

    // Send only required backend fields
    const formValue = this.doctorForm.value;

    const doctorData = {
      doctorName: formValue.doctorName,
      specialization: formValue.specialization,
      experience: formValue.experience,
      email: formValue.email
      // timings not sent
      // medicalLicenseNumber & contactNumber not sent (frontend only)
    };

    this.http.post('http://localhost:8081/api/doctors', doctorData).subscribe({
      next: () => {
        Swal.fire({
          icon: 'success',
          title: 'Success',
          text: 'Doctor registered successfully',
          confirmButtonColor: '#3085d6'
        }).then(() => {
          this.router.navigate(['/admin/view-doctors']);
        });
      },
      error: (err) => {
        console.error(err);
        Swal.fire({
          icon: 'error',
          title: 'Registration Failed',
          text: 'Something went wrong!'
        });
      }
    });
  }

  allowOnlyDigits(event: KeyboardEvent): void {
  const char = event.key;
  if (!/^[0-9]$/.test(char)) {
    event.preventDefault();
  }
}

allowContactDigits(event: KeyboardEvent): void {
  const char = event.key;
  if (!/^[0-9]$/.test(char)) {
    event.preventDefault();
  }
}

}
