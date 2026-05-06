import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { MatTableModule } from '@angular/material/table';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';
import { MatChipsModule } from '@angular/material/chips';

// ANPASSUNG: Generierte Dateien nutzen
import { SoftwareVersionService } from '@api/softwareVersion.service';
import { SoftwareVersion } from '@model/softwareVersion';

@Component({
  selector: 'app-softwareversion-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatTableModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatTooltipModule,
    MatChipsModule
  ],
  templateUrl: './softwareversion-list.html',
  styleUrl: './softwareversion-list.sass'
})
export class SoftwareversionList implements OnInit {

  versions: SoftwareVersion[] = [];
  filteredVersions: SoftwareVersion[] = [];
  searchTerm: string = '';

  displayedColumns: string[] = ['build', 'model', 'version', 'channel', 'info', 'actions'];

  // ANPASSUNG: SoftwareVersionService injizieren
  constructor(private versionService: SoftwareVersionService) {}

  ngOnInit(): void {
    this.loadVersions();
  }

  loadVersions(): void {
    // ANPASSUNG: listSoftwareVersions() statt getAllVersions()
    // Generierte APIs benötigen meist die Model-ID. Hier '1' als Beispiel.
    this.versionService.listSoftwareVersions(1).subscribe({
      next: (data: any) => {
        this.versions = data;
        this.filteredVersions = data;
      },
      error: (err: any) => console.error('Fehler:', err)
    });
  }

  applyFilter(): void {
    const term = this.searchTerm.toLowerCase();
    this.filteredVersions = this.versions.filter(v =>
      // ANPASSUNG: buildNr (CamelCase) statt build_number
      (v.buildNr && v.buildNr.toString().includes(term)) ||
      (v.channel && v.channel.toLowerCase().includes(term)) ||
      // ANPASSUNG: info heißt im generierten Model oft 'description' oder existiert nicht.
      // Ich lasse es stehen, falls dein Backend es sendet, nutze aber 'as any' zur Sicherheit.
      ((v as any).info && (v as any).info.toLowerCase().includes(term)) ||
      (v as any).model?.name?.toLowerCase().includes(term)
    );
  }

  // Helper für die Anzeige "7.50.0"
  formatVersionString(v: SoftwareVersion): string {
    // ANPASSUNG: major, minor, patch (ohne 'version_' Prefix)
    return `${v.major}.${v.minor}.${v.patch}`;
  }

  // ANPASSUNG: buildNr
  editVersion(v: SoftwareVersion) { alert('Edit ' + v.buildNr); }
  deleteVersion(v: SoftwareVersion) { alert('Delete ' + v.buildNr); }
}
