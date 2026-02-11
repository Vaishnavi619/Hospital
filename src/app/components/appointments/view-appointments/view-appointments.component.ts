import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AppointmentService } from '../../../services/appointment.service';
import { FormsModule } from '@angular/forms';
import { BackButtonComponent } from '../../shared/back-button/back-button.component';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  standalone: true,
  selector: 'app-view-appointment',
  templateUrl: './view-appointments.component.html',
  styleUrls: ['./view-appointments.component.css'],
  imports: [CommonModule, FormsModule, BackButtonComponent]
})
export class ViewAppointmentComponent implements OnInit {

  appointments: any[] = [];
  page: number = 1;
  pageSize: number = 6;
  searchText: string = '';

  constructor(
    private http: HttpClient,
    private router: Router,
    private appointmentService: AppointmentService
  ) {}

  ngOnInit(): void {
    this.loadAppointments();
  }

  loadAppointments(): void {
    this.appointmentService.getAllAppointments().subscribe({
      next: (res) => {
        this.appointments = (res.data || []).map((appt: any) => ({
          ...appt,
          calling: false,
          called: false
        }));
      },
      error: (err) => {
        console.error('Error fetching appointments', err);
        Swal.fire({
          icon: 'error',
          title: 'Fetch Error',
          text: 'Unable to load appointments at this time.',
          confirmButtonColor: '#3b82f6'
        });
      }
    });
  }

  getStatusBadgeClass(status: string): string {
    switch (status?.toUpperCase()) {
      case 'APPROVED': return 'bg-success';
      case 'PENDING': return 'bg-warning text-dark';
      case 'REJECTED': return 'bg-danger';
      case 'CANCELLED': return 'bg-secondary';
      default: return 'bg-light text-dark';
    }
  }

  getDaysLeft(date: string): number {
    const today = new Date();
    const apptDate = new Date(date);
    today.setHours(0, 0, 0, 0);
    apptDate.setHours(0, 0, 0, 0);
    const diff = apptDate.getTime() - today.getTime();
    return Math.ceil(diff / (1000 * 60 * 60 * 24));
  }

  startCall(appt: any) {
    appt.calling = true;
  }

  endCall(appt: any) {
    appt.calling = false;
    appt.called = true;
  }

  get filteredAppointments(): any[] {
    const search = this.searchText.toLowerCase();
    return this.appointments.filter(appt => {
      const apptDate = new Date(appt.appointmentDate);
      const today = new Date();
      today.setHours(0, 0, 0, 0);
      apptDate.setHours(0, 0, 0, 0);
      const isActive = apptDate >= today;

      return isActive && (
        appt.doctor?.doctorName?.toLowerCase().includes(search) ||
        appt.patient?.fullName?.toLowerCase().includes(search) ||
        appt.appointmentDate?.toLowerCase().includes(search) ||
        appt.reason?.toLowerCase().includes(search)
      );
    });
  }

  get paginatedAppointments() {
    const start = (this.page - 1) * this.pageSize;
    return this.filteredAppointments.slice(start, start + this.pageSize);
  }

  get totalPages(): number {
    return Math.ceil(this.filteredAppointments.length / this.pageSize);
  }

  onEdit(id: number): void {
    this.router.navigate(['/update-appointment', id]);
  }

  onDelete(id: number): void {
    Swal.fire({
      title: 'Are you sure?',
      text: "You won't be able to revert this appointment!",
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#d33',
      cancelButtonColor: '#3085d6',
      confirmButtonText: 'Yes, delete it!'
    }).then((result) => {
      if (result.isConfirmed) {
        this.appointmentService.deleteAppointment(id).subscribe({
          next: () => {
            Swal.fire('Deleted!', 'Appointment has been removed.', 'success');
            this.loadAppointments();
          },
          error: () => Swal.fire('Error', 'Cannot delete: Record is in use.', 'error')
        });
      }
    });
  }

  approve(id: number) {
    Swal.fire({
      title: 'Approve Appointment?',
      text: "Confirming this will notify the patient.",
      icon: 'question',
      showCancelButton: true,
      confirmButtonColor: '#28a745',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, approve it'
    }).then((result) => {
      if (result.isConfirmed) {
        this.appointmentService.approveAppointment(id).subscribe({
          next: () => {
            Swal.fire({
              icon: 'success',
              title: 'Approved!',
              text: 'Appointment marked as approved.',
              timer: 1500,
              showConfirmButton: false
            });
            this.loadAppointments();
          },
          error: () => Swal.fire('Error', 'Approval failed.', 'error')
        });
      }
    });
  }

  reject(id: number) {
    Swal.fire({
      title: 'Reject Appointment?',
      text: "Please provide a reason later or confirm rejection now.",
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#dc3545',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, reject it'
    }).then((result) => {
      if (result.isConfirmed) {
        this.appointmentService.rejectAppointment(id).subscribe({
          next: () => {
            Swal.fire('Rejected', 'The appointment has been rejected.', 'info');
            this.loadAppointments();
          },
          error: () => Swal.fire('Error', 'Rejection failed.', 'error')
        });
      }
    });
  }

  goToHistory() {
    this.router.navigate(['/appointments/history']);
  }
}