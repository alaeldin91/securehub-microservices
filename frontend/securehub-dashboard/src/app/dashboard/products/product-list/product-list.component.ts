import { CommonModule } from '@angular/common';
import { Component, OnInit, HostListener, ViewChild } from '@angular/core';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule, MatTableDataSource } from '@angular/material/table';
import { MatPaginatorModule, MatPaginator } from '@angular/material/paginator';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatTooltipModule } from '@angular/material/tooltip';
import { Product, ProductsResponse } from '../../../models/product.model';
import { ProductService } from '../services/product.service';
import { AuthService } from '../../../auth/services/auth.service';
import { Router } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { trigger, transition, style, animate } from '@angular/animations';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [
      CommonModule,
      HttpClientModule,
      FormsModule,
      ReactiveFormsModule,
      MatInputModule,
      MatFormFieldModule,
      MatButtonModule,
      MatIconModule,
      MatTableModule,
      MatPaginatorModule,
      MatChipsModule,
      MatProgressSpinnerModule,
      MatTooltipModule
  ],
  templateUrl: './product-list.component.html',
  styleUrl: './product-list.component.scss',
  animations: [
    trigger('fadeInOut', [
      transition(':enter', [
        style({ opacity: 0, transform: 'translateY(-10px)' }),
        animate('300ms ease-in', style({ opacity: 1, transform: 'translateY(0)' }))
      ]),
      transition(':leave', [
        animate('300ms ease-out', style({ opacity: 0, transform: 'translateY(-10px)' }))
      ])
    ])
  ]
})
export class ProductListComponent implements OnInit {
 @ViewChild(MatPaginator) paginator!: MatPaginator;

 dataSource = new MatTableDataSource<Product>([]);
 loading = false;
 totalElements = 0;
 pageSize = 10;
 pageSizeOptions: number[] = [5, 10, 15, 20, 25, 50];
 currentPage = 0;
 errorMessage = '';
 retryCount = 0;
 isMobileView = false;
 mobileBreakpoint = 768;
 isAdmin = false;

 displayedColumns: string[] = ['id', 'name', 'category', 'status', 'actions'];

   constructor(private productService: ProductService,
    private authService: AuthService,
    private router: Router,
    private dialog: MatDialog){}

    ngOnInit(): void {
     console.log(' Product List Component Initialized');
     this.checkAdminRole();
     this.checkScreenSize();
     this.loadProducts(0);
  }

  checkAdminRole(): void {
    const userRole = this.authService.getUserRole();
    this.isAdmin = this.authService.isAdmin();
    console.log(' User Role from localStorage:', userRole);
    console.log('User is Admin:', this.isAdmin);
    console.log(' Admin check result:', this.isAdmin ? '✅ YES' : '❌ NO');
  }

  @HostListener('window:resize', ['$event'])
  onResize(event: Event): void {
    this.checkScreenSize();
  }

  checkScreenSize(): void {
    this.isMobileView = window.innerWidth < this.mobileBreakpoint;
    console.log('📱 Screen size checked - Mobile view:', this.isMobileView);
  }

  closeError(): void {
    this.errorMessage = '';
  }

  loadProducts(page: number = 0): void {
    this.loading = true;
    this.errorMessage = '';

    console.log(' Loading products - Page:', page, 'Size:', this.pageSize);
    console.log(' API URL params - page=', page, 'size=', this.pageSize);

    this.productService.getProducts(page, this.pageSize).subscribe({
      next: (response: ProductsResponse) => {
        console.log(' API Response received:', response);

        if (response && response.content && Array.isArray(response.content)) {
          console.log(' Content found - Records:', response.content.length);
          this.dataSource.data = response.content;
          this.totalElements = response.totalElements || 0;
          this.currentPage = page;
          this.retryCount = 0;

          console.log(' DataSource updated');
          console.log('  - Total records:', this.totalElements);
          console.log('  - Current page:', this.currentPage);
          console.log('  - Page size:', this.pageSize);

          // Use setTimeout to ensure paginator is ready
          setTimeout(() => {
            if (this.paginator) {
              console.log('📄 Setting paginator pageIndex to:', page);
              this.paginator.pageIndex = page;
              this.paginator.pageSize = this.pageSize;
              this.paginator.length = this.totalElements;
            }
          }, 0);
        } else {
          console.warn(' No content in response');
          this.errorMessage = 'No products found';
          this.dataSource.data = [];
        }

        this.loading = false;
      },
      error: (error: any) => {
        console.error(' API Error:', error);
        this.loading = false;
        this.retryCount++;

        // Detailed error handling
        if (error.status === 0) {
          this.errorMessage = 'Connection Error - CORS or Network issue. Check if backend is running on http://localhost:5055';
        } else if (error.status === 401) {
          this.errorMessage = 'Unauthorized - Please login again. Token may be expired.';
        } else if (error.status === 403) {
          this.errorMessage = 'Access Denied - Insufficient permissions';
        } else if (error.status === 404) {
          this.errorMessage = 'Products API Not Found - Check backend endpoint';
        } else if (error.status === 500) {
          this.errorMessage = 'Server Error - Check backend logs';
        } else {
          this.errorMessage = `Error ${error.status}: ${error.message || error.statusText}`;
        }

        // Additional debugging info
        console.error('Detailed Error Info:', {
          status: error.status,
          statusText: error.statusText,
          message: error.message,
          url: error.url,
          headers: error.headers,
          error: error.error
        });

        console.error(' Error message:', this.errorMessage);
      }
    });
  }

  retryLoadProducts(): void {
    console.log(' Retrying load from page:', this.currentPage);
    this.loadProducts(this.currentPage);
  }

  onPageChange(event: any): void {
    console.log('==================== PAGE CHANGE EVENT ====================');
    console.log(' Event object:', event);
    console.log('   - pageIndex:', event.pageIndex);
    console.log('   - pageSize:', event.pageSize);
    console.log('   - length:', event.length);
    console.log('   - previousPageIndex:', event.previousPageIndex);

    const newPageIndex = event.pageIndex;
    const newPageSize = event.pageSize;

    // Check if page size changed
    if (newPageSize !== this.pageSize) {
      console.log('PAGE SIZE CHANGED from', this.pageSize, 'to', newPageSize);
      this.pageSize = newPageSize;
      this.currentPage = 0;
      console.log(' Resetting to page 0 due to page size change');
      this.loadProducts(0);
    } else {
      // Only page number changed
      console.log(' PAGE NUMBER CHANGED from', this.currentPage, 'to', newPageIndex);
      this.currentPage = newPageIndex;
      this.loadProducts(newPageIndex);
    }
    console.log(' ==================== END PAGE CHANGE ====================');
  }

  addProduct(): void
  {
    this.router.navigate(['/dashboard/products/new']);
  }

  editProduct(product: Product): void{
    this.router.navigate(['/dashboard/products', product.id]);
  }

  deleteProduct(product: Product): void
  {
    if(confirm(`Are you sure you want to delete product: ${product.name}?`))
    {
      this.productService.deleteProduct(product.id)
      .subscribe({
        next: () => {
          console.log(' Product deleted successfully');
          this.loadProducts(this.currentPage);
          alert('Product deleted successfully')
        },
        error: (error) => {
          console.log(' Error During Delete Product:', error);
          alert('Error deleting product');
        }
      })
    }
  }

}
