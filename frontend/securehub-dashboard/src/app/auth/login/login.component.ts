
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { AuthService } from '../services/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    MatInputModule,
    MatFormFieldModule,
    MatButtonModule,
    MatIconModule
  ],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  form!: FormGroup;
  loading = false;
  submitted = false;
  errorMessage = ''

  constructor(private fb: FormBuilder,
    private authService: AuthService,
    private router: Router
  )
  {
      this.form = this.fb.group({
         email:['admin@securehub.com',[Validators.required
          ,Validators.email]],
         password:['Admin@123',[Validators.required,Validators.minLength(6)]]
      });
    }

    get f()
    {
      return this.form.controls;
    }

    onSubmit(): void
    {
        this.submitted = true
        if(this.form.invalid)
        {
             return;
        }

        this.loading = true;
        this.errorMessage = ''

        this.authService.login(this.form.value)
        .subscribe((response)=> {

          this.authService.saveToken(response.token);
          this.authService.saveUserRole(response.role);
          console.log('✅ Login successful - User role:', response.role);
          this.router.navigate(['/dashboard']);
        },

        (error)=> {
          this.errorMessage = 'Login failed. Check your credentials.'
          this.loading = false;
        }
      )
    }

}
