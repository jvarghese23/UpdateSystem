import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [MatToolbarModule, MatIconModule, MatButtonModule],
  templateUrl: './header.html',
  styleUrl: './header.sass'
})
export class Header {
  // Input: Titel der App (Standard: Updatesystem)
  @Input() title: string = 'Updatesystem';

  // Input: Name des Users (Standard: Admin)
  @Input() username: string = 'Admin';

  // Output: Event wenn auf Logout geklickt wird
  @Output() logout = new EventEmitter<void>();

  onLogout(): void {
    this.logout.emit();
  }
}
