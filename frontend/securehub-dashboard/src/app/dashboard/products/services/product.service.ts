import { HttpClient, HttpParams, HttpHeaders } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, tap, catchError } from 'rxjs';
import { throwError } from 'rxjs';
import { Product, ProductsResponse } from '../../../models/product.model';

@Injectable({
  providedIn: 'root'
})
export class ProductService {
  private apiUrl = 'http://localhost:5055/api/v1/product';

  constructor(private http: HttpClient) {
    console.log(' ProductService initialized with URL:', this.apiUrl);
  }

  // Get JWT token from localStorage
  private getToken(): string {
    const token = localStorage.getItem('auth_token') || '';
    console.log('🔐 Token retrieved:', token ? 'Present' : 'Missing');
    return token;
  }

  // Create headers with token
  private getHeaders(): HttpHeaders {
    const token = this.getToken();
    const headers = new HttpHeaders({
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    });

    console.log(' Request headers created:', {
      'Content-Type': 'application/json',
      'Authorization': token ? 'Bearer [PRESENT]' : 'Bearer [MISSING]'
    });

    return headers;
  }

  getProducts(page: number = 0, size: number = 10): Observable<ProductsResponse> {
    const params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());

    const headers = this.getHeaders();

    console.log(' Making API request:', {
      url: this.apiUrl,
      params: { page, size },
      hasToken: !!this.getToken()
    });

    return this.http.get<ProductsResponse>(this.apiUrl, { params, headers }).pipe(
      tap(response => {
        console.log(' API Response received:', response);
        console.log(' Response structure:', {
          hasContent: !!response?.content,
          contentType: Array.isArray(response?.content) ? 'Array' : typeof response?.content,
          contentLength: response?.content?.length || 0,
          totalElements: response?.totalElements,
          totalPages: response?.totalPages
        });
      }),
      catchError(error => {
        console.error(' ProductService API Error:', {
          status: error.status,
          statusText: error.statusText,
          url: error.url,
          message: error.message,
          error: error.error
        });
        return throwError(() => error);
      })
    );
  }

  getProductById(id: string): Observable<Product> {
    const headers = this.getHeaders();
    console.log(' Getting product by ID:', id);

    return this.http.get<Product>(`${this.apiUrl}/${id}`, { headers }).pipe(
      tap(response => console.log('🛍️ Product details:', response)),
      catchError(error => {
        console.error(' Get Product Error:', error);
        return throwError(() => error);
      })
    );
  }

  createProduct(product: Product): Observable<Product> {
    const headers = this.getHeaders();
    console.log(' Creating product:', product);

    return this.http.post<Product>(this.apiUrl, product, { headers }).pipe(
      tap(response => console.log('✅ Product created:', response)),
      catchError(error => {
        console.error(' Create Product Error:', error);
        return throwError(() => error);
      })
    );
  }

  updateProduct(id: string, product: Product): Observable<Product> {
    const headers = this.getHeaders();
    console.log(' Updating product:', { id, product });

    return this.http.put<Product>(`${this.apiUrl}/${id}`, product, { headers }).pipe(
      tap(response => console.log(' Product updated:', response)),
      catchError(error => {
        console.error(' Update Product Error:', error);
        return throwError(() => error);
      })
    );
  }

  deleteProduct(id: string): Observable<void> {
    const headers = this.getHeaders();
    console.log('🛍️ Deleting product:', id);

    return this.http.delete<void>(`${this.apiUrl}/${id}`, { headers }).pipe(
      tap(() => console.log(' Product deleted')),
      catchError(error => {
        console.error(' Delete Product Error:', error);
        return throwError(() => error);
      })
    );
  }

  // Generate PDF for existing product
  generateProductPDF(id: string): Observable<Blob> {
    const headers = this.getHeaders();
    console.log(' Generating PDF for product:', id);

    return this.http.post(`${this.apiUrl}/${id}/pdf`, {}, {
      headers,
      responseType: 'blob'
    }).pipe(
      tap(() => console.log(' PDF generated successfully')),
      catchError(error => {
        console.error(' PDF Generation Error:', error);
        return throwError(() => error);
      })
    );
  }

  // Generate PDF for custom product data (via Node.js service directly)
  generateCustomPDF(productData: Product): Observable<Blob> {
    const nodeJsUrl = 'http://localhost:3000/api/v1/product/pdf';
    const headers = new HttpHeaders({
      'Content-Type': 'application/json'
    });

    console.log(' Generating custom PDF with data:', productData);

    return this.http.post(nodeJsUrl, productData, {
      headers,
      responseType: 'blob'
    }).pipe(
      tap(() => console.log('✅ Custom PDF generated successfully')),
      catchError(error => {
        console.error(' Custom PDF Generation Error:', error);
        return throwError(() => error);
      })
    );
  }
}
