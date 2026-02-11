import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AppointmentService } from '../../../services/appointment.service';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-history-appointments',
  standalone: true,
  imports: [CommonModule,RouterModule],
  templateUrl: './history-appointments.component.html',
  styleUrls: ['./history-appointments.component.css']
})
export class HistoryAppointmentsComponent implements OnInit {

  appointments: any[] = [];

  constructor(
    private appointmentService: AppointmentService
  ) {}

  ngOnInit(): void {
    this.loadHistory();
  }

  loadHistory() {

    this.appointmentService.getAllAppointments().subscribe({

      next: (res) => {

        const today = new Date();
        today.setHours(0,0,0,0);

        this.appointments = (res.data || []).filter((appt: any) => {

          const apptDate = new Date(appt.appointmentDate);
          apptDate.setHours(0,0,0,0);

          // Only Past
          return apptDate < today;

        });

      },

      error: (err) => console.error(err)

    });

  }

}
