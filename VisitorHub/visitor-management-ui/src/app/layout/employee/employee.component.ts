import { Component, Input, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import * as bootstrap from 'bootstrap';
import { DepartmentResponse } from 'src/app/models/department-response.model';
import { DesignationResponse } from 'src/app/models/designation-response.model';
import { EmployeeDTO } from 'src/app/models/employee-dto.model';
import { NotifyService } from 'src/app/notify.service';
import { VisitorService } from 'src/app/services/visitor.service';

@Component({
  selector: 'app-employee',
  templateUrl: './employee.component.html',
  styleUrls: ['./employee.component.css']
})
export class EmployeeComponent implements OnInit {
  loading: boolean = false;
  employeeForm!: FormGroup;
  constructor(private toastr: NotifyService,private fb: FormBuilder, private visitorService: VisitorService) { }
  maxLength: number = 500;
  @Input() isLoading: boolean = false;
  visitorEmployees: EmployeeDTO[] = [];
  departments: DepartmentResponse[] = [];
  designations: DesignationResponse[] = [];
  filteredEmployees: EmployeeDTO[] = [];
  itemsPerPage = 5;
  p = 1;
  highlightedEmployeeIds: number[] = [];
  emp!: EmployeeDTO;
  searchText: string = '';
  editingEmployeeId: number | null = null;
  editingReportingToId: number | null = null;
  selectedEmployeeId: number | null = null;
  selectedEmployeeCode: string = '';
  selectedEmployeeName: string = '';
  

  ngOnInit(): void {

    this.fetchDepartments();
    this.fetchVisitorEmployees()
    this.fetchDesignations();

    // this.employeeForm = this.fb.group({
    //   employeeName: ['', Validators.required],
    //   employeeCode: ['', Validators.required],
    //   phoneNumber: ['', Validators.required],
    //   emailId: ['', [Validators.required, Validators.email]],
    //   departmentId: ['', Validators.required],
    //   designationId: ['', Validators.required],
    //   reportingTo: ['', Validators.required]
    // });

    this.employeeForm = this.fb.group({
      employeeCode: ['', Validators.required],
      firstName: ['', Validators.required],
      lastName: ['', Validators.required],
      officialEmail: ['', [Validators.required, Validators.email]],
      departmentId: ['', Validators.required],
      designationId: ['', Validators.required],
      contactNo: ['', Validators.required],
      reprotingToEmployee: [''] // (note: this spelling seems intentional per your payload)
    });
  }


  onDepartmentChange(event: Event): void {
    const selectedDepartmentId = +(event.target as HTMLSelectElement).value;
    this.employeeForm.get('employeeId')?.setValue(null);

    if (selectedDepartmentId) {
      this.isLoading = true;
      this.visitorService.fetchEmployeesByDepartments([selectedDepartmentId]).subscribe(
        response => {
          this.loading = false;
          this.visitorEmployees = response;
          this.employeeForm.get('employeeName')?.setValue(null);
        },
        error => {
          this.loading = false;
          console.error('Error fetching employees:', error);
        }
      );
    } else {
      this.loading = true;
      this.visitorService.fetchVisitorEmployees().subscribe(
        response => {
          this.loading = false;
          this.visitorEmployees = response;
          this.employeeForm.get('employeeName')?.setValue(null);
        },
        error => {
          this.loading = false;
          console.error('Error fetching all employees:', error);
        }
      );
    }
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
  fetchDesignations() {
    this.loading = true;
    this.visitorService.fetchDesignations().subscribe(
      response => {
        this.loading = false;
        this.designations = response;
      },
      error => {
        this.loading = false;
        console.error('Error fetching departments:', error);
      }
    );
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


  // onSubmit(): void {
  //   if (this.employeeForm.valid) {
  //     const payload = this.employeeForm.value;
  //     console.log('Form submitted with payload:', payload);

  //     this.visitorService.saveEmployee(payload).subscribe({
  //       next: response => console.log('Employee saved successfully', response),
  //       error: err => console.error('Error saving employee', err)
  //     });

  //     // Call API to send payload
  //   } else {
  //     console.log('Form is invalid');
  //   }
  // }

  // onSubmit(): void {
  //   if (this.employeeForm.valid) {
  //     const payload = this.employeeForm.value;
  //     console.log('Form submitted with payload:', payload);

  //     this.visitorService.saveEmployee(payload).subscribe({
  //       next: (response) => {
  //         console.log('Employee saved successfully', response);
  //          this.employeeForm.reset();
  //         this.fetchVisitorEmployees();
  //       },
  //       error: (err) => {
  //         console.error('Error saving employee', err);
  //       }
  //     });

  //   } else {
  //     console.log('Form is invalid');
  //   }
  // }

  // onSubmit(): void {
  //   if (this.employeeForm.valid) {
  //     const payload = { ...this.employeeForm.value };

  //     if (this.editingEmployeeId) {
  //       payload.employeeId = this.editingEmployeeId; // Include employeeId during edit
  //       payload.reprotingToEmployee = Number(payload.reprotingToEmployee);
  //     }

  //     console.log('Form submitted with payload:', payload);

  //     this.visitorService.saveEmployee(payload).subscribe({
  //       next: (response) => {
  //         console.log('Employee saved successfully', response);
  //         this.employeeForm.reset();
  //         this.editingEmployeeId = null; // Reset to null after save
  //         this.fetchVisitorEmployees();

  //         // Optional: Close offcanvas modal
  //         const offcanvasElement = document.getElementById('offcanvasRightEmployee');
  //         const bsOffcanvas = bootstrap.Offcanvas.getInstance(offcanvasElement!);
  //         bsOffcanvas?.hide();
  //         this.toastr.showSuccess('Data saved successfully');
  //       },
  //       error: (err) => {
  //         console.error('Error saving employee', err);
  //       }
  //     });

  //   } else {
  //     console.log('Form is invalid');
  //   }
  // }

  onSubmit(): void {
  if (this.employeeForm.valid) {
    const payload = { ...this.employeeForm.value };

    let isEdit = !!this.editingEmployeeId;

    if (isEdit) {
      payload.employeeId = this.editingEmployeeId;
      payload.reprotingToEmployee = Number(payload.reprotingToEmployee);
    }

    console.log('Form submitted with payload:', payload);

    this.visitorService.saveEmployee(payload).subscribe({
      next: (response) => {
        console.log('Employee saved successfully', response);
        this.employeeForm.reset();
        this.editingEmployeeId = null;
        this.fetchVisitorEmployees();

        const offcanvasElement = document.getElementById('offcanvasRightEmployee');
        const bsOffcanvas = bootstrap.Offcanvas.getInstance(offcanvasElement!);
        bsOffcanvas?.hide();

        // ✅ Show different message based on mode
        const message = isEdit ? 'Employee updated successfully' : 'Employee created successfully';
        this.toastr.showSuccess(message);
      },
      error: (err) => {
        console.error('Error saving employee', err);
      }
    });

  } else {
    console.log('Form is invalid');
  }
}



  getImageUrl(path: string): string {
    return path.startsWith('http') ? path : 'data:image/jpeg;base64,' + path;
  }

  getInitials(name: string): string {
    if (!name) return '';
    const initials = name
      .split(' ')
      .map(n => n[0])
      .join('')
      .toUpperCase();
    return initials.length > 2 ? initials.substring(0, 2) : initials;
  }

  applySearch(): void {
    const keyword = this.searchText.toLowerCase().trim();
    if (keyword === '') {
      this.filteredEmployees = [...this.visitorEmployees];
    } else {
      this.filteredEmployees = this.visitorEmployees.filter((emp: EmployeeDTO) =>
        (`${emp.firstName} ${emp.lastName} ${emp.employeeCode}`.toLowerCase().includes(keyword))
      );
    }
  }
  resetSearch(): void {
    this.searchText = '';
    this.filteredEmployees = [...this.visitorEmployees];
  }

  onEditEmployee(emp: EmployeeDTO) {
    this.editingEmployeeId = emp.employeeId;
    this.employeeForm.patchValue({
      firstName: emp.firstName,
      lastName: emp.lastName,
      employeeCode: emp.employeeCode,
      contactNo: emp.contactNo,
      officialEmail: emp.officialEmailId,
      departmentId: emp.departmentId,
      designationId: emp.designationId,
      reprotingToEmployee: emp.reportingToId
    });

    this.editingReportingToId = emp.reportingToId;    
    const offcanvasElement = document.getElementById('offcanvasRightEmployee');
    const bsOffcanvas = new bootstrap.Offcanvas(offcanvasElement!);
    bsOffcanvas.show();
  }

onDeleteEmployee(employeeId: any, employeeCode: string,firstName: string,lastName: string): void {
  this.selectedEmployeeId = employeeId;
  this.selectedEmployeeCode = employeeCode;
  this.selectedEmployeeName = firstName + ' ' + lastName;

  const modalElement = document.getElementById('deleteConfirmModal');
  if (modalElement) {
    const modal = new bootstrap.Modal(modalElement);
    modal.show();
  }
}


  // Called when user confirms delete
  confirmDelete(): void {
    if (this.selectedEmployeeId !== null) {
      this.visitorService.deleteEmployee(this.selectedEmployeeId).subscribe({
        next: () => {
          this.fetchVisitorEmployees();
          this.selectedEmployeeId = null;
          this.selectedEmployeeCode = '';
          // bootstrap.Modal.getInstance(document.getElementById('deleteConfirmModal'))?.hide();
          const modalElement = document.getElementById('deleteConfirmModal');
          if (modalElement) {
              bootstrap.Modal.getInstance(modalElement)?.hide();
          }
          this.toastr.showSuccess('Employee deleted successfully');
        },
        error: (err) => {
          console.error('Error deleting employee', err);
        }
      });
    }
  }

  ngAfterViewInit(): void {
  const offcanvasElement = document.getElementById('offcanvasRightEmployee');
  if (offcanvasElement) {
    offcanvasElement.addEventListener('hidden.bs.offcanvas', () => {
      this.employeeForm.reset();
      this.editingEmployeeId = null;
      this.editingReportingToId = null;
    });
  }
}



}
