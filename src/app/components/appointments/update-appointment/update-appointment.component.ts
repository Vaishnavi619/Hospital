import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { AppointmentService } from '../../../services/appointment.service';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from '../../shared/back-button/back-button.component';

@Component({
  selector: 'app-update-appointment',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule, BackButtonComponent],
  templateUrl: './update-appointment.component.html',
})
export class UpdateAppointmentComponent implements OnInit {

  appointmentForm!: FormGroup;
  appointmentId!: number;

  timeSlots = [
    { startTime: '09:00', endTime: '09:30', label: '09:00 AM – 09:30 AM' },
    { startTime: '09:30', endTime: '10:00', label: '09:30 AM – 10:00 AM' },
    { startTime: '10:00', endTime: '10:30', label: '10:00 AM – 10:30 AM' },
    { startTime: '10:30', endTime: '11:00', label: '10:30 AM – 11:00 AM' }
  ];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private fb: FormBuilder,
    private appointmentService: AppointmentService
  ) {}

  ngOnInit(): void {
    this.appointmentId = +this.route.snapshot.params['id'];

    this.appointmentService.getAppointmentById(this.appointmentId).subscribe({
      next: (res) => {
        const a = res.data;

        this.appointmentForm = this.fb.group({
          appointmentDate: [a.appointmentDate, Validators.required],
          slot: [null, Validators.required],
          reason: [a.reason, Validators.required]
        });
      },
      error: () => alert('Failed to load appointment')
    });
  }

  updateAppointment(): void {
    if (this.appointmentForm.invalid) {
      alert('Please fill all fields');
      return;
    }

    const formValue = this.appointmentForm.value;

    // ✅ THIS IS THE FIXED PAYLOAD
    const payload = {
      appointmentDate: formValue.appointmentDate,
      startTime: formValue.slot.startTime,
      endTime: formValue.slot.endTime,
      reason: formValue.reason
    };

    console.log('UPDATE PAYLOAD 👉', payload);

    this.appointmentService
      .updateAppointment(this.appointmentId, payload as any)
      .subscribe({
        next: () => {
          alert('Appointment updated successfully!');
          this.router.navigate(['/appointments/view']);
        },
        error: () => alert('Update failed')
      });
  }

  getTodayDate(): string {
    return new Date().toISOString().split('T')[0];
  }
}
