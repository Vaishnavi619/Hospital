import { Injectable } from '@angular/core';
import { HttpClient, HttpEvent, HttpHeaders, HttpRequest } from '@angular/common/http';
import { Observable, map } from 'rxjs';
import { Medicine } from '../models/medicine';

@Injectable({
  providedIn: 'root'
})
export class MedicineService {
  private baseUrl = 'http://localhost:8081/api/medicines';

  constructor(private http: HttpClient) {}

  // ✅ Utility method to get headers with JWT token
  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token');
    let headers = new HttpHeaders({ 'Content-Type': 'application/json' });
    if (token) {
      headers = headers.set('Authorization', `Bearer ${token}`);
    }
    return headers;
  }

  // ✅ Add Medicine
  addMedicine(medicine: Medicine): Observable<Medicine> {
    return this.http.post<Medicine>(this.baseUrl, medicine, {
      headers: this.getAuthHeaders()
    });
  }

  getAllMedicines(): Observable<any[]> {
    return this.http.get<any[]>(this.baseUrl).pipe(
      map((res: any) => res.data ?? res)   // ✅ handle wrapped or plain list
    );
  }

  getMedicineById(id: number): Observable<any> {
  return this.http.get<any>(`http://localhost:8081/api/medicines/${id}`);
}



  // ✅ Update Medicine
  updateMedicine(id: number, medicine: Medicine): Observable<Medicine> {
    return this.http.put<Medicine>(`${this.baseUrl}/${id}`, medicine, {
      headers: this.getAuthHeaders()
    });
  }

  // ✅ Delete Medicine
  deleteMedicine(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/${id}`, {
      headers: this.getAuthHeaders()
    });
  }

  // ✅ Bulk Upload Medicines via CSV
  uploadMedicines(file: File): Observable<HttpEvent<any>> {
    const formData = new FormData();
    formData.append('file', file);

    // Use HttpRequest to track progress
    const req = new HttpRequest(
      'POST',
      `${this.baseUrl}/upload-medicines`,
      formData,
      {
        reportProgress: true,
        responseType: 'json'
      }
    );

    return this.http.request(req);
  }
//   searchMedicines(keyword: string) {
//   return this.http.get<any[]>(
//     `${this.baseUrl}/search?keyword=${keyword}`
//   );
// }

searchMedicines(keyword: string) {
  return this.http.get<Medicine[]>(
    'http://localhost:8081/api/medicines/search',
    { params: { keyword } }
  );
}


}
