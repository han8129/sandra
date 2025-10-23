import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { IndexComponent } from '@page/schedule/index/index.component'
import { ScheduleService } from '@feature/schedule/data/schedule.service';


const routes: Routes = [
  { path: '', component: IndexComponent }
];

@NgModule({
    imports: [RouterModule.forChild(routes)],
    providers: [
        ScheduleService
    ]
})
export class ScheduleModule { }
