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
  currentPage: number = 1;
  pageSize: number = 5;
  searchText: string = '';

  constructor(
    private http: HttpClient,
    private prescriptionService: PrescriptionService
  ) {}

  ngOnInit(): void {
  this.fetchPrescriptions(); // ✅ Always fetch fresh data when the page loads
}

// ✅ Move API call here (so it can be reused after update/delete)
fetchPrescriptions(): void {
  this.prescriptionService.getPrescriptionsForLoggedInDoctor().subscribe({
    next: (response: any) => {
      console.log("✅ Doctor prescriptions loaded:", response);
      this.prescriptions = (response.data || []).map((p: any) => {
        if (p.medicinesJson) {
          try {
            p.medicines = JSON.parse(p.medicinesJson);
          } catch {
            p.medicines = [];
          }
        } else {
          p.medicines = [];
        }
        return p;
      });
    },
    error: (err) => {
      console.error("❌ Error loading prescriptions:", err);
    }
  });
}


  get filteredPrescriptions(): any[] {
    const search = this.searchText.toLowerCase();
    return this.prescriptions.filter(p =>
      p.diagnosis?.toLowerCase().includes(search) ||
      p.date?.toLowerCase().includes(search) ||
      p.appointment?.patient?.fullName?.toLowerCase().includes(search)
    );
  }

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

  deletePrescription(prescriptionId: number): void {
    if (confirm('Are you sure you want to delete this prescription?')) {
      this.http.delete(`http://localhost:8081/api/prescriptions/${prescriptionId}`).subscribe({
        next: () => {
          alert('✅ Prescription deleted successfully!');
          window.location.reload();
        },
        error: (error: HttpErrorResponse) => {
          console.error('❌ Delete error:', error);
          if (error.status === 403) {
            alert('❌ You cannot delete this prescription, bill is generated for it.');
          } else {
            alert('❌ Failed to delete prescription. Please try again.');
          }
        }
      });
    }
  }
}
