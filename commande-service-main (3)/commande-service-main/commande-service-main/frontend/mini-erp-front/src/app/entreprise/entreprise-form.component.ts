import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Entreprise } from './entreprise.service';

@Component({
  selector: 'app-entreprise-form',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './entreprise-form.component.html',
  styleUrls: ['./entreprise-form.component.css']
})
export class EntrepriseFormComponent implements OnInit {
  @Input() entreprise: Entreprise | null = null;
  @Input() isEditMode = false;
  @Output() onSubmit = new EventEmitter<Entreprise>();
  @Output() onCancel = new EventEmitter<void>();

  form: FormGroup;
  submitted = false;
  showPassword = false;

  // List of activity sectors for dropdown
  secteurs = [
    'Technology',
    'Finance',
    'Healthcare',
    'Retail',
    'Manufacturing',
    'Energy',
    'Transportation',
    'Telecommunications',
    'Education',
    'Real Estate',
    'Hospitality',
    'Media & Entertainment',
    'Agriculture',
    'Construction',
    'Other'
  ];

  constructor(private formBuilder: FormBuilder) {
    this.form = this.createForm();
  }

  ngOnInit(): void {
    if (this.entreprise) {
      this.form.patchValue(this.entreprise);
    }
  }

  /**
   * Create and configure the form group
   */
  private createForm(): FormGroup {
    return this.formBuilder.group({
      nom: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
      email: ['', [Validators.required, Validators.email]],
      telephone: ['', [Validators.pattern(/^[0-9+\-\s()]*$/)]],
      adresse: ['', [Validators.maxLength(200)]],
      secteurActivite: ['', [Validators.maxLength(100)]],
      
      active: [true]
    });
  }

  /**
   * Get form controls for validation display
   */
  get f() {
    return this.form.controls;
  }

  /**
   * Check if a field has error and was touched
   */
  hasError(fieldName: string, errorType: string): boolean {
    const field = this.form.get(fieldName);
    return !!(field && field.hasError(errorType) && (field.dirty || field.touched || this.submitted));
  }

  /**
   * Get error message for a field
   */
  getErrorMessage(fieldName: string): string {
    const field = this.form.get(fieldName);
    if (!field) return '';

    if (field.hasError('required')) {
      return `${this.formatLabel(fieldName)} is required`;
    }
    if (field.hasError('email')) {
      return 'Please enter a valid email address';
    }
    if (field.hasError('minlength')) {
      return `${this.formatLabel(fieldName)} must be at least ${field.getError('minlength').requiredLength} characters`;
    }
    if (field.hasError('maxlength')) {
      return `${this.formatLabel(fieldName)} must be at most ${field.getError('maxlength').requiredLength} characters`;
    }
    if (field.hasError('pattern')) {
      if (fieldName === 'telephone') {
        return 'Please enter a valid phone number';
      }
      
    }
    return 'Invalid input';
  }

  /**
   * Format field name for display
   */
  private formatLabel(fieldName: string): string {
    return fieldName
      .replace(/([A-Z])/g, ' $1')
      .replace(/^./, (str) => str.toUpperCase())
      .trim();
  }

  /**
   * Handle form submission
   */
  submit(): void {
    this.submitted = true;

    if (this.form.invalid) {
      return;
    }

    const formValue = this.form.value;
    const entreprise: Entreprise = {
      ...formValue,
      id: this.entreprise?.id
    };

    this.onSubmit.emit(entreprise);
    this.resetForm();
  }

  /**
   * Handle cancel button
   */
  cancel(): void {
    this.resetForm();
    this.onCancel.emit();
  }

  /**
   * Reset form state
   */
  private resetForm(): void {
    this.form.reset();
    this.submitted = false;
  }

  /**
   * Toggle password visibility
   */
  togglePasswordVisibility(): void {
    this.showPassword = !this.showPassword;
  }
}
