import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';


@Injectable({
  providedIn: 'root'
})
export class BillService {
  private baseUrl = `http://localhost:8081/api/bills`;

  constructor(private http: HttpClient) {}

  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token');
    let headers = new HttpHeaders({ 'Content-Type': 'application/json' });
    if (token) {
      headers = headers.set('Authorization', `Bearer ${token}`);
    }
    return headers;
  }

  // ✅ Generate Bill
  generateBill(patientId: number, prescriptionId: number, consultationFee: number): Observable<any> {
    const body = { consultationFee };
    return this.http.post(`${this.baseUrl}/${patientId}/${prescriptionId}`, body, { headers: this.getAuthHeaders() });
  }

  // ✅ Get All Bills
  getAllBills(): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}`, { headers: this.getAuthHeaders() });
  }

  // ✅ Delete Bill
  deleteBill(billId: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/${billId}`, { headers: this.getAuthHeaders() });
  }

  // ✅ Get Bill by ID
  getBillById(billId: number): Observable<any> {
    return this.http.get(`${this.baseUrl}/${billId}`, { headers: this.getAuthHeaders() });
  }

  // ✅ Update Bill
  updateBill(billId: number, updatedData: any): Observable<any> {
    return this.http.put(`${this.baseUrl}/${billId}`, updatedData, { headers: this.getAuthHeaders() });
  }

  // ✅ Logged-in Patient Bills
  getBillsForLoggedInPatient(): Observable<any> {
    return this.http.get(`${this.baseUrl}/patient/view-bills`, { headers: this.getAuthHeaders() });
  }

  // ✅ Razorpay create order
  createRazorpayOrder(patientId: number, amount: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/payments/create-order`, { patientId, amount }, { headers: this.getAuthHeaders() });
  }

  // ✅ Save Payment
savePaymentStatus(payment: any) {
  return this.http.post(`http://localhost:8081/api/payments/save`, payment);
}

  // ✅ Generate QR for UPI
  generateQr(billId: number): Observable<any> {
    return this.http.get(`${this.baseUrl}/${billId}/upi-qr`, { headers: this.getAuthHeaders() });
  }

  downloadInvoice(billId: number): Observable<Blob> {
  return this.http.get(`http://localhost:8081/api/invoices/${billId}/download`, {
    responseType: 'blob' // ✅ important
  });
}

generateQrImage(billId: number): Observable<Blob> {
    const headers = this.getAuthHeaders();
    return this.http.get(`${this.baseUrl}/${billId}/upi-qr-image`, { headers, responseType: 'blob' });
  }
  getQrMetadata(billId: number): Observable<any> {
    const headers = this.getAuthHeaders();
    return this.http.get(`${this.baseUrl}/${billId}/upi-qr`, { headers });
  }

  getAllBillsForAdmin(): Observable<any> {
  return this.http.get(
    'http://localhost:8081/api/bills',
    {
      headers: new HttpHeaders({
        Authorization: `Bearer ${localStorage.getItem('token')}`,
      }),
    }
  );
}

}
