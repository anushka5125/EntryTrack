import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { BehaviorSubject, catchError, map, Observable, tap, throwError } from 'rxjs';
import { AppConfig } from '../app-config';
import { DepartmentResponse } from '../models/department-response.model';
import { DesignationResponse } from '../models/designation-response.model';
import { EmployeeDTO } from '../models/employee-dto.model';
import { Visitor } from '../models/visitor.model';
import { NotifyService } from '../notify.service';

@Injectable({
  providedIn: 'root'
})
export class VisitorService {
  apiUrl = AppConfig.apiUrl;

  constructor(private httpClient: HttpClient, private tostr: NotifyService) { }

  private visitors: Visitor[] = [];
  private visitorsSubject: BehaviorSubject<Visitor[]> = new BehaviorSubject<Visitor[]>(this.visitors);  // New BehaviorSubject
  public visitors$ = this.visitorsSubject.asObservable(); // Observable to be used by components

  addVisitor(visitor: Visitor) {
    this.visitors.push(visitor);
    this.visitorsSubject.next(this.visitors);
  }

  getVisitors() {
    return this.visitors$;
  }

  filterVisitors(startDate: string, endDate: string) {
    return this.visitors.filter(visitor => {
      const visitDate = new Date(visitor.timeOfVisit);
      return (!startDate || visitDate >= new Date(startDate)) && (!endDate || visitDate <= new Date(endDate));
    });
  }

  submitVisitorForm(formPayload: FormData): Observable<any> {
    const submitUrl = `${this.apiUrl}/visitors`;
    return this.httpClient.post(submitUrl, formPayload, { responseType: 'text' }).pipe(
      // On successful form submission, fetch the updated visitor list and update the BehaviorSubject
      tap(() => this.fetchVisitors().subscribe())
    );
  }

  submitQrVisitorForm(formPayload: FormData): Observable<any> {
    const submitUrl = `${this.apiUrl}/visitors/qr-form/createVisitor`;

    return this.httpClient.post(submitUrl, formPayload, { responseType: 'text' }).pipe(
      // You can map the response if you need to transform it before returning
      map((response: string) => {
        console.log('Form submitted successfully:', response);
      }),

      // Handle errors here
      catchError((error: any) => {
        console.error('Error submitting form:', error);
        this.tostr.showError("Something went wrong! Please try again later.")
        return throwError(error);  // Rethrow the error to be handled by the component
      })
    );
  }


  /**
   * Fetch the list of employees who can be visited.
   * @returns An Observable of the employee data.
   */
  fetchVisitorEmployees(): Observable<EmployeeDTO[]> {
    const fetchUrl = `${this.apiUrl}/visitors/employees`;
    return this.httpClient.get<EmployeeDTO[]>(fetchUrl);
  }

  fetchVisitorVmsEmployees(): Observable<EmployeeDTO[]> {
    const fetchUrl = `${this.apiUrl}/visitors/VmsEmployees`;
    return this.httpClient.get<EmployeeDTO[]>(fetchUrl);
  }

  /**
   * Fetch the list of employees who can be visited.
   * @returns An Observable of the employee data.
   */
  fetchVisitorEmployeesForQrVisitorForm(): Observable<EmployeeDTO[]> {
    const fetchUrl = `${this.apiUrl}/visitors/qr-form/employees`;
    return this.httpClient.get<EmployeeDTO[]>(fetchUrl);
  }

  /**
   * Fetch the list of all visitors.
   * @returns An Observable of the visitor data.
   */
  // fetchVisitors(): Observable<any> {
  //   const fetchUrl = `${this.apiUrl}/visitors`;
  //   return this.httpClient.get(fetchUrl);
  // }
  fetchVisitors(): Observable<Visitor[]> {
    const fetchUrl = `${this.apiUrl}/visitors`;
    return this.httpClient.get<Visitor[]>(fetchUrl).pipe(
      tap(visitors => {
        this.visitors = visitors;  // Update local visitor list
        this.visitorsSubject.next(this.visitors);  // Emit the updated list
      })
    );
  }

  /**
   * Fetch visitor details by contact number
   */
  getVisitorByContact(contact: string): Observable<any> {
    const fetchUrl = `${this.apiUrl}/visitors/fetchVisitor/${contact}`;
    return this.httpClient.get<any>(fetchUrl); // API endpoint
  }

  /**
 * Fetch the list of all departments.
 * @returns An Observable of the department data.
 */
  fetchDepartments(): Observable<DepartmentResponse[]> {
    const fetchUrl = `${this.apiUrl}/visitors/departments`;
    return this.httpClient.get<DepartmentResponse[]>(fetchUrl);
  }

  fetchDesignations(): Observable<DesignationResponse[]> {
    const fetchUrl = `${this.apiUrl}/visitors/designations`;
    return this.httpClient.get<DesignationResponse[]>(fetchUrl);
  }

  /**
* Fetch the list of all departments.
* @returns An Observable of the department data.
*/
  fetchDepartmentsForQrVisitorForm(): Observable<DepartmentResponse[]> {
    const fetchUrl = `${this.apiUrl}/visitors/qr-form/departments`;
    return this.httpClient.get<DepartmentResponse[]>(fetchUrl);
  }

  /**
 * Fetch employees based on selected department(s).
 * @param departmentIds List of department IDs.
 * @returns An Observable of the employee data.
 */
   fetchEmployeesByDepartments(departmentIds: number[]): Observable<EmployeeDTO[]> {
    const apiUrl = `${this.apiUrl}/visitors/employees`;
    return this.httpClient.post<EmployeeDTO[]>(apiUrl, departmentIds).pipe();
  }
  fetchVmsEmployeesByDepartments(departmentIds: number[]): Observable<EmployeeDTO[]> {
    const apiUrl = `${this.apiUrl}/visitors/vmsEmployees`;
    return this.httpClient.post<EmployeeDTO[]>(apiUrl, departmentIds).pipe();
  }

  /**
* Fetch employees based on selected department(s).
* @param departmentIds List of department IDs.
* @returns An Observable of the employee data.
*/
  fetchEmployeesByDepartmentsForQrVisitorForm(departmentIds: number[]): Observable<EmployeeDTO[]> {
    const apiUrl = `${this.apiUrl}/visitors/qr-form/employees`;
    return this.httpClient.post<EmployeeDTO[]>(apiUrl, departmentIds).pipe();
  }

  acceptVisitorRequest(visitorId: number) {
    const finalAcceptanceUrl = AppConfig.apiUrl + AppConfig.acceptanceUrl;
    const url = `${finalAcceptanceUrl}${visitorId}`;
    return this.httpClient.put(url, null);
  }

  rejectVisitorRequest(visitorId: number) {
    const finalAcceptanceUrl = AppConfig.apiUrl + AppConfig.rejectionUrl;
    const url = `${finalAcceptanceUrl}${visitorId}`;
    return this.httpClient.put(url, null);
  }

  acceptVisitorRequestViaEmail(visitorId: number) {
    const finalAcceptanceUrl = AppConfig.apiUrl + AppConfig.acceptViaEmailUrl;
    const url = `${finalAcceptanceUrl}${visitorId}`;
    return this.httpClient.put(url, null);
  }

  rejectVisitorRequestViaEmail(visitorId: number) {
    const finalRejectionUrl = AppConfig.apiUrl + AppConfig.rejectViaEmailUrl;
    const url = `${finalRejectionUrl}${visitorId}`;
    return this.httpClient.put(url, null);
  }

  fetchVisitor(visitorId: number): Observable<Visitor> {
    const finalAcceptanceUrl = AppConfig.apiUrl + AppConfig.fetchEmailVisitor;
    const url = `${finalAcceptanceUrl}${visitorId}`;
    return this.httpClient.get<Visitor>(url);
  }

  fetchVisitorCounts(): Observable<Map<string, Array<any>>> {
    const apiUrl = `${this.apiUrl}/visitors/visitorCounts`;
    return this.httpClient.get<Map<string, Array<any>>>(apiUrl);
  }

  downloadReport(formValues: any): Observable<Blob> {
    const { fromDate, toDate } = formValues;
    const params = { fromDate, toDate };
    const apiUrl = `${this.apiUrl}/visitors/visitor-report/${fromDate}/${toDate}`;
    return this.httpClient.get(apiUrl, {
      responseType: 'blob' // Expect a Blob (Excel file)
    });
  }


  saveEmployee(employee: any): Observable<any> {
    return this.httpClient.post(`${this.apiUrl}/visitors/saveEmployee`, employee);
  }

  deleteEmployee(employeeId: number): Observable<any> {
    return this.httpClient.delete(`${this.apiUrl}/visitors/vms-employees/${employeeId}`, { responseType: 'text' });
  }

}
