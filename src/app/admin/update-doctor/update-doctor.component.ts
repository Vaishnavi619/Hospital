import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import Swal from 'sweetalert2';
import { BackButtonComponent } from '../../components/shared/back-button/back-button.component';

@Component({
  selector: 'app-update-doctor',
  standalone: true,
  templateUrl: './update-doctor.component.html',
  imports: [RouterModule, ReactiveFormsModule, CommonModule, BackButtonComponent]
})
export class UpdateDoctorComponent implements OnInit {

  doctorForm!: FormGroup;
  doctorId!: number;
existingDoctor: any;

  constructor(
    private fb: FormBuilder,
    private http: HttpClient,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {

    this.doctorId = +this.route.snapshot.paramMap.get('doctorId')!;

    this.doctorForm = this.fb.group({
      doctorName: ['', Validators.required],
      specialization: ['', Validators.required],
      experience: ['', [Validators.required, Validators.min(1), Validators.max(50)]]
    });

    this.loadDoctorData();
  }

loadDoctorData() {
  this.http.get<any>(`http://localhost:8081/api/doctors/${this.doctorId}`)
    .subscribe({
      next: (res) => {
        this.existingDoctor = res.data;

        this.doctorForm.patchValue({
          doctorName: this.existingDoctor.doctorName,
          specialization: this.existingDoctor.specialization,
          experience: this.existingDoctor.experience
        });
      }
    });
}



onSubmit() {

  if (this.doctorForm.invalid) {
    Swal.fire('Invalid Form', 'Please fill all fields correctly', 'warning');
    return;
  }

  const formValue = this.doctorForm.value;

  const updatedDoctor = {
    doctorName: formValue.doctorName,
    specialization: formValue.specialization,
    experience: formValue.experience,
    timings: "09:00"   // ✅ Send default timings like register
  };

  this.http.put(`http://localhost:8081/api/doctors/${this.doctorId}`, updatedDoctor)
    .subscribe({
      next: () => {
        Swal.fire('Success', 'Doctor updated successfully', 'success')
          .then(() => {
            this.router.navigate(['/admin/view-doctors']);
          });
      },
      error: (err) => {
        console.error(err);
        Swal.fire('Error', 'Failed to update doctor', 'error');
      }
    });
}



  allowOnlyDigits(event: KeyboardEvent): void {
    if (!/^[0-9]$/.test(event.key)) {
      event.preventDefault();
    }
  }
}
