import { Component, OnInit } from '@angular/core';
import { AppointmentService } from '../../../services/appointment.service';
import { DoctorService } from '../../../services/doctor.service';
import { PatientService } from '../../../services/patient.service';
import { Router, RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from '../../shared/back-button/back-button.component';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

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
      error: () => {
        Swal.fire({ icon: 'error', title: 'Fetch Error', text: 'Failed to load doctors list.', confirmButtonColor: '#3b82f6' });
      }
    });
  }

  loadPatients(): void {
    this.patientService.getAllPatients().subscribe({
      next: res => this.patients = (res as any).data ?? res,
      error: () => {
        Swal.fire({ icon: 'error', title: 'Fetch Error', text: 'Failed to load patients list.', confirmButtonColor: '#3b82f6' });
      }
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
        if (this.availableSlots.length === 0) {
          Swal.fire({ icon: 'info', title: 'No Slots', text: 'No available time slots for the selected date.', confirmButtonColor: '#3b82f6' });
        }
      },
      error: () => {
        this.availableSlots = [];
        this.availableSlotsLoaded = true;
        Swal.fire({ icon: 'error', title: 'Slot Error', text: 'Failed to fetch available time slots.', confirmButtonColor: '#3b82f6' });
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
      Swal.fire({ icon: 'warning', title: 'Missing Info', text: 'Please select an available time slot before submitting.', confirmButtonColor: '#3b82f6' });
      return;
    }

    // Show loading state while saving
    Swal.fire({
      title: 'Scheduling...',
      text: 'Please wait while we secure your slot.',
      allowOutsideClick: false,
      didOpen: () => { Swal.showLoading(); }
    });

    this.appointmentService.scheduleAppointment(this.appointment).subscribe({
      next: () => {
        Swal.fire({
          icon: 'success',
          title: 'Confirmed!',
          text: 'Appointment scheduled successfully!',
          timer: 2000,
          showConfirmButton: false
        }).then(() => {
          this.router.navigate(['/appointments/view']);
        });
      },
      error: (err) => {
        Swal.fire({
          icon: 'error',
          title: 'Scheduling Failed',
          text: err.error?.message || 'There was an error scheduling the appointment. Please try again.',
          confirmButtonColor: '#3b82f6'
        });
      }
    });
  }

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