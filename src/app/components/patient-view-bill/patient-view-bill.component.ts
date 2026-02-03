import { Component, OnInit, OnDestroy } from '@angular/core';
import { BillService } from '../../services/bill.service';
import { Bill } from '../../models/bill';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { BackButtonComponent } from '../shared/back-button/back-button.component';
import { FormsModule } from '@angular/forms';

declare var Razorpay: any;
declare var bootstrap: any;

@Component({
  selector: 'app-patient-view-bill',
  templateUrl: './patient-view-bill.component.html',
  styleUrls: ['./patient-view-bill.component.css'],
  standalone: true,
  imports: [CommonModule, BackButtonComponent, FormsModule]
})
export class PatientViewBillComponent implements OnInit, OnDestroy {
  bills: Bill[] = [];
  selectedBill: Bill | null = null;
  private modalInstance: any = null;

  constructor(
    private billService: BillService,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.loadBills();
  }

  ngOnDestroy(): void {
    if (this.modalInstance) {
      this.modalInstance.hide();
    }
  }

  loadBills(): void {
    this.billService.getBillsForLoggedInPatient().subscribe({
      next: (response) => {
        this.bills = response.data || response;
      },
      error: (err) => console.error('❌ Error loading bills:', err)
    });
  }

  openPaymentOptions(bill: Bill): void {
    this.selectedBill = bill;
    const modalElement = document.getElementById('paymentModal');
    if (modalElement) {
      this.modalInstance = new bootstrap.Modal(modalElement);
      this.modalInstance.show();
    }
  }

  payWithRazorpay(): void {
    if (!this.selectedBill) return;
    const bill = this.selectedBill;

    this.http.post<any>("http://localhost:8081/api/payments/create-order", {
      billId: bill.billId,
      amount: bill.totalAmount
    }).subscribe({
      next: (order) => {
        const options = {
          key: 'rzp_test_ONcTecOTfNR4YV',
          amount: order.amount,
          currency: order.currency,
          name: 'CityCare Hospital',
          description: `Payment for Bill #${bill.billId}`,
          order_id: order.id,
          handler: (response: any) => {
            // Close modal immediately on success
            if (this.modalInstance) this.modalInstance.hide();
            
            this.savePayment(
              response.razorpay_payment_id,
              response.razorpay_order_id,
              'PAID',
              bill.billId
            );
          },
          prefill: {
            name: bill.patient.fullName,
            contact: bill.patient.phone
          },
          theme: { color: '#0d6efd' }
        };

        const rzp = new Razorpay(options);
        rzp.open();
      },
      error: (err) => console.error('❌ Razorpay Order Error:', err)
    });
  }

  savePayment(paymentId: string, orderId: string, status: string, billId: number): void {
    const payment = {
      razorpayPaymentId: paymentId,
      razorpayOrderId: orderId,
      status: status,
      billId: billId
    };

    this.billService.savePaymentStatus(payment).subscribe({
      next: (res) => {
        console.log('✅ Payment status updated in backend');
        
        // Instant UI Update: Update the bill status in the local array
        const index = this.bills.findIndex(b => b.billId === billId);
        if (index !== -1) {
          this.bills[index].paymentStatus = 'PAID';
        }
        
        // Optional: Re-fetch from server to be 100% sure
        // this.loadBills(); 
      },
      error: (err) => console.error('❌ Error saving payment:', err)
    });
  }

  downloadInvoice(billId: number): void {
    this.billService.downloadInvoice(billId).subscribe({
      next: (response) => {
        const blob = new Blob([response], { type: 'application/pdf' });
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `invoice_${billId}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
      },
      error: (err) => console.error('❌ Error downloading invoice:', err)
    });
  }
}