import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatIconModule } from '@angular/material/icon';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { UserService } from '../users/services/user.service';

@Component({
  selector: 'app-email-validation-demo',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatCardModule,
    MatIconModule,
    MatProgressSpinnerModule
  ],
  template: `
    <div class="email-validation-container">
      <mat-card class="demo-card">
        <mat-card-header>
          <mat-card-title>
            <mat-icon>email</mat-icon>
            Email Validation Demo
          </mat-card-title>
          <mat-card-subtitle>
            Test the email validation API that returns "OFFICIAL" for valid emails
          </mat-card-subtitle>
        </mat-card-header>

        <mat-card-content>
          <div class="input-section">
            <mat-form-field appearance="outline" class="full-width">
              <mat-label>Enter Email Address</mat-label>
              <input matInput
                     [(ngModel)]="testEmail"
                     type="email"
                     placeholder="e.g., suliman.hassan@securehub.com">
              <mat-icon matPrefix>email</mat-icon>
            </mat-form-field>

            <button mat-raised-button
                   color="primary"
                   (click)="validateEmail()"
                   [disabled]="!testEmail || validating">
              <mat-spinner *ngIf="validating" diameter="20"></mat-spinner>
              <mat-icon *ngIf="!validating">search</mat-icon>
              {{ validating ? 'Validating...' : 'Validate Email' }}
            </button>
          </div>

          <!-- Results Section -->
          <div *ngIf="validationResult" class="results-section">
            <h3>API Response:</h3>
            <div class="api-info">
              <p><strong>Endpoint:</strong> <code>{{apiUrl}}/validation/email-type?email={{testEmail}}</code></p>
              <p><strong>Method:</strong> GET</p>
            </div>

            <div class="result-card" [class]="getResultClass()">
              <div class="result-header">
                <mat-icon>{{ getResultIcon() }}</mat-icon>
                <span class="result-title">{{ getResultTitle() }}</span>
              </div>

              <div class="result-content">
                <p><strong>Email Type:</strong> <span class="email-type">{{ validationResult }}</span></p>
                <p class="description">{{ getResultDescription() }}</p>
              </div>
            </div>
          </div>

          <!-- Error Section -->
          <div *ngIf="error" class="error-section">
            <mat-icon>error</mat-icon>
            <span>{{ error }}</span>
          </div>

          <!-- Sample Emails -->
          <div class="samples-section">
            <h3>Try these sample emails:</h3>
            <div class="sample-emails">
              <button mat-stroked-button
                     *ngFor="let sample of sampleEmails"
                     (click)="testEmail = sample.email">
                {{ sample.email }}
                <small>({{ sample.expectedType }})</small>
              </button>
            </div>
          </div>
        </mat-card-content>
      </mat-card>
    </div>
  `,
  styles: [`
    .email-validation-container {
      padding: 24px;
      max-width: 800px;
      margin: 0 auto;
    }

    .demo-card {
      .mat-mdc-card-title {
        display: flex;
        align-items: center;
        gap: 8px;
        color: #1976d2;
      }
    }

    .input-section {
      display: flex;
      gap: 16px;
      align-items: end;
      margin-bottom: 24px;

      .full-width {
        flex: 1;
      }
    }

    .results-section {
      margin-top: 24px;

      h3 {
        color: #333;
        margin-bottom: 16px;
      }
    }

    .api-info {
      background: #f5f5f5;
      padding: 12px;
      border-radius: 4px;
      margin-bottom: 16px;

      code {
        background: #e0e0e0;
        padding: 2px 4px;
        border-radius: 2px;
        font-family: monospace;
      }
    }

    .result-card {
      border: 1px solid #ddd;
      border-radius: 8px;
      padding: 16px;

      &.official {
        background: #e8f5e8;
        border-color: #4caf50;
      }

      &.public {
        background: #e3f2fd;
        border-color: #2196f3;
      }

      &.unknown {
        background: #fff3e0;
        border-color: #ff9800;
      }
    }

    .result-header {
      display: flex;
      align-items: center;
      gap: 8px;
      margin-bottom: 12px;

      .result-title {
        font-weight: 600;
        font-size: 16px;
      }
    }

    .email-type {
      font-weight: 600;
      font-family: monospace;
    }

    .description {
      font-style: italic;
      color: #666;
    }

    .error-section {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #f44336;
      background: #ffebee;
      padding: 12px;
      border-radius: 4px;
      margin-top: 16px;
    }

    .samples-section {
      margin-top: 32px;

      h3 {
        color: #333;
        margin-bottom: 16px;
      }
    }

    .sample-emails {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;

      button {
        display: flex;
        flex-direction: column;
        align-items: flex-start;

        small {
          font-size: 11px;
          color: #666;
        }
      }
    }

    @media (max-width: 600px) {
      .input-section {
        flex-direction: column;
        align-items: stretch;
      }

      .sample-emails button {
        width: 100%;
      }
    }
  `]
})
export class EmailValidationDemoComponent {
  testEmail: string = '';
  validating = false;
  validationResult: string | null = null;
  error: string | null = null;
  apiUrl = 'http://localhost:5051/api/v1/users';

  sampleEmails = [
    { email: 'suliman.hassan@securehub.com', expectedType: 'OFFICIAL' },
    { email: 'ahmed@gmail.com', expectedType: 'PUBLIC' },
    { email: 'sara@company.com', expectedType: 'OFFICIAL' },
    { email: 'nonexistent@test.com', expectedType: 'UNKNOWN' }
  ];

  constructor(private userService: UserService) {}

  validateEmail(): void {
    if (!this.testEmail) return;

    this.validating = true;
    this.error = null;
    this.validationResult = null;

    this.userService.getEmailType(this.testEmail).subscribe({
      next: (emailType: string) => {
        this.validationResult = emailType;
        this.validating = false;
        console.log('Email validation result:', emailType);
      },
      error: (error) => {
        this.error = 'Error validating email: ' + error.message;
        this.validating = false;
        console.error('Email validation error:', error);
      }
    });
  }

  getResultClass(): string {
    if (!this.validationResult) return '';
    return this.validationResult.toLowerCase();
  }

  getResultIcon(): string {
    switch (this.validationResult) {
      case 'OFFICIAL': return 'business';
      case 'PUBLIC': return 'public';
      case 'UNKNOWN': return 'help_outline';
      default: return 'info';
    }
  }

  getResultTitle(): string {
    switch (this.validationResult) {
      case 'OFFICIAL': return 'Official Email';
      case 'PUBLIC': return 'Public Email';
      case 'UNKNOWN': return 'Unknown Email';
      default: return 'Email Type';
    }
  }

  getResultDescription(): string {
    switch (this.validationResult) {
      case 'OFFICIAL': return 'This email is registered as an official/business email in the system.';
      case 'PUBLIC': return 'This email is registered as a public email in the system.';
      case 'UNKNOWN': return 'This email was not found in the system.';
      default: return 'Email validation completed.';
    }
  }
}
