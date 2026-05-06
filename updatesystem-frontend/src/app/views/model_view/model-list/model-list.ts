import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

// Material Imports
import { MatTableModule } from '@angular/material/table';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTooltipModule } from '@angular/material/tooltip';

// ÄNDERUNG: ModelService statt RuleService
import { ModelService } from '@api/model.service';
import { Model } from '@model/model';

@Component({
  selector: 'app-model-list',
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
    MatTooltipModule
  ],
  templateUrl: './model-list.html',
  styleUrl: './model-list.sass'
})
export class ModelList implements OnInit {

  models: Model[] = [];
  filteredModels: Model[] = [];

  searchTerm: string = '';

  displayedColumns: string[] = ['id', 'name', 'actions'];

  // ÄNDERUNG: Injection von ModelService
  constructor(private modelService: ModelService) {}

  ngOnInit(): void {
    this.loadModels();
  }

  loadModels(): void {
    // ÄNDERUNG: listModels() ist der Standard-Name im OpenAPI-Generator
    this.modelService.listModels().subscribe({
      next: (data: any) => {
        this.models = data;
        this.filteredModels = data;
      },
      error: (err: any) => console.error('Fehler beim Laden', err)
    });
  }

  applyFilter(): void {
    const term = this.searchTerm.toLowerCase();
    this.filteredModels = this.models.filter(model =>
      model.name.toLowerCase().includes(term)
    );
  }

  editModel(model: Model) {
    alert('Bearbeiten: ' + model.name);
  }

  deleteModel(model: Model) {
    alert('Löschen: ' + model.name);
  }
}
