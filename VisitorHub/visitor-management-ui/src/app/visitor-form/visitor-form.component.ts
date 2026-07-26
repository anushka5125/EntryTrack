import { Component, Input, OnInit } from '@angular/core';
import { VisitorService } from '../services/visitor.service';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { DepartmentResponse } from '../models/department-response.model';
import { EmployeeDTO } from '../models/employee-dto.model';
import { DashboardCommunicationService } from '../shared/dashboard-communication.service';
import { Subscription } from 'rxjs';
import { NotifyService } from '../notify.service';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-visitor-form',
  templateUrl: './visitor-form.component.html',
  styleUrls: ['./visitor-form.component.css']
})
export class VisitorFormComponent implements OnInit {
  @Input() isLoading: boolean = false;
  selectedDepartmentId: number | null = null;
  departments: DepartmentResponse[] = [];
  visitorEmployees: any;
  visitorFormGroup!: FormGroup;
  contactForm!: FormGroup;
  maxLength: number = 500;
  currentLength: number = 0;
  feedbackMessage: string = '';
  isSuccess: boolean = false;
  previewImage: string | ArrayBuffer | null = null;
  confirmationMessage: string = '';
  showConfirmation: boolean = false;
  filteredEmployees: EmployeeDTO[] = [];
  dateTimeOfVisit: string = '';
  private interval: any;
  successMessage: string = '';
  isFormVisible: boolean = true;
  loading: boolean = false;
  showForm: Boolean = false;
  visitorFetchSubscription: Subscription | null = null;
  mobileNumber!: any;
  constructor(private fb: FormBuilder, private visitorService: VisitorService, private dashboardCommunicationService: DashboardCommunicationService, private tostr: NotifyService) {
    this.mobileNumber = localStorage.getItem('contact')
    console.log("mobileNumber======>", this.mobileNumber);

  }

  ngOnInit(): void {
    this.fetchDepartments();
    this.setCurrentDateTime();
    this.initForm();
    this.fetchVisitorDetails(this.mobileNumber);
  }

  ngOnDestroy() {
    clearInterval(this.interval);
    if (this.dashboardCommunicationService.visitorDataUpdated) {
      this.dashboardCommunicationService.visitorDataUpdated.unsubscribe();
    }
  }

  initForm() {
    this.visitorFormGroup = this.fb.group({
      name: ['', [Validators.required, Validators.pattern(/^[a-zA-Z\s'-]+$/)]],
      contact: ['', [Validators.required, Validators.pattern(/^\d{10}$/), Validators.maxLength(10)]],
      visitorEmail: ['', [Validators.required, Validators.email]],
      timeOfVisit: ['', Validators.required],
      visitedEmployee: [null, Validators.required],
      purposeOfVisit: ['', [Validators.required, Validators.maxLength(this.maxLength)]]
    });

    // Listen for changes in the contact field to fetch visitor details
    // this.visitorFormGroup.get('contact')?.valueChanges.subscribe((contactNumber) => {
    //   if (contactNumber.length === 10 && this.visitorFormGroup.get('contact')?.valid) {
    //     this.fetchVisitorDetails(contactNumber);
    //   }
    // });
  }

  /**
   * Fetch visitor details based on contact number
   */
  fetchVisitorDetails(contactNumber: string): void {
    this.loading = true;
    this.feedbackMessage = 'Please wait while we fetch your existing details...';
    // this.cancelFetch(); // Cancel any ongoing fetch before starting a new one

    this.visitorFetchSubscription = this.visitorService.getVisitorByContact(contactNumber).subscribe({
      next: (response) => {
        this.loading = false;
        if (response) {
          this.visitorFormGroup.patchValue({
            name: response.visitorName,
            visitorEmail: response.visitorEmail,
            contact: response.visitorContact
          });
          this.feedbackMessage = 'Visitor details successfully loaded!';
          this.isSuccess = true;
        } else {
          this.feedbackMessage = 'No details found for this contact number.';
          this.isSuccess = false;
          this.initForm();
        }
      },
      error: (error) => {
        this.loading = false;
        this.feedbackMessage = 'No details found for this contact number.';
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

  fetchDepartments() {
    this.loading = true;
    this.visitorService.fetchDepartmentsForQrVisitorForm().subscribe(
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
      this.loading = true;
      this.visitorService.fetchEmployeesByDepartmentsForQrVisitorForm([selectedDepartmentId]).subscribe(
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
      this.visitorService.fetchVisitorEmployeesForQrVisitorForm().subscribe(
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

  updateCharCount(event: Event): void {
    const textarea = event.target as HTMLTextAreaElement;
    this.currentLength = textarea.value.length;
  }

  handleFileUpload(event: Event): void {
    const inputElement = event.target as HTMLInputElement;

    if (!inputElement.files || inputElement.files.length === 0) {
      this.setFeedback('No file selected.', false);
      return;
    }

    const file = inputElement.files[0];

    // Validate file type
    const validImageTypes = ['image/jpeg', 'image/png', 'image/webp'];
    if (!validImageTypes.includes(file.type)) {
      this.setFeedback('Please upload a valid image file (JPEG, PNG, WEBP).', false);
      return;
    }

    // Validate file size (max 5MB)
    const maxSizeInBytes = 5 * 1024 * 1024; // 5MB
    if (file.size > maxSizeInBytes) {
      this.setFeedback('File size must be less than 5MB.', false);
      return;
    }

    // Show preview
    const reader = new FileReader();
    reader.onload = () => {
      this.previewImage = reader.result;
      this.setFeedback('Image uploaded successfully.', true);
    };
    reader.readAsDataURL(file);
  }

  private setFeedback(message: string, success: boolean): void {
    this.feedbackMessage = message;
    this.isSuccess = success;
  }

  setCurrentDateTime(): void {
    this.dateTimeOfVisit = new Date().toISOString().slice(0, 16);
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
      this.loading = true;
      // Submit the form data
      this.visitorService.submitQrVisitorForm(formPayload).subscribe(
        (response) => {
          this.loading = false;
          this.successMessage = "Thank you for registration. Please wait for visit acceptance.";
          this.previewImage = null;
          // Hide the form after a delay
          setTimeout(() => {
            this.isFormVisible = false;
          }, 3000);
          // this.dashboardCommunicationService.notifyDashboardUpdate();
          console.log('response', response);
          this.resetForm();
        },
        (error) => {
          this.loading = false;
          console.error('Error submitting form:', error);
          // Check if the error is an HttpErrorResponse
          if (error instanceof HttpErrorResponse) {
            // If the error has a message or error property, you can show it
            this.tostr.showError(error.error?.message || 'An error occurred while submitting the form.');
          } else {
            // For any other types of errors
            this.tostr.showError('An unexpected error occurred.');
          }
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
    this.previewImage = null;
  }

}
