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
import { User, UsersResponse } from '../../../models/user.model';
import { UserService } from '../services/user.service';
import { AuthService } from '../../../auth/services/auth.service';
import { Router } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { trigger, transition, style, animate } from '@angular/animations';

@Component({
  selector: 'app-user-list',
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
  templateUrl: './user-list.component.html',
  styleUrl: './user-list.component.scss',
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
export class UserListComponent implements OnInit {
 @ViewChild(MatPaginator) paginator!: MatPaginator;

 dataSource = new MatTableDataSource<User>([]);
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

 displayedColumns: string[] = ['id', 'name', 'email','role', 'status','actions'];

   constructor(private userService: UserService,
    private authService: AuthService,
    private router: Router,
    private dialog: MatDialog){}

    ngOnInit(): void {
     console.log(' Component Initialized');
     this.checkAdminRole();
     this.checkScreenSize();
     this.loadUsers(0);
  }

  checkAdminRole(): void {
    const userRole = this.authService.getUserRole();
    this.isAdmin = this.authService.isAdmin();
    console.log('👤 User Role from localStorage:', userRole);
    console.log('👤 User is Admin:', this.isAdmin);
    console.log('👤 Admin check result:', this.isAdmin ? ' YES' : 'NO');
  }

  @HostListener('window:resize', ['$event'])
  onResize(event: Event): void {
    this.checkScreenSize();
  }

  checkScreenSize(): void {
    this.isMobileView = window.innerWidth < this.mobileBreakpoint;
    console.log(' Screen size checked - Mobile view:', this.isMobileView);
  }

  closeError(): void {
    this.errorMessage = '';
  }

  loadUsers(page: number = 0): void {
    this.loading = true;
    this.errorMessage = '';

    console.log(' Loading users - Page:', page, 'Size:', this.pageSize);
    console.log(' API URL params - page=', page, 'size=', this.pageSize);

    this.userService.getUser(page, this.pageSize).subscribe({
      next: (response: UsersResponse) => {
        console.log('API Response received:', response);

        if (response && response.content && Array.isArray(response.content)) {
          console.log(' Content found - Records:', response.content.length);
          this.dataSource.data = response.content;
          this.totalElements = response.totalElements || 0;
          this.currentPage = page;
          this.retryCount = 0;

          console.log('DataSource updated');
          console.log('  - Total records:', this.totalElements);
          console.log('  - Current page:', this.currentPage);
          console.log('  - Page size:', this.pageSize);

          // Use setTimeout to ensure paginator is ready
          setTimeout(() => {
            if (this.paginator) {
              console.log(' Setting paginator pageIndex to:', page);
              this.paginator.pageIndex = page;
              this.paginator.pageSize = this.pageSize;
              this.paginator.length = this.totalElements;
            }
          }, 0);
        } else {
          console.warn(' No content in response');
          this.errorMessage = 'No users found';
          this.dataSource.data = [];
        }

        this.loading = false;
      },
      error: (error: any) => {
        console.error(' API Error:', error);
        this.loading = false;
        this.retryCount++;

        if (error.status === 0) {
          this.errorMessage = 'Connection Error - Make sure the server is running on http://localhost:5051';
        } else if (error.status === 404) {
          this.errorMessage = 'API Not Found';
        } else if (error.status === 403) {
          this.errorMessage = 'Access Denied';
        } else if (error.status === 401) {
          this.errorMessage = 'Unauthorized - Please login again';
        } else if (error.status === 500) {
          this.errorMessage = 'Server Error - Check backend logs';
        } else {
          this.errorMessage = 'Error: ' + error.message;
        }

        console.error(' Error message:', this.errorMessage);
      }
    });
  }

  retryLoadUsers(): void {
    console.log(' Retrying load from page:', this.currentPage);
    this.loadUsers(this.currentPage);
  }

  onPageChange(event: any): void {
    console.log(' ==================== PAGE CHANGE EVENT ====================');
    console.log(' Event object:', event);
    console.log('   - pageIndex:', event.pageIndex);
    console.log('   - pageSize:', event.pageSize);
    console.log('   - length:', event.length);
    console.log('   - previousPageIndex:', event.previousPageIndex);

    const newPageIndex = event.pageIndex;
    const newPageSize = event.pageSize;

    // Check if page size changed
    if (newPageSize !== this.pageSize) {
      console.log(' PAGE SIZE CHANGED from', this.pageSize, 'to', newPageSize);
      this.pageSize = newPageSize;
      this.currentPage = 0;
      console.log(' Resetting to page 0 due to page size change');
      this.loadUsers(0);
    } else {
      // Only page number changed
      console.log(' PAGE NUMBER CHANGED from', this.currentPage, 'to', newPageIndex);
      this.currentPage = newPageIndex;
      this.loadUsers(newPageIndex);
    }
    console.log(' ==================== END PAGE CHANGE ====================');
  }

  addUser(): void
  {
    this.router.navigate(['/dashboard/users/new']);
  }

  editUser(user: User): void{
    this.router.navigate(['/dashboard/users', user.id]);
  }

  deleteUser(user: User): void
  {
    if(confirm(`Are you sure you want to delete user: ${user.name}?`))
    {
      this.userService.deleteUser(user.id)
      .subscribe({
        next: () => {
          console.log(' User deleted successfully');
          this.loadUsers(this.currentPage);
          alert('User deleted successfully')
        },
        error: (error) => {
          console.log(' Error During Delete User:', error);
          alert('Error deleting user');
        }
      })
    }
  }

  // Email validation methods
  validateUserEmail(user: User): void {
    // Set loading state for this specific user
    user.emailValidating = true;

    this.userService.getEmailType(user.email).subscribe({
      next: (emailType: string) => {
        user.emailType = emailType;
        user.emailValidating = false;
        console.log(`📧 Email validation for ${user.email}: ${emailType}`);
      },
      error: (error) => {
        console.error('❌ Error validating email:', error);
        user.emailValidating = false;
        user.emailType = 'ERROR';
      }
    });
  }

  getEmailTypeIcon(emailType: string): string {
    switch (emailType) {
      case 'OFFICIAL': return 'business';
      case 'PUBLIC': return 'public';
      case 'UNKNOWN': return 'help_outline';
      case 'ERROR': return 'error_outline';
      default: return 'verified';
    }
  }

  getEmailTypeIconClass(emailType: string): string {
    switch (emailType) {
      case 'OFFICIAL': return 'email-type-official';
      case 'PUBLIC': return 'email-type-public';
      case 'UNKNOWN': return 'email-type-unknown';
      case 'ERROR': return 'email-type-error';
      default: return '';
    }
  }

}
