import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { DoctorAvailability, DoctorAvailabilityService } from '../../services/doctor-availability.service';

type Day =
  | 'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY'
  | 'FRIDAY' | 'SATURDAY' | 'SUNDAY';

@Component({
  selector: 'app-doctor-availability',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './doctor-availability.component.html',
  styleUrls: ['./doctor-availability.component.css']
})
export class DoctorAvailabilityComponent implements OnInit {
  doctorId!: number;

  days: Day[] = ['MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY'];

  // New availability form model
  newAvailability = {
    dayOfWeek: '' as Day | '',
    startTime: '',
    endTime: ''
  };

  // List of current rows
  availabilities: DoctorAvailability[] = [];

  // Editing state
  editingId: number | null = null;
  editRow: { dayOfWeek: Day; startTime: string; endTime: string } | null = null;

  loading = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private availabilityService: DoctorAvailabilityService
  ) {}
// Add these properties to your class
hours: string[] = ['01','02','03','04','05','06','07','08','09','10','11','12'];
minutes: string[] = ['00','15','30','45'];
periods: string[] = ['AM', 'PM'];

// Form models for the dropdowns
startModel = { h: '09', m: '00', p: 'AM' };
endModel = { h: '05', m: '00', p: 'PM' };

// HELPER: Convert the dropdown selection back to 24h for your API
convertTo24h(h: string, m: string, p: string): string {
  let hour = parseInt(h);
  if (p === 'PM' && hour < 12) hour += 12;
  if (p === 'AM' && hour === 12) hour = 0;
  return `${hour.toString().padStart(2, '0')}:${m}`;
}
  ngOnInit(): void {
    this.doctorId = Number(this.route.snapshot.paramMap.get('doctorId') || this.route.snapshot.paramMap.get('id'));
    if (!this.doctorId) {
      alert('Doctor ID not found in route.');
      this.router.navigate(['/']);
      return;
    }
    this.loadAvailabilities();
  }

  // Load rows for this doctor
 loadAvailabilities(): void {
    this.loading = true;
    this.availabilityService.getAvailabilityByDoctor(this.doctorId).subscribe({
      next: (rows) => {
        // Sort and assign
        this.availabilities = this.sortAvailabilities(rows || []);
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
      }
    });
  }
  // Add new row
  addAvailability(): void {
    this.newAvailability.startTime = this.convertTo24h(this.startModel.h, this.startModel.m, this.startModel.p);
  this.newAvailability.endTime = this.convertTo24h(this.endModel.h, this.endModel.m, this.endModel.p);
    if (!this.newAvailability.dayOfWeek || !this.newAvailability.startTime || !this.newAvailability.endTime) {
      alert('Please select day, start time, and end time.');
      return;
    }
    if (!this.isTimeRangeValid(this.newAvailability.startTime, this.newAvailability.endTime)) {
      alert('End time must be after start time.');
      return;
    }

    const payload = {
      dayOfWeek: this.newAvailability.dayOfWeek.toString(),
      startTime: this.newAvailability.startTime, // "HH:mm"
      endTime: this.newAvailability.endTime
    };

    this.availabilityService.addAvailability(this.doctorId, payload).subscribe({
      next: () => {
        this.newAvailability = { dayOfWeek: '', startTime: '', endTime: '' };
        this.loadAvailabilities();
      },
      error: (err) => {
        console.error('Add failed', err);
        alert('Failed to add availability.');
      }
    });
  }

  // Begin editing a row
  beginEdit(row: DoctorAvailability): void {
    this.editingId = row.doctorAvailibilityId;
    this.editRow = {
      dayOfWeek: row.dayOfWeek,
      startTime: row.startTime,
      endTime: row.endTime
    };
  }

  // Save edit
  saveEdit(row: DoctorAvailability): void {
    if (!this.editRow) return;

    if (!this.isTimeRangeValid(this.editRow.startTime, this.editRow.endTime)) {
      alert('End time must be after start time.');
      return;
    }

    this.availabilityService.updateAvailability(row.doctorAvailibilityId, {
      dayOfWeek: this.editRow.dayOfWeek,
      startTime: this.editRow.startTime,
      endTime: this.editRow.endTime
    }).subscribe({
      next: () => {
        this.editingId = null;
        this.editRow = null;
        this.loadAvailabilities();
      },
      error: (err) => {
        console.error('Update failed', err);
        alert('Failed to update availability.');
      }
    });
  }

  cancelEdit(): void {
    this.editingId = null;
    this.editRow = null;
  }

  // Delete row
  deleteAvailability(row: DoctorAvailability): void {
    if (!confirm('Delete this availability?')) return;

    this.availabilityService.deleteAvailability(row.doctorAvailibilityId).subscribe({
      next: () => this.loadAvailabilities(),
      error: (err) => {
        console.error('Delete failed', err);
        alert('Failed to delete availability.');
      }
    });
  }

  // Helpers
  private isTimeRangeValid(start: string, end: string): boolean {
    // Compare in "HH:mm"
    return start < end;
  }

  private sortAvailabilities(rows: DoctorAvailability[]): DoctorAvailability[] {
    const dayIndex: Record<Day, number> = {
      MONDAY: 1, TUESDAY: 2, WEDNESDAY: 3, THURSDAY: 4,
      FRIDAY: 5, SATURDAY: 6, SUNDAY: 7
    };
    return rows.slice().sort((a, b) => {
      const d = dayIndex[a.dayOfWeek as Day] - dayIndex[b.dayOfWeek as Day];
      if (d !== 0) return d;
      return a.startTime.localeCompare(b.startTime);
    });
  }

  formatTime12h(time: string): string {
    if (!time) return '';
    const [hours, minutes] = time.split(':');
    let h = parseInt(hours);
    const ampm = h >= 12 ? 'PM' : 'AM';
    h = h % 12 || 12;
    return `${h}:${minutes} ${ampm}`;
  }
}