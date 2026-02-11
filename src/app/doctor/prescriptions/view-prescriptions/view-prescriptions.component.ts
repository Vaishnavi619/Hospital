import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { RouterModule } from '@angular/router';
import { CommonModule } from '@angular/common';
import { PrescriptionService } from '../../../services/prescription.service';
import { BackButtonComponent } from '../../../components/shared/back-button/back-button.component';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-view-prescriptions',
  standalone: true,
  imports: [CommonModule, RouterModule, BackButtonComponent, FormsModule],
  templateUrl: './view-prescriptions.component.html',
  styleUrls: ['./view-prescriptions.component.css']
})
export class ViewPrescriptionsComponent implements OnInit {

  prescriptions: any[] = [];
  currentPage = 1;
  pageSize = 5;
  searchText = '';

  constructor(
    private http: HttpClient,
    private prescriptionService: PrescriptionService
  ) {}

  ngOnInit(): void {
    this.fetchPrescriptions();
  }

  // 🔁 Fetch prescriptions based on role
  fetchPrescriptions(): void {

    const role = localStorage.getItem('role');
    let apiCall;

    if (role === 'ADMIN' || role === 'SUPER_ADMIN' || role === 'RECEPTIONIST') {
      apiCall = this.prescriptionService.getAllPrescriptions();
    }
    else if (role === 'DOCTOR') {
      apiCall = this.prescriptionService.getPrescriptionsForLoggedInDoctor();
    }
    else if (role === 'PATIENT') {
      apiCall = this.prescriptionService.getPrescriptionsForLoggedInPatient();
    }
    else {
      console.error('Unknown role');
      return;
    }

    apiCall.subscribe({
      next: (response: any) => {
        this.prescriptions = (response.data || []).map((p: any) => {

          // ✅ Parse medicinesJson safely
          try {
            p.medicines = p.medicinesJson
              ? JSON.parse(p.medicinesJson)
              : [];
          } catch {
            p.medicines = [];
          }

          // ✅ Backward compatibility (old JSON)
          p.medicines.forEach((m: any) => {
            m.noon = m.noon ?? m.afternoon ?? false;
            m.evening = m.evening ?? m.night ?? false;
            p.medicines.forEach((m: any) => {

  // backward compatibility for schedule
  m.noon = m.noon ?? m.afternoon ?? false;
  m.evening = m.evening ?? m.night ?? false;

  // DO NOT force 0
  if (m.durationDays === undefined || m.durationDays === null) {
    m.durationDays = '-';
  }

  if (m.quantity === undefined || m.quantity === null) {
    m.quantity = '-';
  }
});

          });

          return p;
        });
      },
      error: err => console.error('❌ Error loading prescriptions:', err)
    });
  }

  // 🔍 Search
  get filteredPrescriptions(): any[] {
    const search = this.searchText.toLowerCase();
    return this.prescriptions.filter(p =>
      p.diagnosis?.toLowerCase().includes(search) ||
      p.date?.toLowerCase().includes(search) ||
      p.appointment?.patient?.fullName?.toLowerCase().includes(search)
    );
  }

  // 📄 Pagination
  get paginatedPrescriptions(): any[] {
    const start = (this.currentPage - 1) * this.pageSize;
    return this.filteredPrescriptions.slice(start, start + this.pageSize);
  }

  get totalPages(): number {
    return Math.ceil(this.filteredPrescriptions.length / this.pageSize);
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages) this.currentPage++;
  }

  prevPage(): void {
    if (this.currentPage > 1) this.currentPage--;
  }

  // 🗑 Delete
  deletePrescription(prescriptionId: number): void {
    if (!confirm('Are you sure you want to delete this prescription?')) return;

    this.http.delete(`http://localhost:8081/api/prescriptions/${prescriptionId}`)
      .subscribe({
        next: () => {
          alert('✅ Prescription deleted successfully!');
          this.fetchPrescriptions(); // refresh
        },
        error: (error: HttpErrorResponse) => {
          console.error('❌ Delete error:', error);
          if (error.status === 403) {
            alert('❌ Cannot delete. Bill already generated.');
          } else {
            alert('❌ Failed to delete prescription.');
          }
        }
      });
  }
}
