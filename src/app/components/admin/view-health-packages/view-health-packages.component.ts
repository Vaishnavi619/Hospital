import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HealthPackageService } from '../../../services/health-package.service';
import { HealthPackage } from '../../../models/health-package.model';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-view-health-packages',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './view-health-packages.component.html',
  styleUrls: ['./view-health-packages.component.css']
})
export class ViewHealthPackagesComponent implements OnInit {

  packages: HealthPackage[] = [];

  constructor(private service: HealthPackageService) {}

  ngOnInit(): void {
    this.loadPackages();
  }

  loadPackages(): void {
    this.service.getAllPackagesForAdmin().subscribe({
      next: (data: HealthPackage[]) => {
        this.packages = data;
      },
      error: () => {
        this.showToast('error', 'Failed to load health packages');
      }
    });
  }

  disablePackage(packageId: number): void {
    Swal.fire({
      title: 'Deactivate Package?',
      text: "This package will be hidden from users immediately.",
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#d33',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, disable it'
    }).then((result) => {
      if (result.isConfirmed) {
        this.service.disablePackage(packageId).subscribe({
          next: () => {
            this.showToast('success', 'Package disabled successfully');
            this.loadPackages();
          },
          error: () => this.showToast('error', 'Failed to disable package')
        });
      }
    });
  }

  enablePackage(packageId: number): void {
    this.service.enablePackage(packageId).subscribe({
      next: () => {
        this.showToast('success', 'Package enabled and live!');
        this.loadPackages();
      },
      error: () => this.showToast('error', 'Failed to enable package')
    });
  }

  // ✅ Reusable Toast Helper
  private showToast(icon: 'success' | 'error' | 'warning', title: string) {
    const Toast = Swal.mixin({
      toast: true,
      position: 'top-end',
      showConfirmButton: false,
      timer: 3000,
      timerProgressBar: true,
      didOpen: (toast) => {
        toast.onmouseenter = Swal.stopTimer;
        toast.onmouseleave = Swal.resumeTimer;
      }
    });
    Toast.fire({ icon, title });
  }
}