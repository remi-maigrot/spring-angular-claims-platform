import { ClaimDetail, Contract } from './claim.models';

export function contract(overrides: Partial<Contract> = {}): Contract {
  return {
    id: 1,
    contractNumber: 'AUT-2025-004821',
    type: 'AUTO',
    insuredObject: 'Peugeot 308 SW, FG-215-RT',
    startDate: '2025-01-01',
    endDate: '2027-12-31',
    terminatedOn: null,
    coverageEnd: '2027-12-31',
    coverageCeiling: 25000,
    deductible: 300,
    status: 'ACTIVE',
    ...overrides,
  };
}

export function claimDetail(overrides: Partial<ClaimDetail> = {}): ClaimDetail {
  return {
    id: 12,
    reference: 'SIN-2026-000012',
    status: 'UNDER_REVIEW',
    type: 'COLLISION',
    incidentDate: '2026-11-10',
    description: 'Accrochage en marche arrière sur un parking.',
    estimatedAmount: 1850,
    declaredAt: '2026-11-11T09:00:00Z',
    statusChangedAt: '2026-11-12T09:00:00Z',
    documentsReminderSentAt: null,
    contract: {
      id: 1,
      contractNumber: 'AUT-2025-004821',
      type: 'AUTO',
      insuredObject: 'Peugeot 308 SW, FG-215-RT',
      coverageCeiling: 25000,
      deductible: 300,
    },
    policyholder: { id: 5, fullName: 'Claire Dubois' },
    assignedHandler: { id: 2, fullName: 'Julien Mercier' },
    decision: {
      assessedAmount: null,
      indemnityAmount: null,
      approvalRequestedBy: null,
      approvalRequestedAt: null,
      secondApprovalThreshold: 10000,
    },
    history: [
      {
        fromStatus: null,
        toStatus: 'DECLARED',
        changedBy: { id: 5, fullName: 'Claire Dubois' },
        origin: 'USER',
        changedAt: '2026-11-11T09:00:00Z',
        comment: null,
      },
    ],
    documents: [],
    allowedActions: [],
    ...overrides,
  };
}
