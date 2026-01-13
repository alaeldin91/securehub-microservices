import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatSelectModule } from '@angular/material/select';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { UserService } from '../services/user.service';
import { User } from '../../../models/user.model';
import { trigger, transition, style, animate } from '@angular/animations';

@Component({
  selector: 'app-user-form',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSelectModule,
    MatCardModule,
    MatIconModule,
    MatProgressSpinnerModule,
    MatSnackBarModule
  ],
  templateUrl: './user-form.component.html',
  styleUrl: './user-form.component.scss',
  animations: [
    trigger('slideIn', [
      transition(':enter', [
        style({ opacity: 0, transform: 'translateY(-20px)' }),
        animate('300ms ease-in', style({ opacity: 1, transform: 'translateY(0)' }))
      ])
    ])
  ]
})
export class UserFormComponent implements OnInit {
  userForm: FormGroup;
  isEditMode = false;
  userId: string | null = null;
  loading = false;
  submitting = false;

  // Email validation properties
  emailValidating = false;
  emailType: string | null = null;
  emailValidationError: string | null = null;

  roles = [
    { value: 'Admin', label: 'Admin' },
    { value: 'User', label: 'User' }
  ];

  statuses = [
    { value: 'ACTIVE', label: 'Active' },
    { value: 'INACTIVE', label: 'Inactive' }
  ];

  constructor(
    private fb: FormBuilder,
    private userService: UserService,
    private route: ActivatedRoute,
    private router: Router,
    private snackBar: MatSnackBar
  ) {
    this.userForm = this.createForm();
  }

  ngOnInit(): void {
    this.userId = this.route.snapshot.paramMap.get('id');
    this.isEditMode = !!this.userId;

    if (this.isEditMode && this.userId) {
      this.loadUser(this.userId);
    }

    // Subscribe to email changes for validation
    this.userForm.get('email')?.valueChanges.subscribe(email => {
      if (email && this.userForm.get('email')?.valid) {
        this.validateEmailType(email);
      } else {
        this.resetEmailValidation();
      }
    });
  }

  private createForm(): FormGroup {
    return this.fb.group({
      name: ['', [Validators.required, Validators.minLength(2)]],
      email: ['', [Validators.required, Validators.email]],
      password: ['', [Validators.minLength(6)]],
      confirmPassword: [''],
      role: ['User', Validators.required],
      status: ['ACTIVE', Validators.required]
    }, { validators: this.passwordMatchValidator });
  }

  private passwordMatchValidator(form: FormGroup) {
    const password = form.get('password');
    const confirmPassword = form.get('confirmPassword');

    if (password && confirmPassword && password.value !== confirmPassword.value) {
      return { passwordMismatch: true };
    }
    return null;
  }

  loadUser(id: string): void {
    this.loading = true;
    this.userService.getUserById(id).subscribe({
      next: (user: User) => {
        this.userForm.patchValue({
          name: user.name,
          email: user.email,
          role: user.role,
          status: user.status
        });

        // Make password optional for edit mode
        this.userForm.get('password')?.clearValidators();
        this.userForm.get('password')?.updateValueAndValidity();

        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading user:', error);
        this.showSnackBar('Error loading user data', 'error');
        this.loading = false;
      }
    });
  }

  onSubmit(): void {
    if (this.userForm.valid) {
      this.submitting = true;
      const formData = this.userForm.value;

      // Remove confirmPassword from the data
      const userData: User = {
        id: this.userId || '',
        name: formData.name,
        email: formData.email,
        role: formData.role,
        status: formData.status
      };

      // Only include password if it's provided
      if (formData.password) {
        userData.password = formData.password;
      }

      const operation = this.isEditMode
        ? this.userService.updateUser(this.userId!, userData)
        : this.userService.createUser(userData);

      operation.subscribe({
        next: (response) => {
          const message = this.isEditMode ? 'User updated successfully' : 'User created successfully';
          this.showSnackBar(message, 'success');
          this.router.navigate(['/dashboard/users']);
          this.submitting = false;
        },
        error: (error) => {
          console.error('Error saving user:', error);
          let errorMessage = 'Error saving user';

          if (error.error?.message) {
            errorMessage = error.error.message;
          } else if (error.status === 409) {
            errorMessage = 'Email already exists';
          } else if (error.status === 400) {
            errorMessage = 'Invalid user data';
          }

          this.showSnackBar(errorMessage, 'error');
          this.submitting = false;
        }
      });
    } else {
      this.markFormGroupTouched();
    }
  }

  onCancel(): void {
    this.router.navigate(['/dashboard/users']);
  }

  private markFormGroupTouched(): void {
    Object.keys(this.userForm.controls).forEach(key => {
      const control = this.userForm.get(key);
      control?.markAsTouched();
    });
  }

  private showSnackBar(message: string, type: 'success' | 'error'): void {
    this.snackBar.open(message, 'Close', {
      duration: 5000,
      panelClass: type === 'success' ? ['success-snackbar'] : ['error-snackbar']
    });
  }

  // Email validation methods
  validateEmailType(email: string): void {
    this.emailValidating = true;
    this.emailValidationError = null;
    this.emailType = null;

    this.userService.getEmailType(email).subscribe({
      next: (emailType: string) => {
        this.emailType = emailType;
        this.emailValidating = false;

        if (emailType === 'UNKNOWN') {
          this.emailValidationError = 'Email not found in the system';
        }
      },
      error: (error) => {
        console.error('Error validating email:', error);
        this.emailValidationError = 'Error validating email';
        this.emailValidating = false;
      }
    });
  }

  resetEmailValidation(): void {
    this.emailType = null;
    this.emailValidationError = null;
    this.emailValidating = false;
  }

  getEmailTypeClass(): string {
    if (!this.emailType) return '';

    switch (this.emailType) {
      case 'OFFICIAL': return 'email-type-official';
      case 'PUBLIC': return 'email-type-public';
      case 'UNKNOWN': return 'email-type-unknown';
      default: return '';
    }
  }

  // Getter methods for form validation
  get name() { return this.userForm.get('name'); }
  get email() { return this.userForm.get('email'); }
  get password() { return this.userForm.get('password'); }
  get confirmPassword() { return this.userForm.get('confirmPassword'); }
  get role() { return this.userForm.get('role'); }
  get status() { return this.userForm.get('status'); }
}
