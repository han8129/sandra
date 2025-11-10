import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { NavComponent } from '@shared/nav/nav.component';
import { DefaultLayoutComponent } from '@app/layout/default-layout/default-layout.component';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, NavComponent, DefaultLayoutComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.sass'
})
export class AppComponent {
  title = 'fe';
}
