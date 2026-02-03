import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule, FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { BookingService } from '../../../services/booking.service';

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

  // ✅ New variable for the "Last Updated" timestamp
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
      error: () => this.loadingDoctors = false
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
          // ✅ Capture current time for the timestamp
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
      alert("Please select a doctor, a slot, and ensure you are logged in.");
      return;
    }

    const payload = {
      patientId: Number(pId),
      doctorId: this.selectedDoctor.doctorId,
      appointmentDate: this.selectedDate,
      appointmentTime: this.selectedSlot.slot,
      reason: this.bookingForm.value.reason
    };

    this.bookingInProgress = true;
    this.bookingService.scheduleAppointment(payload).subscribe({
      next: () => {
        this.bookingInProgress = false;
        alert('✅ Appointment Booked Successfully!');
        this.fetchSlotsForSelectedDate(); 
        
        // ✅ Valid route found in your app.routes.ts
        this.router.navigate(['/patient/appointments']); 
      },
      error: (err) => {
        this.bookingInProgress = false;
        alert('❌ Slot might have been taken. Refreshing availability...');
        this.fetchSlotsForSelectedDate();
      }
    });
  }
}