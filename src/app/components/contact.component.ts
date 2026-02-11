import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgModel } from '@angular/forms';
import { ContactService } from '../services/contact.service';

@Component({
  selector: 'app-contact',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './contact.component.html',
  styleUrl: './contact.component.css'
})
export class ContactComponent {
  isSubmitted = false;
  loading = false;

  // ✅ Updated Form Model to match Java Entity
  formData = {
    name: '',
    email: '',
    phoneNumber: null, // Initialized as null for numeric input
    subject: 'GENERAL',
    message: ''
  };

  constructor(private contactService: ContactService) {}

  submitMessage() {
    // Check for phoneNumber in validation
    if (!this.formData.name || !this.formData.email || !this.formData.phoneNumber || !this.formData.message) {
      alert('Please fill all fields');
      return;
    }

    this.loading = true;

    this.contactService.sendMessage(this.formData).subscribe({
      next: () => {
        this.isSubmitted = true;
        this.loading = false;
        // The service layer handles status, createdAt, and reply
      },
      error: (err) => {
        console.error(err);
        alert('Failed to send message');
        this.loading = false;
      }
    });
  }

  resetForm() {
    this.isSubmitted = false;
    this.resetFormData();
  }

  private resetFormData() {
    this.formData = {
      name: '',
      email: '',
      phoneNumber: null,
      subject: 'GENERAL',
      message: ''
    };
  }
}