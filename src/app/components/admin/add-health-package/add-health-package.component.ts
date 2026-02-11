import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HealthPackageService } from '../../../services/health-package.service';
import { Router } from '@angular/router';
import Swal from 'sweetalert2'; // ✅ Ensure sweetalert2 is installed

@Component({
  selector: 'app-add-health-package',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './add-health-package.component.html',
  styleUrls: ['./add-health-package.component.css']
})
export class AddHealthPackageComponent {

  packageData = {
    packageName: '',
    actualPrice: null,
    offerPrice: null,
    testsInput: '' // comma separated
  };

  constructor(
    private healthPackageService: HealthPackageService, 
    private router: Router
  ) {}

  submit(): void {
    // Basic validation check
    if (!this.packageData.packageName || !this.packageData.actualPrice || !this.packageData.offerPrice) {
      Swal.fire({
        icon: 'warning',
        title: 'Missing Fields',
        text: 'Please fill in all required fields.',
        confirmButtonColor: '#0d6efd'
      });
      return;
    }

    const payload = {
      packageName: this.packageData.packageName,
      actualPrice: this.packageData.actualPrice,
      offerPrice: this.packageData.offerPrice,
      testsIncluded: this.packageData.testsInput
        ? this.packageData.testsInput.split(',').map(t => t.trim()).filter(t => t !== "")
        : []
    };

    // Show loading state
    Swal.fire({
      title: 'Processing...',
      text: 'Adding your new health package',
      allowOutsideClick: false,
      didOpen: () => {
        Swal.showLoading();
      }
    });

    this.healthPackageService.addHealthPackage(payload).subscribe({
      next: () => {
        Swal.fire({
          icon: 'success',
          title: 'Successfully Added!',
          text: 'Health package has been saved to the inventory.',
          timer: 2000,
          showConfirmButton: false
        }).then(() => {
          this.router.navigate(['/admin/health-packages/view']);
        });
      },
      error: (err) => {
        console.error(err);
        Swal.fire({
          icon: 'error',
          title: 'Submission Failed',
          text: 'There was an error adding the health package. Please try again.',
          confirmButtonColor: '#d33'
        });
      }
    });
  }
}