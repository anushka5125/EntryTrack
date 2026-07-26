import { EventEmitter, Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class DashboardCommunicationService {
  visitorDataUpdated: EventEmitter<void> = new EventEmitter();
  constructor() { }

  notifyDashboardUpdate(): void {
    this.visitorDataUpdated.emit();
  }
}
