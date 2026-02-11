import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { BookingService } from '../../../services/booking.service';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-book-appointment',
  standalone: true,
  templateUrl: './book-appointment.component.html',
  styleUrls: ['./book-appointment.component.css'],
  imports: [CommonModule, ReactiveFormsModule, FormsModule]
})
export class BookAppointmentComponent implements OnInit {
  doctors: any[] = [];
  selectedDoctor: any = null;
  selectedDate: string = '';
  availableSlots: any[] = [];
  selectedSlot: any = null;

  loadingDoctors = false;
  loadingSlots = false;
  bookingInProgress = false;
  todayDate!: string;
  bookingForm!: FormGroup;
  lastUpdated: string | null = null; 

  constructor(
    private bookingService: BookingService, 
    private fb: FormBuilder, 
    private router: Router
  ) {}

  ngOnInit(): void {
    this.todayDate = new Date().toISOString().split('T')[0];
    this.selectedDate = this.todayDate;
    this.loadDoctors();
    this.bookingForm = this.fb.group({
      reason: ['', [Validators.required, Validators.minLength(3)]]
    });
  }

  loadDoctors() {
    this.loadingDoctors = true;
    this.bookingService.getDoctorsWithSlots().subscribe({
      next: (res) => {
        this.doctors = res.data || [];
        this.loadingDoctors = false;
      },
      error: () => {
        this.loadingDoctors = false;
        Swal.fire('Error', 'Unable to load doctors list.', 'error');
      }
    });
  }

  selectDoctor(doc: any) {
    this.selectedDoctor = doc;
    this.selectedSlot = null;
    this.fetchSlotsForSelectedDate();
  }

  onDateChange(event: any) {
    this.selectedDate = event.target.value;
    this.selectedSlot = null;
    this.fetchSlotsForSelectedDate();
  }

  fetchSlotsForSelectedDate() {
    if (!this.selectedDoctor) return;
    this.loadingSlots = true;
    
    this.bookingService.getAvailableSlots(this.selectedDoctor.doctorId, this.selectedDate)
      .subscribe({
        next: (res) => {
          this.availableSlots = res.data || [];
          this.loadingSlots = false;
          this.lastUpdated = new Date().toLocaleTimeString([], { 
            hour: '2-digit', 
            minute: '2-digit', 
            second: '2-digit' 
          });
        },
        error: () => {
          this.loadingSlots = false;
          this.availableSlots = [];
          this.lastUpdated = null;
        }
      });
  }

  submitBooking() {
    const pId = localStorage.getItem('patientId');
    if (!this.selectedDoctor || !this.selectedSlot || !pId) {
      Swal.fire({
        icon: 'warning',
        title: 'Missing Selection',
        text: 'Please select a doctor and a time slot.',
        confirmButtonColor: '#3b82f6'
      });
      return;
    }

    const payload = {
      patientId: Number(pId),
      doctorId: this.selectedDoctor.doctorId,
      appointmentDate: this.selectedDate,
      appointmentTime: this.selectedSlot.slot,
      reason: this.bookingForm.value.reason
    };

    // ✅ Confirmation step for better UX
    Swal.fire({
      title: 'Confirm Appointment',
      html: `Confirm booking with <b>${this.selectedDoctor.doctorName}</b><br>on <b>${this.selectedDate}</b> at <b>${this.selectedSlot.display}</b>?`,
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Yes, Confirm',
      cancelButtonText: 'No, Wait',
      confirmButtonColor: '#3b82f6',
      cancelButtonColor: '#6c757d',
    }).then((result) => {
      if (result.isConfirmed) {
        this.processBooking(payload);
      }
    });
  }

  private processBooking(payload: any) {
    this.bookingInProgress = true;
    
    // Show a loading overlay
    Swal.fire({
      title: 'Scheduling...',
      didOpen: () => { Swal.showLoading(); },
      allowOutsideClick: false
    });

    this.bookingService.scheduleAppointment(payload).subscribe({
      next: () => {
        this.bookingInProgress = false;
        Swal.fire({
          icon: 'success',
          title: 'Confirmed!',
          text: 'Your appointment has been booked successfully.',
          timer: 2000,
          showConfirmButton: false
        }).then(() => {
          this.router.navigate(['/patient/appointments']); 
        });
      },
      error: () => {
        this.bookingInProgress = false;
        Swal.fire({
          icon: 'error',
          title: 'Slot Taken',
          text: 'This slot was just booked by someone else. Please pick another one.',
          confirmButtonText: 'Refresh Slots'
        }).then(() => {
          this.fetchSlotsForSelectedDate();
        });
      }
    });
  }
}