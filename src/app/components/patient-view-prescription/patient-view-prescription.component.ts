import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { PrescriptionService } from '../../services/prescription.service';
import { BackButtonComponent } from '../shared/back-button/back-button.component';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-patient-view-prescription',
  standalone: true,
  imports: [CommonModule, BackButtonComponent, FormsModule],
  templateUrl: './patient-view-prescription.component.html',
  styleUrls: ['./patient-view-prescription.component.css']
})
export class PatientViewPrescriptionComponent implements OnInit {

  prescriptions: any[] = [];

  currentPage = 1;
  pageSize = 5;
  searchText = '';

  // Review Modal
  showReviewModal = false;
  rating = 0;
  comment = '';
  selectedAppointmentId = 0;

  constructor(
    private http: HttpClient,
    private prescriptionService: PrescriptionService
  ) {}

  ngOnInit(): void {
    this.loadPrescriptions();
  }

  // Load data
loadPrescriptions(): void {

  this.prescriptionService
    .getPrescriptionsForLoggedInPatient()
    .subscribe({

      next: (res) => {

        this.prescriptions = (res.data || []).map((p: any) => {

          // ✅ Parse medicines
          try {
            p.medicines = p.medicinesJson
              ? JSON.parse(p.medicinesJson)
              : [];
          } catch {
            p.medicines = [];
          }

          return p;
        });

        // 🔴 ADD THIS LINE EXACTLY HERE
        console.log('FINAL prescriptions used in UI:', this.prescriptions);
      },

      error: (err) => {
        console.error('Load error', err);
      }

    });
}

  // Search
  get filteredPrescriptions(): any[] {

    const s = this.searchText.toLowerCase();

    return this.prescriptions.filter(p =>
      p.diagnosis?.toLowerCase().includes(s) ||
      p.date?.toLowerCase().includes(s)
    );
  }

  // Pagination
  get paginatedPrescriptions(): any[] {

    const start = (this.currentPage-1)*this.pageSize;

    return this.filteredPrescriptions
      .slice(start, start + this.pageSize);
  }

  get totalPages(): number {

    return Math.ceil(
      this.filteredPrescriptions.length / this.pageSize
    );
  }

  nextPage() {
    if (this.currentPage < this.totalPages)
      this.currentPage++;
  }

  prevPage() {
    if (this.currentPage > 1)
      this.currentPage--;
  }

  // Enable review
canReview(p: any): boolean {

  // Safety checks
  if (!p) return false;
  if (!p.appointment) return false;

  // Appointment must be COMPLETED
  if (p.appointment.status !== 'COMPLETED') {
    return false;
  }

  // Optional: block if review already exists
  if (p.reviewStatus === 'APPROVED' || p.reviewStatus === 'PENDING') {
    return false;
  }

  return true;
}



  // Open modal
 openReviewModal(appointmentId: number | undefined) {
  console.log('Appointment ID received:', appointmentId);
  if (!appointmentId) {
    alert('Appointment ID not found');
    return;
  }
  this.selectedAppointmentId = appointmentId;
  this.showReviewModal = true;
}


  closeModal() {

    this.showReviewModal = false;
    this.rating = 0;
    this.comment = '';
  }

  // Submit review
submitReview() {

  if (this.rating === 0 || !this.comment.trim()) {
    alert('Please give rating and comment');
    return;
  }

  if (!this.selectedAppointmentId) {
    alert('Appointment ID missing');
    return;
  }

  const token = localStorage.getItem('token'); // 🔴 verify key

  console.log('JWT from storage:', token);

  if (!token) {
    alert('JWT not found. Please login again.');
    return;
  }

  const payload = {
    rating: this.rating,
    comment: this.comment.trim()
  };

  this.http.post(
    `http://localhost:8081/api/reviews/${this.selectedAppointmentId}`,
    payload,
    {
      headers: {
        Authorization: `Bearer ${token}`
      }
    }
  ).subscribe({
    next: () => {
      alert('✅ Review submitted for approval');
      this.closeModal();
      this.loadPrescriptions();
    },
    error: (err) => {
      console.error('Review Error:', err);
      alert('❌ ' + (err?.error || 'Forbidden'));
    }
  });
}




}
