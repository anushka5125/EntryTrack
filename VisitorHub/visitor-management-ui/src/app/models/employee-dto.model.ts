export interface EmployeeDTO {
    employeeId: number | null;
    employeeCode: string;
    firstName: string;
    lastName: string;
    officialEmailId: string;
    departmentId: number | null;
    departmentName: string;
    designationId: number | null;
    designationName: string;
    activeStatus: string;
    imagePath:any;
    reportingToId: number | null;
    contactNo: string;
}
