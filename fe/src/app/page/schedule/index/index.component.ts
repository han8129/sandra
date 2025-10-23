import { Component, OnInit, inject } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ScheduleService } from '@feature/schedule/data/schedule.service';
import { MatDialog } from '@angular/material/dialog';
import { FormsModule } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatListModule } from '@angular/material/list';
import { MatButtonModule } from '@angular/material/button';
import { MatDialogModule } from '@angular/material/dialog';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';

@Component({
  selector: 'app-index',
  imports: [
    MatFormFieldModule,
    MatInputModule,
    MatListModule,
    MatButtonModule,
    MatDialogModule,
    MatDatepickerModule,
    MatNativeDateModule,
    FormsModule,
    DatePipe
  ],
  templateUrl: './index.component.html',
  styleUrl: './index.component.sass'
})
export class IndexComponent implements OnInit {
  schedules: any[] = [];
  newEvent = { title: '', time: new Date() };
  private scheduleService = inject(ScheduleService);

  ngOnInit() {
    this.scheduleService.getSchedules().subscribe((schedules) => {
      this.schedules = schedules;
    });
  }

  addSchedule() {
    if (this.newEvent.title.trim()) {
        this.scheduleService.addSchedule(this.newEvent).subscribe(() => {
            this.newEvent = { title: '', time: new Date() };
            this.ngOnInit();
        });
    }
  }
}
