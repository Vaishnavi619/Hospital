import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { AppointmentService } from '../../services/appointment.service';
import { BackButtonComponent } from '../shared/back-button/back-button.component';
import { FormsModule } from '@angular/forms';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-patient-view-appointment',
  standalone: true,
  templateUrl: './patient-view-appointment.component.html',
  styleUrls: ['./patient-view-appointment.component.css'],
  imports: [CommonModule, BackButtonComponent, FormsModule]
})
export class PatientViewAppointmentComponent implements OnInit {
  appointments: any[] = [];
  currentPage: number = 1;
  pageSize: number = 5;
  searchText: string = '';

  constructor(private http: HttpClient, private appointmentService: AppointmentService) {}

  ngOnInit(): void {
    this.loadPatientAppointments();
  }

  loadPatientAppointments(): void {
    this.appointmentService.getAppointmentsForLoggedInPatient().subscribe({
      next: (response) => {
        console.log("✅ Loaded patient appointments:", response);
        this.appointments = response.data || [];
      },
      error: (err) => {
        console.error("❌ Error loading appointments:", err);
        Swal.fire({
          icon: 'error',
          title: 'Load Error',
          text: 'Failed to retrieve your appointments. Please try again later.',
          confirmButtonColor: '#3b82f6'
        });
      }
    });
  }

  get filteredAppointments(): any[] {
    const search = this.searchText.toLowerCase();
    return this.appointments.filter(appt =>
      appt.doctor?.doctorName?.toLowerCase().includes(search) ||
      appt.patient?.fullName?.toLowerCase().includes(search) ||
      appt.appointmentDate?.toLowerCase().includes(search) ||
      appt.appointmentTime?.toLowerCase().includes(search) ||
      appt.reason?.toLowerCase().includes(search)
    );
  }

  get paginatedAppointments(): any[] {
    const start = (this.currentPage - 1) * this.pageSize;
    return this.filteredAppointments.slice(start, start + this.pageSize);
  }

  get totalPages(): number {
    return Math.ceil(this.filteredAppointments.length / this.pageSize);
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages) this.currentPage++;
  }

  prevPage(): void {
    if (this.currentPage > 1) this.currentPage--;
  }

  cancelAppointment(appointmentId: number) {
    // ✅ SweetAlert2 Confirmation Dialog
    Swal.fire({
      title: 'Cancel Appointment?',
      text: "Are you sure you want to cancel this appointment? This action cannot be undone.",
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#dc3545', // Danger Red
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, cancel it!',
      cancelButtonText: 'Keep Appointment'
    }).then((result) => {
      if (result.isConfirmed) {
        
        // Show Loading state
        Swal.fire({
          title: 'Processing...',
          text: 'Cancelling your appointment, please wait.',
          allowOutsideClick: false,
          didOpen: () => {
            Swal.showLoading();
          }
        });

        this.appointmentService.cancelAppointment(appointmentId).subscribe({
          next: (res) => {
            // ✅ Success SweetAlert
            Swal.fire({
              icon: 'success',
              title: 'Cancelled!',
              text: 'Your appointment has been successfully cancelled.',
              timer: 2000,
              showConfirmButton: false
            });
            this.loadPatientAppointments(); 
          },
          error: (err) => {
            console.error("Cancellation error:", err);
            // ✅ Error SweetAlert
            Swal.fire({
              icon: 'error',
              title: 'Cancellation Failed',
              text: err.error?.message || "Something went wrong while trying to cancel the appointment.",
              confirmButtonColor: '#3b82f6'
            });
          }
        });
      }
    });
  }
}