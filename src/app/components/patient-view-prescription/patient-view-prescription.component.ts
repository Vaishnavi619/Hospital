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
  currentPage: number = 1;
  pageSize: number = 5;
  searchText: string = '';

  constructor(
    private http: HttpClient,
    private prescriptionService: PrescriptionService
  ) {}

  ngOnInit(): void {
    this.loadPrescriptions();
  }

  // ✅ Fetch prescriptions for logged-in patient
  loadPrescriptions(): void {
    this.prescriptionService.getPrescriptionsForLoggedInPatient().subscribe({
      next: (response) => {
        console.log("✅ Loaded patient prescriptions:", response);
        this.prescriptions = (response.data || []).map((p: any) => {
          // ✅ Parse medicinesJson into an array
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

  // ✅ Search
  get filteredPrescriptions(): any[] {
    const search = this.searchText.toLowerCase();
    return this.prescriptions.filter(p =>
      p.diagnosis?.toLowerCase().includes(search) ||
      p.date?.toLowerCase().includes(search) ||
      p.appointment?.doctor?.fullName?.toLowerCase().includes(search)
    );
  }

  // ✅ Pagination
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
}
