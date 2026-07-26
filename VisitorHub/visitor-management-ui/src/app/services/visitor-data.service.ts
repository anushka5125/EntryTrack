import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { VisitorService } from './visitor.service';
import { Visitor } from '../models/visitor.model';

@Injectable({
  providedIn: 'root'
})
export class VisitorDataService {
  private visitorsSubject = new BehaviorSubject<Visitor[]>([]); // Holds the current visitors
  visitors$ = this.visitorsSubject.asObservable(); // Observable for components to subscribe to

  constructor(private visitorService: VisitorService) { }

  // Method to fetch visitors and update the subject
  fetchVisitors(): void {
    this.visitorService.fetchVisitors().subscribe(
      (visitors: Visitor[]) => {
        this.visitorsSubject.next(visitors); // Update the BehaviorSubject with new data
      },
      (error) => {
        console.error('Error fetching visitors:', error);
      }
    );
  }

  // Method to update a specific visitor if needed
  updateVisitor(visitor: Visitor): void {
    const visitors = this.visitorsSubject.getValue();
    const index = visitors.findIndex((v) => v.id === visitor.id);
    if (index !== -1) {
      visitors[index] = visitor;
      this.visitorsSubject.next([...visitors]); // Trigger update
    }
  }
}
