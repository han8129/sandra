import { Component } from '@angular/core';
import { NavComponent } from '@shared/nav/nav.component';
import { DefaultLayoutComponent } from '@app/layout/default-layout/default-layout.component';

@Component({
  selector: 'app-root',
  imports: [NavComponent, DefaultLayoutComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.sass'
})
export class AppComponent {
  title = 'fe';
}
