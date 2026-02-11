import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ContactService {

  private baseUrl = 'http://localhost:8081/api/contact';

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    return new HttpHeaders({
      'Content-Type': 'application/json'
    });
  }

  // ✅ Send message
  sendMessage(data: any): Observable<any> {
    return this.http.post(
      `${this.baseUrl}/send`,
      data,
      { headers: this.getHeaders() }
    );
  }
}
