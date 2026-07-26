import { animate, state, style, transition, trigger } from '@angular/animations';
import { Component, Input, OnInit } from '@angular/core';

@Component({
  selector: 'app-confirmation-message',
  templateUrl: './confirmation-message.component.html',
  styleUrls: ['./confirmation-message.component.css'],
  animations: [
    trigger('fade', [
      state('void', style({ opacity: 0 })),
      transition(':enter', [
        animate(300, style({ opacity: 1 }))
      ]),
      transition(':leave', [
        animate(300, style({ opacity: 0 }))
      ])
    ])
  ]
})
export class ConfirmationMessageComponent implements OnInit {
  @Input() message: string = '';
  show: boolean = false;
  constructor() { }

  ngOnInit(): void {
    this.show = true;
    setTimeout(() => {
      this.show = false;
    }, 3000);
  }
}
