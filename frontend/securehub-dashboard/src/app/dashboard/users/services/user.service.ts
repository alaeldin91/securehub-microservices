import { HttpClient, HttpParams, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { User, UsersResponse } from '../../../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private apiUrl = 'http://localhost:5051/api/v1/users';

  constructor(private http: HttpClient) { }

  // Get JWT token from localStorage
  private getToken(): string {
    return localStorage.getItem('auth_token') || '';
  }

  // Create headers with token
  private getHeaders(): HttpHeaders {
    const token = this.getToken();
    return new HttpHeaders({
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    });
  }

  getUser(page: number = 0, size: number = 10): Observable<UsersResponse> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    const headers = this.getHeaders();
    return this.http.get<UsersResponse>(this.apiUrl, { params, headers });
  }

  getUserById(id: string) {
    const headers = this.getHeaders();
    return this.http.get<User>(`${this.apiUrl}/${id}`, { headers });
  }

  createUser(user: User): Observable<User> {
    const headers = this.getHeaders();
    return this.http.post<User>(this.apiUrl, user, { headers });
  }

  updateUser(id: string, user: User): Observable<User> {
    const headers = this.getHeaders();
    return this.http.put<User>(`${this.apiUrl}/${id}`, user, { headers });
  }

  deleteUser(id: string): Observable<void> {
    const headers = this.getHeaders();
    return this.http.delete<void>(`${this.apiUrl}/${id}`, { headers });
  }

  // Email validation methods
  getEmailType(email: string): Observable<string> {
    const params = new HttpParams().set('email', email);
    const headers = this.getHeaders();
    return this.http.get<string>(`${this.apiUrl}/validation/email-type`, {
      params,
      headers,
      responseType: 'text' as 'json'
    });
  }

  validateEmail(email: string): Observable<any> {
    const params = new HttpParams().set('email', email);
    const headers = this.getHeaders();
    return this.http.get<any>(`${this.apiUrl}/validation/validate-email`, { params, headers });
  }

  checkEmailTypeValidity(email: string): Observable<boolean> {
    const params = new HttpParams().set('email', email);
    const headers = this.getHeaders();
    return this.http.get<boolean>(`${this.apiUrl}/validation/check-email-type`, { params, headers });
  }
}
