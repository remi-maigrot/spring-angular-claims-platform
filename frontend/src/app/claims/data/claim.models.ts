export type ContractType = 'AUTO' | 'HOME';
export type ContractStatus = 'NOT_STARTED' | 'ACTIVE' | 'EXPIRED' | 'TERMINATED';
export type ClaimStatus =
  'DECLARED' | 'UNDER_REVIEW' | 'DOCUMENTS_REQUESTED' | 'ACCEPTED' | 'REJECTED' | 'INDEMNIFIED' | 'CLOSED';
export type ClaimType =
  | 'COLLISION'
  | 'VEHICLE_THEFT'
  | 'VANDALISM'
  | 'GLASS_BREAKAGE'
  | 'FIRE'
  | 'WATER_DAMAGE'
  | 'BURGLARY'
  | 'STORM';
export type ClaimAction =
  | 'UPLOAD_DOCUMENTS'
  | 'SUBMIT_DOCUMENTS'
  | 'ASSIGN'
  | 'REQUEST_DOCUMENTS'
  | 'ACCEPT'
  | 'APPROVE_ACCEPTANCE'
  | 'REJECT'
  | 'MARK_INDEMNIFIED'
  | 'CLOSE';
export type TransitionOrigin = 'USER' | 'SYSTEM';

export interface UserReference {
  id: number;
  fullName: string;
}

export interface Contract {
  id: number;
  contractNumber: string;
  type: ContractType;
  insuredObject: string;
  startDate: string;
  endDate: string;
  terminatedOn: string | null;
  coverageEnd: string;
  coverageCeiling: number;
  deductible: number;
  status: ContractStatus;
}

export interface ClaimSummary {
  id: number;
  reference: string;
  status: ClaimStatus;
  type: ClaimType;
  contractNumber: string;
  contractType: ContractType;
  insuredObject: string;
  policyholder: UserReference;
  incidentDate: string;
  declaredAt: string;
  statusChangedAt: string;
  estimatedAmount: number;
  indemnityAmount: number | null;
  awaitingSecondApproval: boolean;
  assignedHandler: UserReference | null;
}

export interface StatusChange {
  fromStatus: ClaimStatus | null;
  toStatus: ClaimStatus;
  changedBy: UserReference | null;
  origin: TransitionOrigin;
  changedAt: string;
  comment: string | null;
}

export interface ClaimDocument {
  id: number;
  fileName: string;
  contentType: string;
  sizeBytes: number;
  uploadedAt: string;
  uploadedBy: UserReference;
}

export interface ClaimDetail {
  id: number;
  reference: string;
  status: ClaimStatus;
  type: ClaimType;
  incidentDate: string;
  description: string;
  estimatedAmount: number;
  declaredAt: string;
  statusChangedAt: string;
  documentsReminderSentAt: string | null;
  contract: {
    id: number;
    contractNumber: string;
    type: ContractType;
    insuredObject: string;
    coverageCeiling: number;
    deductible: number;
  };
  policyholder: UserReference;
  assignedHandler: UserReference | null;
  decision: ClaimDecision;
  history: StatusChange[];
  documents: ClaimDocument[];
  allowedActions: ClaimAction[];
}

export interface ClaimDecision {
  assessedAmount: number | null;
  indemnityAmount: number | null;
  approvalRequestedBy: UserReference | null;
  approvalRequestedAt: string | null;
  secondApprovalThreshold: number;
}

export type ClaimCommand =
  | 'assignment'
  | 'documents-request'
  | 'documents-submission'
  | 'acceptance/approval'
  | 'rejection'
  | 'indemnification'
  | 'closure';

export interface DeclareClaimRequest {
  contractId: number;
  type: ClaimType;
  incidentDate: string;
  description: string;
  estimatedAmount: number;
}

export interface ClaimQuery {
  page: number;
  size: number;
  sort?: string;
  status?: ClaimStatus[];
  type?: ClaimType;
  contractType?: ContractType;
  reference?: string;
  assignment?: 'ALL' | 'MINE' | 'UNASSIGNED';
}
