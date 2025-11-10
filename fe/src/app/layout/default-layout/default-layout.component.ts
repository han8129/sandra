import { Component, ViewChild } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule, MatMenuTrigger } from '@angular/material/menu';
import { MatTabLink, MatTabNav } from '@angular/material/tabs';
import { MatToolbarModule } from '@angular/material/toolbar';
@Component({
  selector: 'app-default-layout',
    imports: [
        RouterOutlet,
        MatButtonModule,
        MatIconModule,
        MatMenuModule,
        MatTabLink,
        MatTabNav,
        MatToolbarModule,  ],
  templateUrl: './default-layout.component.html',
  styleUrl: './default-layout.component.sass'
})
export class DefaultLayoutComponent {
@ViewChild(MatMenuTrigger) menuTrigger!: MatMenuTrigger;

  // ------------------------------------------------------------------
  // Menu actions – extend as needed
  // ------------------------------------------------------------------
  onVoiceNote() {
    alert('Starting voice note… (Web Speech API will go here)');

      // change button icon
      // disable other option
  }

  onNewSchedule() {
      // change button icon
      // disable other option
    alert('Opening schedule dialog…');
  }

  onResearch() {
    this.menuTrigger.closeMenu();
  }
}
