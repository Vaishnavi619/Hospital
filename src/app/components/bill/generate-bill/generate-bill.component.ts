import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { PatientService } from '../../../services/patient.service';
import { BillService } from '../../../services/bill.service';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from '../../shared/back-button/back-button.component';
import { HttpClient } from '@angular/common/http';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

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

  medicineCharges = 0;
  totalAmount = 0;

  constructor(
    private fb: FormBuilder,
    private patientService: PatientService,
    private billService: BillService,
    private http: HttpClient,
    private router: Router
  ) {}

  // --------------------------------------------------
  // INIT
  // --------------------------------------------------
  ngOnInit(): void {

    this.billForm = this.fb.group({
      patientId: [null, Validators.required],
      prescriptionId: [null, Validators.required],
      consultationFee: [0, [Validators.required, Validators.min(0)]],
    });

    // Load patients
    this.patientService.getAllPatients().subscribe({
      next: (res) => this.patients = res,
      error: () => {
        Swal.fire({ icon: 'error', title: 'Fetch Error', text: 'Failed to load patients list.', confirmButtonColor: '#3b82f6' });
      }
    });

    // 🔥 Update total when consultation fee changes
    this.billForm.get('consultationFee')!
      .valueChanges.subscribe(() => this.updateTotal());
  }

  // --------------------------------------------------
  // PATIENT CHANGE → LOAD PRESCRIPTIONS
  // --------------------------------------------------
  onPatientChange(event: Event): void {

    const patientId = Number((event.target as HTMLSelectElement).value);

    this.prescriptions = [];
    this.resetAmounts();
    this.billForm.patchValue({ prescriptionId: null });

    if (!patientId) return;

    this.http
      .get<any>(`http://localhost:8081/api/prescriptions/patient/${patientId}`)
      .subscribe({
        next: (res) => {
          this.prescriptions = res?.data ?? [];
          if (this.prescriptions.length === 0) {
            Swal.fire({ icon: 'info', title: 'No Prescriptions', text: 'This patient has no active prescriptions for billing.', confirmButtonColor: '#3b82f6' });
          }
        },
        error: () => {
          Swal.fire({ icon: 'error', title: 'Error', text: 'Failed to load prescriptions for this patient.', confirmButtonColor: '#3b82f6' });
        }
      });
  }

  // --------------------------------------------------
  // PRESCRIPTION CHANGE → PREVIEW MEDICINE CHARGES
  // --------------------------------------------------
  onPrescriptionChange(event: Event): void {

    const prescriptionId = Number((event.target as HTMLSelectElement).value);
    this.resetAmounts();

    if (!prescriptionId) return;

    this.http.post<any>(`http://localhost:8081/api/bills/preview/${prescriptionId}`, {}).subscribe({
      next: (res) => {
        this.medicineCharges = res.data;
        this.updateTotal();
      },
      error: () => {
        Swal.fire({ icon: 'error', title: 'Calculation Error', text: 'Failed to calculate medicine charges.', confirmButtonColor: '#3b82f6' });
      }
    });
  }

  // --------------------------------------------------
  // UPDATE TOTAL
  // --------------------------------------------------
  updateTotal(): void {
    const fee = Number(this.billForm.value.consultationFee) || 0;
    this.totalAmount = this.medicineCharges + fee;
  }

  // --------------------------------------------------
  // SUBMIT → FINAL BILL GENERATION
  // --------------------------------------------------
  onSubmit(): void {

    if (this.billForm.invalid) {
      Swal.fire({ icon: 'warning', title: 'Missing Info', text: 'Please select a patient, prescription, and fee.', confirmButtonColor: '#3b82f6' });
      return;
    }

    const { patientId, prescriptionId, consultationFee } = this.billForm.value;

    // Show Loading
    Swal.fire({
      title: 'Generating Bill...',
      text: 'Finalizing calculations and creating invoice.',
      allowOutsideClick: false,
      didOpen: () => { Swal.showLoading(); }
    });

    this.billService
      .generateBill(patientId, prescriptionId, consultationFee)
      .subscribe({
        next: (res: any) => {
          const bill = res.data;
          this.medicineCharges = bill.medicineCharges;
          this.totalAmount = bill.totalAmount;

          Swal.fire({
            icon: 'success',
            title: 'Bill Generated!',
            html: `<div style="text-align: left; padding-left: 15px;">
                    <p>Bill ID: <b>#${bill.billId || ''}</b></p>
                    <p>Total Amount: <b style="color: #28a745; font-size: 1.2rem;">₹${bill.totalAmount}</b></p>
                   </div>`,
            confirmButtonText: 'View All Bills',
            confirmButtonColor: '#3b82f6'
          }).then(() => {
            this.router.navigate(['/view-bills']);
          });
        },
        error: () => {
          Swal.fire({ icon: 'error', title: 'Generation Failed', text: 'Something went wrong while generating the final bill.', confirmButtonColor: '#3b82f6' });
        }
      });
  }

  // --------------------------------------------------
  // HELPERS
  // --------------------------------------------------
  private resetAmounts(): void {
    this.medicineCharges = 0;
    this.totalAmount = 0;
  }
}