import { Component } from '@angular/core';
import { HttpClient, HttpEvent, HttpEventType } from '@angular/common/http';
import { RouterModule } from '@angular/router';
import { MedicineService } from '../../services/medicine.service';
import { BackButtonComponent } from '../../components/shared/back-button/back-button.component';
import { CommonModule, NgFor } from '@angular/common';

@Component({
  selector: 'app-medicine-dashboard',
  templateUrl: './medicine-dashboard.component.html',
  styleUrls: ['./medicine-dashboard.component.css'],
  imports:[RouterModule,BackButtonComponent,CommonModule]
})
export class MedicineDashboardComponent {
  uploadProgress: number = 0;
  uploading: boolean = false;
  constructor(private http: HttpClient,private medicineService:MedicineService) {}

  triggerFileInput() {
    const input = document.getElementById('fileInput') as HTMLInputElement;
    if (input) {
      input.click();
    }
  }

  onFileSelected(event: any) {
    const file: File = event.target.files[0];
    if (!file) return;

    this.uploading = true;
    this.uploadProgress = 0;

    this.medicineService.uploadMedicines(file).subscribe({
      next: (event: HttpEvent<any>) => {
        if (event.type === HttpEventType.UploadProgress && event.total) {
          this.uploadProgress = Math.round((100 * event.loaded) / event.total);
        } else if (event.type === HttpEventType.Response) {
          this.uploading = false;
          alert(event.body?.data || '✅ Upload complete.');
        }
      },
      error: (err) => {
        this.uploading = false;
        let errorMsg = '❌ Upload failed.';
        if (err?.error?.data) {
          errorMsg += '\n' + err.error.data;
        }
        alert(errorMsg);
      }
    });
  }
}
