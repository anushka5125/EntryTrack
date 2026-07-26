
import { Component, Input, OnInit, SimpleChanges } from '@angular/core';
import { Router } from '@angular/router';
import { Offcanvas } from 'bootstrap';
import { Subject, Subscription, takeUntil } from 'rxjs';
import { AppConfig } from 'src/app/app-config';
import { Visitor } from 'src/app/models/visitor.model';
import { NotifyService } from 'src/app/notify.service';
import { VisitorDataService } from 'src/app/services/visitor-data.service';
import { VisitorService } from 'src/app/services/visitor.service';
import { WebSocketService } from 'src/app/services/web-socket.service';
import { DashboardCommunicationService } from 'src/app/shared/dashboard-communication.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  // Add any properties or methods needed for the admin dashboard component
  @Input() isLoading: boolean = false;
  visitor!: Visitor;
  visitors: Visitor[] = [];
  selectedVisitor: any;
  p: number = 1;
  itemsPerPage: number = 10;
  pageSizes: number[] = [5, 10, 20, 50];
  startDate!: string;
  endDate!: string;
  // private wsSubscription!: Subscription;
  audio!: HTMLAudioElement;
  highlightedVisitorIds: number[] = [];
  visitorImage: any
  visitorCounts: Map<string, any[]> | undefined;
  visitorStats: { label: string; count: number; color: string; icon: string; visitors: Visitor[] }[] = [];
  selectedStat: any;
  private visitorDataUpdatedSubscription!: Subscription;
  private wsUpdatedVisitorsSubscription!: Subscription;
  private wsNotificationsSubscription!: Subscription;
  private apiInterval: any;
  previousStatus: string | null = null;
  private destroy$ = new Subject<void>();
  loading: boolean = false;
  constructor(private visitorService: VisitorService, private webSocketService: WebSocketService, private visitorDataService: VisitorDataService, private router: Router, private dashboardCommunicationService: DashboardCommunicationService, private tostr: NotifyService) { }

  ngOnInit(): void {
    console.log("Admin Dashboard Component Loaded");
    this.visitorDataUpdatedSubscription = this.dashboardCommunicationService.visitorDataUpdated.pipe(takeUntil(this.destroy$)).subscribe(() => {
      console.log('Visitor data updated, fetching new data...');
      this.fetchVisitors();
      this.loadVisitorStats();
    });
    this.loadVisitorStats();

    this.wsNotificationsSubscription = this.webSocketService.getUpdatedVisitors().pipe(takeUntil(this.destroy$)).subscribe(
      (updatedVisitors: Visitor[]) => {
        updatedVisitors.forEach((updatedVisitor) => {
          const existingVisitor = this.visitors.find(v => v.id === updatedVisitor.id);
          if (existingVisitor) {
            Object.assign(existingVisitor, updatedVisitor);
          } else {
            this.visitors.push(updatedVisitor);
          }
        });
        this.fetchVisitors();
        this.loadVisitorStats();
        console.log('Visitor list updated with new data:', this.visitors);
      },
      (err) => console.error('WebSocket error:', err)
    );

    this.wsUpdatedVisitorsSubscription = this.webSocketService.getNotifications().pipe(takeUntil(this.destroy$)).subscribe(
      (updatedVisitor: Visitor) => {
        this.fetchVisitors();
        this.loadVisitorStats();
        const visitor = this.visitors.find(v => v.id === updatedVisitor.id);
        if (visitor) {
          visitor.acceptance = updatedVisitor.acceptance;
          this.showStatusChangeToast(visitor.acceptance);
        } else {
          console.warn(`Visitor with ID ${updatedVisitor.id} not found.`);
        }
      },
      (err) => console.error('WebSocket error:', err)
    );

    // this.startPeriodicApiCalls();
    this.fetchVisitors();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
    if (this.wsUpdatedVisitorsSubscription) {
      this.wsUpdatedVisitorsSubscription.unsubscribe();
    }
    if (this.wsNotificationsSubscription) {
      this.wsNotificationsSubscription.unsubscribe();
    }
    if (this.visitorDataUpdatedSubscription) {
      this.visitorDataUpdatedSubscription.unsubscribe();
    }
    if (this.apiInterval) {
      clearInterval(this.apiInterval);
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['visitor'] && changes['visitor'].currentValue) {
      const currentStatus = changes['visitor'].currentValue.acceptance;
      if (this.previousStatus === 'PENDING' && (currentStatus === 'ACCEPTED' || currentStatus === 'REJECTED')) {
        this.showStatusChangeToast(currentStatus);
      }
      this.previousStatus = currentStatus; // Update the previous status
    }
  }

  showStatusChangeToast(status: string) {
    if (status === 'ACCEPTED') {
      this.tostr.showSuccess('Visitor has been accepted.');
    } else if (status === 'REJECTED') {
      this.tostr.showSuccess('Visitor has been rejected.');
    }
  }

  startPeriodicApiCalls() {
    this.apiInterval = setInterval(() => {
      console.log('Fetching visitors every 5 seconds...');
      this.fetchVisitors();
      this.loadVisitorStats();
    }, 5000); // 5000 ms = 5 seconds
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
      }
    );
  }

  filterVisitors() {
    const filteredVisitors = this.visitors.filter(visitor => {
      const visitDate = new Date(visitor.timeOfVisit);
      const start = this.startDate ? new Date(this.startDate) : null;
      const end = this.endDate ? new Date(this.endDate) : null;

      return (!start || visitDate >= start) && (!end || visitDate <= end);
    });

    return filteredVisitors;
  }

  resetFilters() {
    this.startDate = "";
    this.endDate = "";
    this.p = 1;
  }

  onPageSizeChange(event: Event) {
    this.itemsPerPage = +(event.target as HTMLSelectElement).value;
    this.p = 1;
  }

  // acceptRequest(visitorId: number): void {
  //   this.loading = true;
  //   this.visitorService.acceptVisitorRequest(visitorId).subscribe({
  //     next: () => {
  //       this.loading = false;
  //       // this.tostr.showSuccess('Visitor request accepted successfully')
  //       console.log('Visitor request accepted successfully!');
  //       this.dashboardCommunicationService.notifyDashboardUpdate();
  //     },
  //     error: (error) => {
  //       this.loading = false;
  //       console.error('Error accepting visitor:', error);
  //     },
  //   });
  // }

  acceptRequest(visitorId: number): void {
    this.loading = true;
    this.visitorService.acceptVisitorRequest(visitorId).subscribe({
      next: () => {
        this.loading = false;
        console.log('Visitor request accepted successfully!');

        // Notify the dashboard to update
        this.dashboardCommunicationService.notifyDashboardUpdate();

        // Close the offcanvas after success
        const offcanvasElement = document.getElementById('visitorProfile');
        if (offcanvasElement) {
          const offcanvasInstance = Offcanvas.getOrCreateInstance(offcanvasElement);
          offcanvasInstance.hide();
        }

        // Remove backdrop manually if it still exists
        const backdropElement = document.querySelector('.offcanvas-backdrop');
        if (backdropElement) {
          backdropElement.remove();
        }
      },
      error: (error) => {
        this.loading = false;
        console.error('Error accepting visitor:', error);
      },
    });
  }

  rejectRequest(visitorId: number): void {
    this.loading = true;
    this.visitorService.rejectVisitorRequest(visitorId).subscribe({
      next: () => {
        this.loading = false;
        console.log('Visitor request rejected successfully!');

        // Notify the dashboard to update
        this.dashboardCommunicationService.notifyDashboardUpdate();

        // Close the offcanvas after success
        const offcanvasElement = document.getElementById('visitorProfile');
        if (offcanvasElement) {
          const offcanvasInstance = Offcanvas.getOrCreateInstance(offcanvasElement);
          offcanvasInstance.hide();
        }

        // Remove backdrop manually if it still exists
        const backdropElement = document.querySelector('.offcanvas-backdrop');
        if (backdropElement) {
          backdropElement.remove();
        }
      },
      error: (error) => {
        this.loading = false;
        console.error('Error rejecting visitor:', error);
      },
    });
  }

  // Reload the current component
  reloadCurrentComponent(): void {
    const currentUrl = this.router.url;
    this.router.navigateByUrl('/', { skipLocationChange: true }).then(() => {
      this.router.navigate([currentUrl]);
    });
  }

  viewVisitorDetails(visitor: Visitor): void {
    this.selectedVisitor = visitor;
    console.log('Selected Visitor:', this.selectedVisitor);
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

  getVisitorCounts(): void {
    this.visitorService.fetchVisitorCounts().subscribe({
      next: (data) => {
        console.log('Visitor Counts:', data);
        this.visitorCounts = data;
      },
      error: (error) => {
        console.error('Error fetching visitor counts:', error);
      },
    });
  }

  loadVisitorStats(): void {
    this.loading = true;
    this.visitorService.fetchVisitorCounts().subscribe({
      next: (data: any) => {
        this.loading = false;
        console.log('Fetched Data:', data);
        this.visitorStats = [
          {
            label: "Today's Visitor",
            count: data['Today']?.length || 0,
            visitors: data['Today'] || [],
            color: '#000000',
            icon: 'assets/images/day-visitor.svg',
          },
          {
            label: "This Month's Visitor",
            count: data['This Month']?.length || 0,
            visitors: data['This Month'] || [],
            color: '#F0BF0C',
            icon: 'assets/images/month-visitor.svg',
          },
          {
            label: "This Year's Visitor",
            count: data['This Year']?.length || 0,
            visitors: data['This Year'] || [],
            color: '#10DC2E',
            icon: 'assets/images/year-visitor.svg',
          },
          {
            label: "Total Visitors",
            count: data['Total Visitors']?.length || 0,
            visitors: data['Total Visitors'] || [],
            color: '#007ACC',
            icon: 'assets/images/total.svg',
          },
        ];
      },
      error: (err) => {
        this.loading = false;
        console.error('Error loading visitor stats:', err);
      },
    });
  }

  onCardClick(stat: { label: string; count: number; color: string; icon: string; visitors: Visitor[] }): void {
    this.selectedStat = stat; // Store the selected stat
    this.visitors = stat.visitors; // Update the visitors list with the selected stat's visitors
    console.log('Selected Card:', this.selectedStat); // Log the selected card for debugging
  }

  getInitials(name: string): string {
    const names = name.split(' ');
    const firstNameInitial = names[0]?.charAt(0).toUpperCase();
    const middleNameInitial = names[1]?.charAt(0).toUpperCase();
    const lastNameInitial = names[2]?.charAt(0).toUpperCase();
    return (firstNameInitial || '') + (middleNameInitial || '') + (lastNameInitial || '');
  }

}
