
import { Component, Input, OnInit } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';
import { Subject, Subscription, takeUntil } from 'rxjs';
import { AppConfig } from 'src/app/app-config';
import { Visitor } from 'src/app/models/visitor.model';
import { NotifyService } from 'src/app/notify.service';
import { VisitorService } from 'src/app/services/visitor.service';
import { WebSocketService } from 'src/app/services/web-socket.service';
import { DashboardCommunicationService } from 'src/app/shared/dashboard-communication.service';

@Component({
  selector: 'app-report',
  templateUrl: './report.component.html',
  styleUrls: ['./report.component.css']
})
export class ReportComponent implements OnInit {
  // Add any properties or methods needed for the admin dashboard component
  @Input() isLoading: boolean = false;
  visitor!: Visitor;
  visitors: Visitor[] = [];
  selectedVisitor: any;
  p: number = 1; // Current page
  itemsPerPage: number = 10; // Default items per page
  pageSizes: number[] = [5, 10, 20, 50]; // Available page
  startDate!: string; // Start date for filtering
  endDate!: string; // End date for filtering
  private wsSubscription!: Subscription;
  audio!: HTMLAudioElement;
  highlightedVisitorIds: number[] = [];
  reportForm!: FormGroup;
  fromDate: string = '';
  toDate: string = '';
  private visitorDataUpdatedSubscription!: Subscription;
  private destroy$ = new Subject<void>();
  loading: boolean = false;

  constructor(private visitorService: VisitorService, private toastr: NotifyService, private dashboardCommunicationService: DashboardCommunicationService, private webSocketService: WebSocketService) { }

  ngOnInit(): void {
    console.log("Admin Dashboard Component Loaded");
    this.reportForm = new FormGroup({
      fromDate: new FormControl(null, [Validators.required]),
      toDate: new FormControl(null, [Validators.required])
    });
    this.visitorDataUpdatedSubscription = this.dashboardCommunicationService.visitorDataUpdated.pipe(takeUntil(this.destroy$)).subscribe(() => {
      console.log('Visitor data updated, fetching new data...');
      this.fetchVisitors();
    });

    this.wsSubscription = this.webSocketService.getUpdatedVisitors().pipe(takeUntil(this.destroy$)).subscribe(
      (updatedVisitors: Visitor[]) => {
        this.fetchVisitors();
        updatedVisitors.forEach((updatedVisitor) => {
          const existingVisitor = this.visitors.find(v => v.id === updatedVisitor.id);
          if (existingVisitor) {
            Object.assign(existingVisitor, updatedVisitor);
          } else {
            this.visitors.push(updatedVisitor);
          }
        });
        console.log('Visitor list updated with new data:', this.visitors);
      },
      (err) => console.error('WebSocket error:', err)
    );

    this.wsSubscription = this.webSocketService.getNotifications().pipe(takeUntil(this.destroy$)).subscribe(
      (updatedVisitor: Visitor) => {
        const visitor = this.visitors.find(v => v.id === updatedVisitor.id);
        if (visitor) {
          visitor.acceptance = updatedVisitor.acceptance;
        } else {
          console.warn(`Visitor with ID ${updatedVisitor.id} not found.`);
        }
      },
      (err) => console.error('WebSocket error:', err)
    );

    this.fetchVisitors();
  }

  ngOnDestroy(): void {
    // Unsubscribe from WebSocket to avoid memory leaks
    this.destroy$.next();
    this.destroy$.complete();
    if (this.wsSubscription) {
      this.wsSubscription.unsubscribe();
    }
    if (this.visitorDataUpdatedSubscription) {
      this.visitorDataUpdatedSubscription.unsubscribe();
    }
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

  fetchVisitors() {
    this.loading = true;
    this.visitorService.fetchVisitors().subscribe(
      (visitors: Visitor[]) => {
        this.loading = false;
        this.visitors = visitors;
      },
      (error) => {
        this.loading = false;
        console.error('Error fetching visitors:', error);
        // alert('Failed to fetch visitors. Please try again later.');
      }
    );
  }

  highlightVisitor(visitorId: number): void {
    // Add visitor ID to the highlighted array
    this.highlightedVisitorIds.push(visitorId);

    // Remove the highlight after 5 seconds
    setTimeout(() => {
      this.highlightedVisitorIds = this.highlightedVisitorIds.filter(id => id !== visitorId);
    }, 5000);
  }

  filterVisitors() {
    const filteredVisitors = this.visitors.filter(visitor => {
      const visitDate = new Date(visitor.timeOfVisit);
      const start = this.startDate ? new Date(this.startDate) : null;
      const end = this.endDate ? new Date(this.endDate) : null;

      // Validate date formats and filter visitors
      return (!start || visitDate >= start) && (!end || visitDate <= end);
    });

    return filteredVisitors;
  }

  // Method to reset filters
  resetFilters() {
    this.startDate = "";
    this.endDate = "";
    this.p = 1; // Reset to the first page
  }

  onPageSizeChange(event: Event) {
    this.itemsPerPage = +(event.target as HTMLSelectElement).value;
    this.p = 1; // Reset to the first page
  }

  viewVisitorDetails(visitor: Visitor): void {
    this.selectedVisitor = visitor;
    console.log('Selected Visitor:', this.selectedVisitor);
  }

  getInitials(name: string): string {
    const names = name.split(' ');
    const firstNameInitial = names[0]?.charAt(0).toUpperCase();
    const middleNameInitial = names[1]?.charAt(0).toUpperCase();
    const lastNameInitial = names[2]?.charAt(0).toUpperCase();
    return (firstNameInitial || '') + (middleNameInitial || '') + (lastNameInitial || '');
  }

  // downloadReport(): void {
  //   if (this.reportForm.valid) {
  //     this.toastr.showInfo("Please wait report is being downloaded.");
  //     this.visitorService.downloadReport(this.reportForm.value).subscribe({
  //       next: (blob) => {
  //         const url = window.URL.createObjectURL(blob);
  //         const a = document.createElement('a');
  //         a.href = url;
  //         a.download = 'Visitor_Report.xlsx'; // Set the desired file name
  //         a.click();
  //         window.URL.revokeObjectURL(url); // Clean up the object URL
  //         this.toastr.showSuccess('Report downloaded successfully!');
  //       },
  //       error: (err) => {
  //         console.error('Error downloading report:', err);
  //         this.toastr.showError('Failed to download the report. Please try again.');
  //       }
  //     });
  //   } else {
  //     this.toastr.showWarning('Please select valid dates before downloading the report.');
  //   }
  // }

  downloadReport(): void {

    // Get form control values and convert to Date objects
    const fromDate = new Date(this.reportForm.get('fromDate')?.value);
    const toDate = new Date(this.reportForm.get('toDate')?.value);

    // Check if fromDate is prior to toDate
    if (fromDate >= toDate) {
      this.toastr.clearToasts();
      this.toastr.showError('From Date should be earlier than To Date.');
      return; // Stop the function execution
    }

    if (this.reportForm.valid) {
      this.toastr.clearToasts(); // Clear any existing toast
      this.toastr.showInfo("Please wait, the report is being downloaded.");
      this.visitorService.downloadReport(this.reportForm.value).subscribe({
        next: (blob) => {
          const url = window.URL.createObjectURL(blob);
          const a = document.createElement('a');
          a.href = url;
          a.download = 'Visitor_Report.xlsx'; // Set the desired file name
          a.click();
          window.URL.revokeObjectURL(url); // Clean up the object URL
          this.toastr.clearToasts(); // Clear the "Please wait" message
          this.toastr.showSuccess('Report downloaded successfully!');
        },
        error: (err) => {
          console.error('Error downloading report:', err);
          this.toastr.clearToasts(); // Clear the "Please wait" message
          this.toastr.showError('Failed to download the report. Please try again.');
        }
      });
    } else {
      this.toastr.clearToasts(); // Clear any existing toast
      this.toastr.showWarning('Please select valid dates before downloading the report.');
    }
  }

}
