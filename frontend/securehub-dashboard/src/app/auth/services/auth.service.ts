import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { BehaviorSubject, Observable } from 'rxjs';
import { loginRequest, loginResponse } from '../../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = 'http://localhost:5051/api/v1/auth';
  private loggedInSubject = new BehaviorSubject<boolean>(this.hasToken())

  constructor(private http : HttpClient, private router: Router) {  }

  login(credentials: loginRequest): Observable<loginResponse>{

    return this.http.post<loginResponse>(`${this.apiUrl}/login`, credentials)
  }

  saveToken(token: string): void {

    localStorage.setItem('auth_token',token);
    this.loggedInSubject.next(true);
  }

  saveUserRole(role: string): void {
    localStorage.setItem('user_role', role);
  }

  getUserRole(): string | null {
    return localStorage.getItem('user_role');
  }

  isAdmin(): boolean {
    const role = this.getUserRole();
    return role?.toUpperCase() === 'ADMIN';
  }

  getToken(): string | null
  {
      return localStorage.getItem('auth_token');
  }

  hasToken(): boolean{
    return !!localStorage.getItem('auth_token');
  }

  logout(): void{

    localStorage.removeItem('auth_token');
    localStorage.removeItem('user_role');
    this.loggedInSubject.next(false);
    this.router.navigate(['/login'])
  }

  isLoggedIn(): boolean
  {
     return this.hasToken();
  }
}
