import { Component, OnInit } from '@angular/core';
import { MedicineService } from '../../services/medicine.service';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { BackButtonComponent } from '../../components/shared/back-button/back-button.component';
import { FormsModule } from '@angular/forms';
import { Medicine } from '../../models/medicine';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-view-medicines',
  standalone: true,
  imports: [CommonModule, RouterModule, BackButtonComponent, FormsModule],
  templateUrl: './view-medicines.component.html',
  styleUrls: ['./view-medicines.component.css']
})
export class ViewMedicinesComponent implements OnInit {

  medicines: Medicine[] = [];
  filteredMedicines: Medicine[] = [];
  paginatedMedicines: Medicine[] = [];

  searchText = '';
  page = 1;
  pageSize = 15;
  totalPages = 0;

  private searchTimeout: any;

  constructor(private medicineService: MedicineService) {}

  ngOnInit(): void {
    this.loadAllMedicines();
  }

  loadAllMedicines(): void {
    this.medicineService.getAllMedicines().subscribe({
      next: (res) => {
        this.medicines = res ?? [];
        this.filteredMedicines = [...this.medicines];
        this.setupPagination();
      },
      error: (err) => {
        console.error('Error loading medicines', err);
        Swal.fire('Error', 'Failed to load medicine inventory.', 'error');
      }
    });
  }

  onSearch(): void {
    clearTimeout(this.searchTimeout);
    this.page = 1;

    if (!this.searchText || this.searchText.trim().length < 2) {
      this.filteredMedicines = [...this.medicines];
      this.setupPagination();
      return;
    }

    this.searchTimeout = setTimeout(() => {
      this.medicineService.searchMedicines(this.searchText.trim()).subscribe({
        next: (res: Medicine[]) => {
          this.filteredMedicines = res ?? [];
          this.setupPagination();
        },
        error: (err) => {
          console.error('Search failed', err);
        }
      });
    }, 300);
  }

  setupPagination(): void {
    this.totalPages = Math.ceil(this.filteredMedicines.length / this.pageSize);
    this.updatePaginatedData();
  }

  updatePaginatedData(): void {
    const start = (this.page - 1) * this.pageSize;
    const end = start + this.pageSize;
    this.paginatedMedicines = this.filteredMedicines.slice(start, end);
  }

  goToPage(pageNumber: number): void {
    if (pageNumber < 1 || pageNumber > this.totalPages) return;
    this.page = pageNumber;
    this.updatePaginatedData();
  }

  deleteMedicine(id: number): void {
    // ✅ Custom SweetAlert Delete Confirmation
    Swal.fire({
      title: 'Remove Medicine?',
      text: "You won't be able to revert this action!",
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#d33',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, delete it!'
    }).then((result) => {
      if (result.isConfirmed) {
        this.medicineService.deleteMedicine(id).subscribe({
          next: () => {
            Swal.fire({
              icon: 'success',
              title: 'Deleted!',
              text: 'Medicine has been removed.',
              timer: 1500,
              showConfirmButton: false
            });
            this.loadAllMedicines();
          },
          error: (err) => {
            Swal.fire('Failed', 'Could not delete medicine. It might be linked to existing prescriptions.', 'error');
          }
        });
      }
    });
  }
}