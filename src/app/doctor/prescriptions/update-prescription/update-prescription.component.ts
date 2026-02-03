import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormArray, FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { NgSelectModule } from '@ng-select/ng-select';
import { BackButtonComponent } from '../../../components/shared/back-button/back-button.component';

@Component({
  selector: 'app-update-prescription',
  standalone: true,
  imports: [
    CommonModule, 
    ReactiveFormsModule, 
    HttpClientModule, 
    NgSelectModule, 
    BackButtonComponent
  ],
  templateUrl: './update-prescription.component.html',
  styleUrls: ['./update-prescription.component.css']
})
export class UpdatePrescriptionComponent implements OnInit {
  prescriptionForm!: FormGroup;
  prescriptionId!: number;
  medicineList: any[] = [];

  constructor(
    private route: ActivatedRoute,
    private fb: FormBuilder,
    private http: HttpClient,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.prescriptionId = Number(this.route.snapshot.params['prescriptionId']);

    this.prescriptionForm = this.fb.group({
      diagnosis: ['', Validators.required],
      date: ['', Validators.required],
      medicines: this.fb.array([])
    });

    this.loadMedicines();
    this.loadPrescription();
  }

  get medicines(): FormArray {
    return this.prescriptionForm.get('medicines') as FormArray;
  }

  // Load all medicines for the searchable dropdown
  loadMedicines(): void {
    this.http.get<any>('http://localhost:8081/api/medicines').subscribe({
      next: (res) => {
        this.medicineList = res.data || res;
      },
      error: (err) => console.error('Error fetching medicines', err)
    });
  }

  // Load existing prescription data
  loadPrescription(): void {
    this.http.get<any>(`http://localhost:8081/api/prescriptions/${this.prescriptionId}`).subscribe({
      next: (res) => {
        const p = res.data;
        this.prescriptionForm.patchValue({
          diagnosis: p.diagnosis,
          date: p.date
        });

        const meds = p.medicinesJson ? JSON.parse(p.medicinesJson) : [];
        meds.forEach((m: any) => {
          this.medicines.push(this.createMedicineGroup(m));
        });
      },
      error: (err) => console.error('Error loading prescription', err)
    });
  }

  // Helper to create medicine rows with validation
  createMedicineGroup(med?: any): FormGroup {
    return this.fb.group({
      medicineId: [med?.medicineId || '', Validators.required],
      medicineName: [med?.medicineName || ''],
      // Added Validators.max(30) to dosage
      dosage: [
        med?.dosage || '', 
        [Validators.required, Validators.min(1), Validators.max(30)]
      ],
      morning: [med?.morning || false],
      afternoon: [med?.afternoon || false],
      night: [med?.night || false],
      price: [med?.price || 0]
    });
  }

  addMedicine() {
    this.medicines.push(this.createMedicineGroup());
  }

  removeMedicine(index: number) {
    this.medicines.removeAt(index);
  }

  // Triggered when a medicine is selected from ng-select
  onMedicineSelected(index: number) {
    const medId = this.medicines.at(index).get('medicineId')?.value;
    if (!medId) return;

    this.http.get<any>(`http://localhost:8081/api/medicines/${medId}`).subscribe({
      next: (res) => {
        const medicine = res.data || res;
        this.medicines.at(index).patchValue({
          medicineName: medicine.name,
          // If your backend uses medicinePrice instead of price, update accordingly
          price: medicine.price || medicine.medicinePrice || 0 
        });
      },
      error: (err) => console.error('Failed to fetch medicine:', err)
    });
  }

  onSubmit(): void {
    if (this.prescriptionForm.invalid) {
      alert('Please correct the errors in the form (check dosage limits).');
      return;
    }

    const formValue = this.prescriptionForm.value;
    const payload = {
      diagnosis: formValue.diagnosis,
      date: formValue.date,
      medicinesJson: JSON.stringify(formValue.medicines)
    };

    this.http.put(
      `http://localhost:8081/api/prescriptions/${this.prescriptionId}`,
      payload
    ).subscribe({
      next: () => {
        alert('✅ Prescription updated successfully!');
        this.router.navigate(['/doctor/prescriptions/view']);
      },
      error: (err) => {
        console.error('❌ Update failed:', err);
        alert('Failed to update prescription.');
      }
    });
  }
}