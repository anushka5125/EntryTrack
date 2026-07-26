import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent implements OnInit {
  contactForm!: FormGroup;
  constructor(private fb: FormBuilder, private router: Router) { }

  ngOnInit(): void {
    this.contactForm = this.fb.group({
      contact: ['', [Validators.required, Validators.pattern(/^\d{10}$/), Validators.maxLength(10)]]
    })
  }
  get f() {
    return this.contactForm.controls
  }
  ShowVisitorForm() {
    console.log("Form value", this.contactForm.value.contact);
    if (this.contactForm.valid) {
      const conatct = this.contactForm.value.contact
      localStorage.setItem('contact', conatct)
      this.router.navigateByUrl('visitor-form')
    }
  }

}
