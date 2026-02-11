import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { AppointmentService } from '../../../services/appointment.service';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from '../../shared/back-button/back-button.component';
import { DoctorAvailabilityService } from '../../../services/doctor-availability.service';

@Component({
  selector: 'app-update-appointment',
  standalone: true,
  imports: [ReactiveFormsModule, CommonModule, BackButtonComponent],
  templateUrl: './update-appointment.component.html',
  styleUrls: ['./update-appointment.component.css']
})
export class UpdateAppointmentComponent implements OnInit {
  appointmentForm!: FormGroup;
  appointmentId!: number;

  availableSlots: any[] = [];
doctorId!: number;


  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private fb: FormBuilder,
    private appointmentService: AppointmentService,
    private availabilityService: DoctorAvailabilityService
  ) {}

  ngOnInit(): void {
    this.appointmentId = +this.route.snapshot.params['id'];
    this.loadAppointmentData();
  }

  loadAppointmentData(): void {

  this.appointmentService
    .getAppointmentById(this.appointmentId)
    .subscribe({

      next: (res) => {

        const a = res.data;

        this.doctorId = a.doctor.doctorId;

        const selectedDate = a.appointmentDate;

        // Load slots for this doctor + date
        this.loadAvailableSlots(selectedDate, a);

      },

      error: () => {
        alert('⚠️ Failed to load appointment details.');
      }
    });
}


  updateAppointment(): void {
    if (this.appointmentForm.invalid) return;

    const formValue = this.appointmentForm.value;
    const payload = {
      appointmentDate: formValue.appointmentDate,
      startTime: formValue.slot.startTime,
      endTime: formValue.slot.endTime,
      reason: formValue.reason
    };

    this.appointmentService.updateAppointment(this.appointmentId, payload as any).subscribe({
      next: () => {
        alert('✅ Appointment updated successfully!');
        this.router.navigate(['/appointments/view']);
      },
      error: () => alert('❌ Update failed. Please check your connection.')
    });
  }

  getTodayDate(): string {
    return new Date().toISOString().split('T')[0];
  }

  loadAvailableSlots(date: string, appointment: any): void {

  this.availabilityService
    .getAvailableSlots(this.doctorId, date)
    .subscribe({

      next: (slots) => {

        this.availableSlots = this.mapSlots(slots);

        // Preselect current slot
        const selectedSlot = this.availableSlots.find(
          s => s.startTime === appointment.startTime
        );

        this.buildForm(appointment, selectedSlot);

      },

      error: () => {
        alert('⚠️ Failed to load time slots');
      }
    });
}
buildForm(appointment: any, slot: any): void {

  this.appointmentForm = this.fb.group({

    appointmentDate: [
      appointment.appointmentDate,
      Validators.required
    ],

    slot: [
      slot || null,
      Validators.required
    ],

    reason: [
      appointment.reason,
      [Validators.required, Validators.minLength(5)]
    ]
  });
}
private mapSlots(rawSlots: any[]): any[] {

  return rawSlots.map(slot => {

    const display =
      this.formatTime(slot.startTime) +
      ' - ' +
      this.formatTime(slot.endTime);

    return {
      startTime: slot.startTime,
      endTime: slot.endTime,
      display: display
    };
  });
}
private formatTime(time: string): string {

  const [h, m] = time.split(':').map(Number);

  const date = new Date();
  date.setHours(h, m);

  return date.toLocaleTimeString('en-IN', {
    hour: '2-digit',
    minute: '2-digit',
    hour12: true
  });
}

}
