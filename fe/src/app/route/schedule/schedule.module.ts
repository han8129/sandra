import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ScheduleIndexComponent } from '@page/schedule/schedule-index/schedule-index.component'
import { ScheduleService } from '@feature/schedule/data/schedule.service';


const routes: Routes = [
  { path: '', component: ScheduleIndexComponent }
];

@NgModule({
    imports: [RouterModule.forChild(routes)],
    providers: [
        ScheduleService
    ]
})
export class ScheduleModule { }
