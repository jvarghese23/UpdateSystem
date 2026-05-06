import { Component, signal } from '@angular/core';
import { RouterOutlet, RouterModule } from '@angular/router';
// Material Modules
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';

// NEU: Import der Header Klasse aus deiner Datei
import { Header } from './components/header/header';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    RouterOutlet,
    RouterModule,
    MatSidenavModule,
    MatListModule,
    MatButtonModule,
    MatIconModule,
    Header
  ],
  templateUrl: './app.html',
  styleUrl: './app.sass'
})
export class App {
  protected readonly title = signal('updatesystem-frontend');

  // Dummy User für die Anzeige im Header
  protected readonly currentUser = 'Admin';

  // Logout Logik
  handleLogout() {
    console.log('Logout ausgeführt');
  }
}
