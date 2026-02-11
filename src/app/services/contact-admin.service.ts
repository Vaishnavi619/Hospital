import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ContactAdminService {

  private baseUrl = 'http://localhost:8081/api/contact';

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {

    const token = localStorage.getItem('token');

    let headers = new HttpHeaders({
      'Content-Type': 'application/json'
    });

    if (token) {
      headers = headers.set('Authorization', `Bearer ${token}`);
    }

    return headers;
  }

  // ✅ Get all messages
  getAll(): Observable<any> {
    return this.http.get(`${this.baseUrl}/all`, {
      headers: this.getHeaders()
    });
  }

  // ✅ Filter
  getByStatus(status: string): Observable<any> {
    return this.http.get(
      `${this.baseUrl}/status/${status}`,
      { headers: this.getHeaders() }
    );
  }

  // ✅ Reply
  reply(id: number, reply: string): Observable<any> {
    return this.http.put(
      `${this.baseUrl}/reply/${id}`,
      reply,
      { headers: this.getHeaders() }
    );
  }
}
