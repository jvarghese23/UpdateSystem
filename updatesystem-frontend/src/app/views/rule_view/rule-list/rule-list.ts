import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

// Material Imports
import { MatTableModule } from '@angular/material/table';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatSelectModule } from '@angular/material/select';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatDialog, MatDialogModule } from '@angular/material/dialog';
import { MatCardModule } from '@angular/material/card';
import { MatTooltipModule } from '@angular/material/tooltip';

// --- GENERIERTE API IMPORTS ---

// --- NEUE IMPORTS ÜBER DEIN ALIAS ---
import { RuleService } from '@api/rule.service';
import { ModelService } from '@api/model.service';
import { SoftwareVersionService } from '@api/softwareVersion.service';

import { Rule } from '@model/rule';
import { Model } from '@model/model';
import { SoftwareVersion } from '@model/softwareVersion';

@Component({
  selector: 'app-rule-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatTableModule,
    MatFormFieldModule,
    MatSelectModule,
    MatInputModule,
    MatButtonModule,
    MatIconModule,
    MatSlideToggleModule,
    MatDialogModule,
    MatCardModule,
    MatTooltipModule
  ],
  templateUrl: './rule-list.html',
  styleUrl: './rule-list.sass'
})
export class RuleListComponent implements OnInit {

  // Datenlisten
  models: Model[] = [];
  versions: SoftwareVersion[] = [];
  rules: Rule[] = [];
  filteredRules: Rule[] = [];

  // Filter-Auswahl
  selectedModelId: number | null = null;
  selectedBuildNr: number | null = null;
  searchTerm: string = '';

  displayedColumns: string[] = ['active', 'description', 'model', 'version', 'actions'];

  constructor(
    private ruleService: RuleService,
    private modelService: ModelService,
    private versionService: SoftwareVersionService,
    private dialog: MatDialog
  ) {}

  ngOnInit(): void {
    this.loadModels();
  }

  // 1. Modelle laden
  loadModels(): void {
    this.modelService.listModels().subscribe({
      next: (data: any) => this.models = data,
      error: (err: any) => console.error('Fehler beim Laden der Modelle', err)
    });
  }

  // 2. Versionen laden
  onModelChange(): void {
    this.versions = [];
    this.selectedBuildNr = null;
    this.rules = [];
    this.filteredRules = [];

    if (this.selectedModelId) {
      this.versionService.listSoftwareVersions(this.selectedModelId).subscribe({
        next: (data: any) => this.versions = data,
        error: (err: any) => console.error('Fehler beim Laden der Versionen', err)
      });
    }
  }

  // 3. Regeln laden
  onVersionChange(): void {
    this.loadRules();
  }

  loadRules(): void {
    if (!this.selectedModelId || !this.selectedBuildNr) return;

    this.ruleService.listRules(this.selectedModelId, this.selectedBuildNr).subscribe({
      next: (data: any) => {
        this.rules = data;
        this.applyFilter();
      },
      error: (err: any) => console.error('Fehler beim Laden der Regeln', err)
    });
  }

  applyFilter(): void {
    const term = this.searchTerm.toLowerCase();
    this.filteredRules = this.rules.filter(rule =>
      (rule.description && rule.description.toLowerCase().includes(term))
    );
  }



  // --- HELPER ---

  getModelName(): string {
    if (!this.selectedModelId) return '-';
    const found = this.models.find(m => m.id === this.selectedModelId);
    return found ? found.name : '-';
  }

  formatVersion(): string {
    if (this.selectedBuildNr && this.versions.length > 0) {
      const ver = this.versions.find(v => v.buildNr === this.selectedBuildNr);
      if (ver) return `${ver.major}.${ver.minor}.${ver.patch}`;
    }
    return '-';
  }
}
