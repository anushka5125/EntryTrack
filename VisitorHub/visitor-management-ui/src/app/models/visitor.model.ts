export interface Visitor {
    id: number;
    visitorName: string;
    visitorContact: string;
    visitorEmail: string;
    timeOfVisit: Date;
    employeeId: number;
    employeeCode: string;
    employeeName: string;
    employeeEmail: string;
    employeeDesignation: string;
    purposeOfVisit: string;
    acceptance: string;
    imagePath: string | null;
}