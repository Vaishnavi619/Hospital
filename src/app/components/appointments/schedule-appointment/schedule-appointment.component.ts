import { Component, OnInit } from '@angular/core';
import { AppointmentService } from '../../../services/appointment.service';
import { DoctorService } from '../../../services/doctor.service';
import { PatientService } from '../../../services/patient.service';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from '../../shared/back-button/back-button.component';

type Slot = {
  startTime: string;
  endTime: string;
};

@Component({
  selector: 'app-schedule-appointment',
  templateUrl: './schedule-appointment.component.html',
  styleUrls: ['./schedule-appointment.component.css'],
  standalone: true,
  imports: [FormsModule, CommonModule, RouterModule, BackButtonComponent]
})
export class ScheduleAppointmentComponent implements OnInit {

  appointment = {
    appointmentDate: '',
    reason: '',
    doctor: { doctorId: 0 },
    patient: { patientId: 0 },
    startTime: '',
    endTime: ''
  };

  doctors: any[] = [];
  patients: any[] = [];
  availableSlots: Slot[] = [];
  selectedSlot: Slot | null = null;

  availableSlotsLoaded = false;
  todayDate = '';

  constructor(
    private appointmentService: AppointmentService,
    private doctorService: DoctorService,
    private patientService: PatientService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.todayDate = new Date().toISOString().split('T')[0];
    this.loadDoctors();
    this.loadPatients();
  }

  loadDoctors(): void {
    this.doctorService.getAllDoctors().subscribe({
      next: res => this.doctors = (res as any).data ?? res,
      error: () => alert('❌ Failed to load doctors')
    });
  }

  loadPatients(): void {
    this.patientService.getAllPatients().subscribe({
      next: res => this.patients = (res as any).data ?? res,
      error: () => alert('❌ Failed to load patients')
    });
  }

  onDoctorOrDateChange(): void {
    this.availableSlots = [];
    this.availableSlotsLoaded = false;
    this.selectedSlot = null;
    this.appointment.startTime = '';
    this.appointment.endTime = '';

    const doctorId = this.appointment.doctor.doctorId;
    const date = this.appointment.appointmentDate;

    if (doctorId && date) {
      this.fetchAvailableSlots(doctorId, date);
    }
  }

  fetchAvailableSlots(doctorId: number, date: string): void {
    this.appointmentService.getAvailableSlots(doctorId, date).subscribe({
      next: (res: any) => {
        this.availableSlots = Array.isArray(res) ? res : (res?.data ?? []);
        this.availableSlotsLoaded = true;
      },
      error: () => {
        this.availableSlots = [];
        this.availableSlotsLoaded = true;
        alert('❌ Failed to load available slots');
      }
    });
  }

  onSlotChange(): void {
    if (this.selectedSlot) {
      this.appointment.startTime = this.selectedSlot.startTime;
      this.appointment.endTime = this.selectedSlot.endTime;
    }
  }

  onSubmit(): void {
    if (!this.appointment.startTime || !this.appointment.endTime) {
      alert('⚠️ Please select a time slot');
      return;
    }

    this.appointmentService.scheduleAppointment(this.appointment).subscribe({
      next: () => {
        alert('✅ Appointment scheduled successfully!');
        this.router.navigate(['/appointments/view']);
      },
      error: () => alert('❌ Error scheduling appointment')
    });
  }

  // ✅ Time formatting helper (AM/PM)
  formatTimeToAmPm(time: string): string {
    const [hours, minutes] = time.split(':').map(Number);
    const date = new Date();
    date.setHours(hours, minutes);

    return date.toLocaleTimeString([], {
      hour: '2-digit',
      minute: '2-digit',
      hour12: true
    });
  }
}
