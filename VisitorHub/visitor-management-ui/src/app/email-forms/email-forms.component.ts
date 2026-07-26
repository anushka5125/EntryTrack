import { Component, OnInit } from '@angular/core';
import { VisitorService } from '../services/visitor.service';
import { Visitor } from '../models/visitor.model';
import { ActivatedRoute } from '@angular/router';
import { AppConfig } from '../app-config';

@Component({
  selector: 'app-email-forms',
  templateUrl: './email-forms.component.html',
  styleUrls: ['./email-forms.component.css']
})
export class EmailFormsComponent implements OnInit {
  visitor!: Visitor;
  visitorId!: number;
  currentDate: Date = new Date();
  isAcceptMessageVisible: boolean = false;
  isRejectMessageVisible: boolean = false;
  loading: boolean = false;
  constructor(private route: ActivatedRoute, private visitorService: VisitorService) { }

  ngOnInit(): void {
    this.visitorId = +this.route.snapshot.paramMap.get('visitorId')!;
    if (isNaN(this.visitorId) || this.visitorId <= 0) {
      console.error('Invalid Visitor ID in the URL');
      return;
    }
    this.fetchVisitor(this.visitorId);
  }

  getImageUrl(imagePath: string): string {
    if (!imagePath) return '';
    // Convert backslashes to forward slashes
    const normalizedPath = imagePath.replace(/\\/g, '/');
    const fileName = this.getFileNameFromPath(normalizedPath);
    console.log("File name:: ", fileName);
    const finalUrl = AppConfig.apiUrl + AppConfig.fetchVisitorImageUrl + fileName;
    return `${finalUrl}`;
  }

  getFileNameFromPath(filePath: string): string {
    return filePath.split('/').pop() || ''; // Extract the last part of the path
  }

  fetchVisitor(visitorId: number) {
    this.loading = true;
    this.visitorService.fetchVisitor(visitorId).subscribe({
      next: (visitor: Visitor) => {
        this.loading = false;
        this.visitor = visitor;
        console.log('Visitor info fetched successfully!', visitor);
      },
      error: (err: any) => {
        this.loading = false;
        console.error('Error fetching visitor info:', err);
      }
    });
  }

  acceptRequest(visitorId: number): void {

    if (!visitorId) {
      console.error('Visitor ID is missing!');
      return;
    }
    this.loading = true;
    this.visitorService.acceptVisitorRequestViaEmail(visitorId).subscribe({
      next: () => {
        this.loading = false;
        console.log('Visitor request accepted successfully!');
        this.visitor.acceptance = 'ACCEPTED';
        this.isAcceptMessageVisible = true;

        // setTimeout(() => {
        //   this.isAcceptMessageVisible = false;
        // }, 5000);
        // Optionally update the status or show a success message
        // Prompt user to confirm closing the page
        // if (window.confirm('Do you want to close the page?')) {
        //   window.close(); // Close the page (only works if opened via window.open())
        // }
      },
      error: (error) => {
        console.error('Error accepting visitor:', error);
      }
    });
  }

  rejectRequest(visitorId: number): void {
    if (!visitorId) {
      console.error('Visitor ID is missing!');
      return;
    }
    this.loading = true;
    // Implement rejection logic here
    this.visitorService.rejectVisitorRequestViaEmail(visitorId).subscribe({
      next: () => {
        this.loading = false;
        console.log('Visitor request rejected successfully!');
        // Optionally update the status or show a success message
        this.visitor.acceptance = 'REJECTED';  // Updating the visitor's acceptance status
        this.isRejectMessageVisible = true;

        // Automatically hide the reject message after 5 seconds
        // setTimeout(() => {
        //   this.isRejectMessageVisible = false;
        // }, 5000);
        // // Prompt user to confirm closing the page
        // if (window.confirm('Do you want to close the page?')) {
        //   window.close(); // Close the page (only works if opened via window.open())
        // }
      },
      error: (error) => {
        this.loading = false;
        console.error('Error rejecting visitor:', error);
      }
    });
  }

  getInitials(name: string): string {
    const names = name.split(' ');
    const firstNameInitial = names[0]?.charAt(0).toUpperCase();
    const middleNameInitial = names[1]?.charAt(0).toUpperCase();
    const lastNameInitial = names[2]?.charAt(0).toUpperCase();
    return (firstNameInitial || '') + (middleNameInitial || '') + (lastNameInitial || '');
  }

}
