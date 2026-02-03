import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { PatientService } from '../../../services/patient.service';
import { PrescriptionService } from '../../../services/prescription.service';
import { BillService } from '../../../services/bill.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from '../../shared/back-button/back-button.component';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-generate-bill',
  standalone: true,
  templateUrl: './generate-bill.component.html',
  styleUrls: ['./generate-bill.component.css'],
  imports: [CommonModule, ReactiveFormsModule, BackButtonComponent],
})
export class GenerateBillComponent implements OnInit {
  
  billForm!: FormGroup;
  patients: any[] = [];
  prescriptions: any[] = [];

  medicineCharges: number = 0;
  totalAmount: number = 0;

  constructor(
    private fb: FormBuilder,
    private patientService: PatientService,
    private prescriptionService: PrescriptionService,
    private billService: BillService,
    private http: HttpClient,
    private router: Router
  ) {}

  // ---------------------------------------------------------
  //                  ON INIT
  // ---------------------------------------------------------
  ngOnInit(): void {
    this.billForm = this.fb.group({
      patientId: [null, Validators.required],
      prescriptionId: [null, Validators.required],
      consultationFee: [null, [Validators.required, Validators.min(0)]],
    });

    // Load patients
    this.patientService.getAllPatients().subscribe({
      next: (res) => {
        this.patients = res; // backend returns array directly
      },
      error: () => {
        alert("Failed to load patient list.");
      },
    });

    // Auto-update total when consultation fee changes
    this.billForm.get("consultationFee")!.valueChanges.subscribe(() => {
      this.updateTotal();
    });
  }

  // ---------------------------------------------------------
  //             ON PATIENT SELECT → FETCH PRESCRIPTIONS
  // ---------------------------------------------------------
  onPatientChange(event: Event): void {
    const select = event.target as HTMLSelectElement;
    const patientId = Number(select.value);

    if (!patientId || isNaN(patientId)) {
      alert("Invalid patient selection");
      this.prescriptions = [];
      return;
    }

    this.http.get<any>(`http://localhost:8081/api/prescriptions/patient/${patientId}`)
      .subscribe({
        next: (res) => {
          this.prescriptions = res?.data ?? []; // unwrap backend wrapper
        },
        error: () => {
          alert("Failed to load prescriptions for this patient.");
        }
      });
  }

  // ---------------------------------------------------------
  //     ON PRESCRIPTION SELECT → FETCH FULL DETAILS
  // ---------------------------------------------------------
  onPrescriptionChange(event: Event): void {
    const select = event.target as HTMLSelectElement;
    const prescriptionId = Number(select.value);

    if (!prescriptionId || isNaN(prescriptionId)) {
      alert("Invalid prescription selected");
      this.medicineCharges = 0;
      this.totalAmount = 0;
      return;
    }

    this.http.get<any>(`http://localhost:8081/api/prescriptions/${prescriptionId}`)
      .subscribe({
        next: (res) => {
          const prescription = res?.data ?? res;

          let medsArray: any[] = [];

          const raw = prescription.medicinesJson ?? prescription.medicines;

          try {
            medsArray = Array.isArray(raw) ? raw : JSON.parse(raw ?? "[]");
          } catch {
            medsArray = [];
          }

          // Calculate medicine cost (sum of "price")
          const totalMed = medsArray.reduce((sum: number, m: any) => {
            const price = Number(m.price ?? 0);
            return sum + (isNaN(price) ? 0 : price);
          }, 0);

          this.medicineCharges = Number(totalMed.toFixed(2));

          this.updateTotal();
        },
        error: () => {
          alert("Failed to fetch prescription details.");
        }
      });
  }

  // ---------------------------------------------------------
  //                  UPDATE TOTAL AMOUNT
  // ---------------------------------------------------------
  updateTotal(): void {
    const fee = Number(this.billForm.value.consultationFee) || 0;
    const med = Number(this.medicineCharges) || 0;

    this.totalAmount = Number((fee + med).toFixed(2));
  }

  // ---------------------------------------------------------
  //                SUBMIT → GENERATE BILL
  // ---------------------------------------------------------
  onSubmit(): void {
    if (this.billForm.invalid) {
      alert("Please fill all fields correctly.");
      return;
    }

    const { patientId, prescriptionId, consultationFee } = this.billForm.value;

    this.billService.generateBill(patientId, prescriptionId, consultationFee)
      .subscribe({
        next: () => {
          alert(`✅ Bill generated successfully! Total: ₹${this.totalAmount}`);
          this.router.navigate(['/view-bills']);
        },
        error: () => {
          alert("Failed to generate bill.");
        }
      });
  }
}
