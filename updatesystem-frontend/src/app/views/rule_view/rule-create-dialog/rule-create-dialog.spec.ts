import { ComponentFixture, TestBed } from '@angular/core/testing';

import { RuleCreateDialog } from './rule-create-dialog';

describe('RuleCreateDialog', () => {
  let component: RuleCreateDialog;
  let fixture: ComponentFixture<RuleCreateDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [RuleCreateDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(RuleCreateDialog);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
