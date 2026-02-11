import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ContactAdminService } from '../../services/contact-admin.service';

@Component({
  selector: 'app-messages',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './messages.component.html',
  styleUrls: ['./messages.component.css']
})
export class MessagesComponent implements OnInit, OnDestroy {
  messages: any[] = [];
  selectedStatus = 'ALL';
  replyText: string = '';
  selectedId: number | null = null;
  selectedMessageName: string = '';
  loading = false;

  // Call System
  showCallModal = false;
  showSummary = false;
  callingPatient: any = null;
  autoEndTimeout: any;

  // Pagination
  currentPage = 1;
  pageSize = 7;

  constructor(private service: ContactAdminService) {}

  ngOnInit(): void { this.loadAll(); }

  ngOnDestroy(): void { if (this.autoEndTimeout) clearTimeout(this.autoEndTimeout); }

  loadAll() {
    this.loading = true;
    this.service.getAll().subscribe({
      next: (res) => { this.messages = res.data; this.loading = false; },
      error: () => { this.loading = false; }
    });
  }

  filter() {
    this.currentPage = 1; 
    if (this.selectedStatus === 'ALL') {
      this.loadAll();
    } else {
      this.loading = true;
      this.service.getByStatus(this.selectedStatus).subscribe({
        next: (res) => { this.messages = res.data; this.loading = false; },
        error: () => { this.loading = false; this.messages = []; }
      });
    }
  }

  // UPDATED CALL LOGIC: 5-Second Auto-End
  initiateCall(patient: any) {
    this.callingPatient = patient;
    this.showCallModal = true;
    
    // Set timer to end call automatically after 5 seconds
    this.autoEndTimeout = setTimeout(() => {
      this.endCall();
    }, 5000);
  }

  endCall() {
    if (this.autoEndTimeout) clearTimeout(this.autoEndTimeout);
    this.showCallModal = false;
    this.showSummary = true;
  }

  closeSummary() {
    this.showSummary = false;
    this.callingPatient = null;
  }

  // REPLY LOGIC
  openReply(m: any) {
    this.selectedId = m.id;
    this.selectedMessageName = m.name;
    this.replyText = '';
  }

  sendReply() {
    if (!this.replyText.trim()) return;
    this.service.reply(this.selectedId!, this.replyText).subscribe(() => {
      this.selectedId = null;
      this.loadAll();
    });
  }

  get paginatedMessages() {
    const start = (this.currentPage - 1) * this.pageSize;
    return this.messages.slice(start, start + this.pageSize);
  }

  get totalPages() {
    return Math.ceil(this.messages.length / this.pageSize) || 1;
  }
}