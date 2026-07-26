import { DatePipe } from '@angular/common';
import { Component, HostListener, Input, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Subscription } from 'rxjs';
import { DepartmentResponse } from 'src/app/models/department-response.model';
import { EmployeeDTO } from 'src/app/models/employee-dto.model';
import { NotifyService } from 'src/app/notify.service';
import { AuthService } from 'src/app/services/auth.service';
import { VisitorService } from 'src/app/services/visitor.service';
import { DashboardCommunicationService } from 'src/app/shared/dashboard-communication.service';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.css']
})
export class HeaderComponent implements OnInit {
  @Input() isLoading: boolean = false;
  visitorFormGroup!: FormGroup;
  maxLength: number = 500;
  currentLength: number = 0;
  visitorEmployees: any;
  departments: DepartmentResponse[] = [];
  filteredEmployees: EmployeeDTO[] = [];
  selectedDepartmentId: number | null = null;
  confirmationMessage: string = '';
  showConfirmation: boolean = false;
  selectedEmployee: any;
  dateTimeOfVisit: string = '';
  currentDateTime: string = '';
  private interval: any;
  minDate!: Date;
  loading: boolean = false;
  dropdownOpen: boolean = false;
  visitorFetchSubscription: Subscription | null = null;
  feedbackMessage: string = '';
  isSuccess: boolean = false;
  constructor(private toastr: NotifyService, private fb: FormBuilder, private visitorService: VisitorService, private authService: AuthService, private router: Router, private datePipe: DatePipe, private dashboardCommunicationService: DashboardCommunicationService) {
    this.minDate = new Date();
  }

  ngOnInit(): void {
    this.updateDateTime();
    this.interval = setInterval(() => {
      this.updateDateTime();
    }, 1000);
    this.fetchVisitorEmployees();
    this.fetchDepartments();
    this.setCurrentDateTime();
    this.visitorFormGroup = this.fb.group({
      name: ['', [Validators.required, Validators.pattern(/^[a-zA-Z\s'-]+$/)]],
      contact: ['', [Validators.required, Validators.pattern(/^\d{10}$/), Validators.maxLength(10)]],
      visitorEmail: ['', [Validators.required, Validators.email]],
      timeOfVisit: ['', Validators.required],
      visitedEmployee: [null, Validators.required],
      purposeOfVisit: ['', [Validators.required, Validators.maxLength(this.maxLength)]]
    });

    // Listen for changes in the contact field to fetch visitor details
    this.visitorFormGroup.get('contact')?.valueChanges.subscribe((contactNumber) => {
      if (contactNumber.length === 10 && this.visitorFormGroup.get('contact')?.valid) {
        this.fetchVisitorDetails(contactNumber);
      }
    });
  }
  toggleDropdown(event: MouseEvent) {
    event.stopPropagation(); // Prevent click event from propagating
    this.dropdownOpen = !this.dropdownOpen;
  }

  @HostListener('document:click', ['$event'])
  closeDropdown(event: MouseEvent) {
    const dropdown = document.querySelector('.dropdown');
    if (dropdown && !dropdown.contains(event.target as Node)) {
      this.dropdownOpen = false;
    }
  }

  ngOnDestroy() {
    clearInterval(this.interval);
    if (this.dashboardCommunicationService.visitorDataUpdated) {
      this.dashboardCommunicationService.visitorDataUpdated.unsubscribe();
    }
  }

  /**
   * Fetch visitor details based on contact number
   */
  fetchVisitorDetails(contactNumber: string): void {
    this.loading = true;
    this.feedbackMessage = 'Please wait while we fetch your existing details...';
    this.cancelFetch(); // Cancel any ongoing fetch before starting a new one

    this.visitorFetchSubscription = this.visitorService.getVisitorByContact(contactNumber).subscribe({
      next: (response) => {
        this.loading = false;
        if (response) {
          this.visitorFormGroup.patchValue({
            name: response.visitorName,
            visitorEmail: response.visitorEmail,
          });
          this.feedbackMessage = 'Visitor details successfully loaded!';
          this.isSuccess = true;
        } else {
          this.feedbackMessage = 'No details found for this contact number.';
          this.isSuccess = false;
        }
      },
      error: (error) => {
        this.loading = false;
        this.feedbackMessage = 'An error occurred while fetching visitor details.';
        this.isSuccess = false;
      }
    });
  }

  /**
   * Cancel ongoing fetch request
   */
  cancelFetch(): void {
    if (this.visitorFetchSubscription) {
      this.visitorFetchSubscription.unsubscribe();
      this.visitorFetchSubscription = null;
      this.loading = false;
      this.feedbackMessage = 'Fetch request cancelled.';
    }
  }


  updateDateTime() {
    const now = new Date();
    this.currentDateTime = this.datePipe.transform(now, 'dd-MM-yyyy HH:mm:ss') || '';
  }

  setCurrentDateTime(): void {
    this.dateTimeOfVisit = new Date().toISOString().slice(0, 16);
  }

  updateCharCount(event: Event): void {
    const textarea = event.target as HTMLTextAreaElement;
    this.currentLength = textarea.value.length;
  }

  onSubmit() {
    if (this.visitorFormGroup.valid) {
      const formData = this.visitorFormGroup.value;

      // Prepare data for submission
      const visitorData = {
        id: formData.visitedEmployee.id,
        visitorName: formData.name,
        visitorContact: formData.contact,
        visitorEmail: formData.visitorEmail,
        timeOfVisit: formData.timeOfVisit,
        visitedEmployeeId: formData.visitedEmployee.employeeId,
        visitedEmployeeCode: formData.visitedEmployee.employeeCode,
        visitedEmployeeName:
          `${formData.visitedEmployee.firstName} ${formData.visitedEmployee.lastName}`,
        visitedEmployeeEmail: formData.visitedEmployee.officialEmailId,
        purposeOfVisit: formData.purposeOfVisit,
        acceptance: 'PENDING',
      };

      // Create FormData object
      const formPayload = new FormData();
      formPayload.append('visitorData', JSON.stringify(visitorData));

      // Attach the uploaded image if available
      const fileInput = document.querySelector<HTMLInputElement>('#visitorImage');
      if (fileInput?.files && fileInput.files.length > 0) {
        formPayload.append('visitorImage', fileInput.files[0]);
      }
      this.isLoading = true;
      // Submit the form data
      this.visitorService.submitVisitorForm(formPayload).subscribe(
        (response) => {
          this.loading = false;
          console.log('response', response);
          this.toastr.showSuccess('Data saved successfully');
          this.dashboardCommunicationService.notifyDashboardUpdate();
          this.resetForm();
        },
        (error) => {
          this.isLoading = false;
          console.error('Error submitting form:', error);
          this.toastr.showError("Unable to save data. Please try again later.");
        }
      );
    }
  }

  showConfirmationMessage() {
    this.showConfirmation = true;
    setTimeout(() => {
      this.showConfirmation = false;
    }, 3000);
  }

  fetchVisitorEmployees() {
    this.loading = true;
    this.visitorService.fetchVisitorVmsEmployees().subscribe(
      response => {
        this.loading = false;
        this.visitorEmployees = response;
        this.filteredEmployees = response;
      },
      error => {
        this.loading = false;
        console.error('Error fetching visitor employees:', error);
      }
    );
  }

  fetchDepartments() {
    this.loading = true;
    this.visitorService.fetchDepartments().subscribe(
      response => {
        this.loading = false;
        this.departments = response;
      },
      error => {
        this.loading = false;
        console.error('Error fetching departments:', error);
      }
    );
  }

  onDepartmentChange(event: Event): void {
    const selectedDepartmentId = +(event.target as HTMLSelectElement).value;
    this.visitorFormGroup.get('visitedEmployee')?.setValue(null);

    if (selectedDepartmentId) {
      this.isLoading = true;
      this.visitorService.fetchVmsEmployeesByDepartments([selectedDepartmentId]).subscribe(
        response => {
          this.loading = false;
          this.visitorEmployees = response;
          this.visitorFormGroup.get('visitedEmployee')?.setValue(null);
        },
        error => {
          this.loading = false;
          console.error('Error fetching employees:', error);
        }
      );
    } else {
      this.loading = true;
      this.visitorService.fetchVisitorVmsEmployees().subscribe(
        response => {
          this.loading = false;
          this.visitorEmployees = response;
          this.visitorFormGroup.get('visitedEmployee')?.setValue(null);
        },
        error => {
          this.loading = false;
          console.error('Error fetching all employees:', error);
        }
      );
    }
  }

  resetForm(): void {
    this.visitorFormGroup.reset({
      name: '',
      contact: '',
      timeOfVisit: '',
      visitedEmployee: null,
      purposeOfVisit: ''
    });
    this.currentLength = 0;
    this.filteredEmployees = this.visitorEmployees;
    this.selectedDepartmentId = null;
    this.visitorFormGroup.get('visitedEmployee')?.setValue(null);
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
    // Prevent the user from going back to the previous page
    history.pushState(null, '', location.href);
    history.back();
    history.forward();
  }


}
