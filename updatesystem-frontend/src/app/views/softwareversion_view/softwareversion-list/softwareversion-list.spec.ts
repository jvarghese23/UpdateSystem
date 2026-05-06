import { ComponentFixture, TestBed } from '@angular/core/testing';
import {provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';

import { provideHttpClientTesting } from '@angular/common/http/testing';

import { SoftwareversionList } from './softwareversion-list';

describe('SoftwareversionList', () => {
  let component: SoftwareversionList;
  let fixture: ComponentFixture<SoftwareversionList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SoftwareversionList],

      providers:[
        provideHttpClient(withInterceptorsFromDi()),

        provideHttpClientTesting(),
      ],

    })
    .compileComponents();

    fixture = TestBed.createComponent(SoftwareversionList);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
