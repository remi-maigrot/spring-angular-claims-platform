import { Role } from '../../../core/auth/auth.models';
import { ClaimStatus, ContractType } from '../../../claims/data/claim.models';

export interface ClaimStatistics {
  from: string;
  to: string;
  totalClaims: number;
  openClaims: number;
  byStatus: { status: ClaimStatus; count: number }[];
  byContractType: { contractType: ContractType; count: number }[];
  declarationsByMonth: { month: string; count: number }[];
  decidedClaims: number;
  averageProcessingDays: number | null;
  acceptanceRate: number | null;
  totalIndemnities: number;
}

export interface CreateUserRequest {
  email: string;
  firstName: string;
  lastName: string;
  role: Role;
  password: string;
}

export interface UpdateUserRequest {
  firstName: string;
  lastName: string;
  role: Role;
  enabled: boolean;
}

export interface UserQuery {
  page: number;
  size: number;
  search?: string;
  role?: Role;
}

export interface FollowUpExecution {
  executionId: number;
  status: string;
  trigger: 'SCHEDULED' | 'MANUAL';
  triggeredBy: string;
  referenceTime: string;
  startTime: string | null;
  endTime: string | null;
  closedClaims: number;
  remindedClaims: number;
  steps: { name: string; status: string; readCount: number; filterCount: number; writeCount: number }[];
  failureMessage: string | null;
}
