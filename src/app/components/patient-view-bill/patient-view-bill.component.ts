import { Component, OnInit, OnDestroy } from '@angular/core';
import { BillService } from '../../services/bill.service';
import { Bill } from '../../models/bill';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { BackButtonComponent } from '../shared/back-button/back-button.component';
import { FormsModule } from '@angular/forms';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

declare var Razorpay: any;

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

  constructor(
    private billService: BillService,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.loadBills();
  }

  ngOnDestroy(): void {}

  loadBills(): void {
    this.billService.getBillsForLoggedInPatient().subscribe({
      next: (response) => {
        this.bills = response.data || response;
      },
      error: (err) => {
        console.error('❌ Error loading bills:', err);
        Swal.fire('Error', 'Failed to load billing records', 'error');
      }
    });
  }

  // ✅ Replaced Bootstrap Modal with SweetAlert for Payment Confirmation
  openPaymentOptions(bill: Bill): void {
    this.selectedBill = bill;
    
    Swal.fire({
      title: 'Proceed to Payment',
      html: `
        <div class="p-3">
          <p class="text-muted">Invoice for Bill <b>#${bill.billId}</b></p>
          <h2 class="fw-bold text-primary">₹${bill.totalAmount.toFixed(2)}</h2>
          <hr>
          <p class="small text-muted"><i class="bi bi-shield-lock-fill me-1"></i> Secure payment powered by Razorpay</p>
        </div>
      `,
      showCancelButton: true,
      confirmButtonText: 'Pay Now',
      confirmButtonColor: '#0d6efd',
      cancelButtonText: 'Cancel',
      reverseButtons: true
    }).then((result) => {
      if (result.isConfirmed) {
        this.payWithRazorpay();
      }
    });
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
            Swal.fire({ title: 'Processing...', allowOutsideClick: false, didOpen: () => Swal.showLoading() });
            this.savePayment(response.razorpay_payment_id, response.razorpay_order_id, 'PAID', bill.billId);
          },
          prefill: { name: bill.patient.fullName, contact: bill.patient.phone },
          theme: { color: '#0d6efd' }
        };
        const rzp = new Razorpay(options);
        rzp.open();
      },
      error: (err) => {
        console.error('❌ Razorpay Order Error:', err);
        Swal.fire('Error', 'Could not initialize payment. Try again.', 'error');
      }
    });
  }

  savePayment(paymentId: string, orderId: string, status: string, billId: number): void {
    const payment = { razorpayPaymentId: paymentId, razorpayOrderId: orderId, status: status, billId: billId };

    this.billService.savePaymentStatus(payment).subscribe({
      next: () => {
        const index = this.bills.findIndex(b => b.billId === billId);
        if (index !== -1) this.bills[index].paymentStatus = 'PAID';
        
        Swal.fire({ icon: 'success', title: 'Payment Successful', text: 'Thank you! Your bill has been settled.', timer: 2500, showConfirmButton: false });
      },
      error: (err) => {
        console.error('❌ Error saving payment:', err);
        Swal.fire('System Error', 'Payment was successful but we couldn\'t update the status. Please contact support.', 'warning');
      }
    });
  }

  downloadInvoice(billId: number): void {
    Swal.fire({ title: 'Generating Invoice...', timerProgressBar: true, didOpen: () => Swal.showLoading() });
    
    this.billService.downloadInvoice(billId).subscribe({
      next: (response) => {
        const blob = new Blob([response], { type: 'application/pdf' });
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `invoice_${billId}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
        Swal.close();
      },
      error: (err) => {
        console.error('❌ Error downloading invoice:', err);
        Swal.fire('Download Failed', 'Could not generate the PDF invoice.', 'error');
      }
    });
  }

  // ✅ Integrated Review with SweetAlert Star Rating
  async openReviewModal(prescriptionId: number) {
    const { value: formValues } = await Swal.fire({
      title: 'Review Your Consultation',
      html: `
        <div class="mb-3">
          <label class="form-label d-block small text-muted text-uppercase fw-bold">Tap a star to rate</label>
          <div id="swal-rating" class="fs-2 text-warning" style="cursor: pointer;">
            <i class="bi bi-star swal-star" data-rating="1"></i>
            <i class="bi bi-star swal-star" data-rating="2"></i>
            <i class="bi bi-star swal-star" data-rating="3"></i>
            <i class="bi bi-star swal-star" data-rating="4"></i>
            <i class="bi bi-star swal-star" data-rating="5"></i>
          </div>
        </div>
        <textarea id="swal-comment" class="form-control rounded-3" placeholder="Share your feedback here..." rows="3"></textarea>
      `,
      showCancelButton: true,
      confirmButtonText: 'Submit Feedback',
      confirmButtonColor: '#198754',
      didOpen: () => {
        const stars = document.querySelectorAll('.swal-star');
        let selectedRating = 0;
        stars.forEach(star => {
          star.addEventListener('click', (e) => {
            selectedRating = parseInt((e.target as HTMLElement).getAttribute('data-rating') || '0');
            stars.forEach((s, idx) => {
              s.classList.toggle('bi-star-fill', idx < selectedRating);
              s.classList.toggle('bi-star', idx >= selectedRating);
            });
            (window as any).tempRating = selectedRating;
          });
        });
      },
      preConfirm: () => {
        const rating = (window as any).tempRating || 0;
        const comment = (document.getElementById('swal-comment') as HTMLTextAreaElement).value;
        if (!rating) return Swal.showValidationMessage('Please provide a star rating');
        if (!comment.trim()) return Swal.showValidationMessage('Please write a short comment');
        return { rating, comment };
      }
    });

    if (formValues) {
      this.http.post(`http://localhost:8081/api/reviews/by-prescription/${prescriptionId}`, formValues).subscribe({
        next: () => {
          Swal.fire({ icon: 'success', title: 'Thank You!', text: 'Your feedback helps us improve.', timer: 2000, showConfirmButton: false });
          this.loadBills();
        },
        error: (err) => Swal.fire('Error', err.error || 'Failed to submit review', 'error')
      });
    }
  }
}