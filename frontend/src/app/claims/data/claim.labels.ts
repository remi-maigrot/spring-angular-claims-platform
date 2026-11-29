import { ClaimStatus, ClaimType, ContractStatus, ContractType } from './claim.models';

export const CLAIM_STATUS_LABELS: Record<ClaimStatus, string> = {
  DECLARED: 'Déclaré',
  UNDER_REVIEW: 'En instruction',
  DOCUMENTS_REQUESTED: 'Pièces demandées',
  ACCEPTED: 'Accepté',
  REJECTED: 'Refusé',
  INDEMNIFIED: 'Indemnisé',
  CLOSED: 'Clos',
};

export const CLAIM_STATUSES = Object.keys(CLAIM_STATUS_LABELS) as ClaimStatus[];

export const CLAIM_TYPE_LABELS: Record<ClaimType, string> = {
  COLLISION: 'Collision, accrochage',
  VEHICLE_THEFT: 'Vol du véhicule',
  VANDALISM: 'Vandalisme',
  GLASS_BREAKAGE: 'Bris de glace',
  FIRE: 'Incendie',
  WATER_DAMAGE: 'Dégât des eaux',
  BURGLARY: 'Cambriolage',
  STORM: 'Tempête, intempéries',
};

/** Mirrors ClaimType on the server, which remains the authority. */
export const CLAIM_TYPES_BY_CONTRACT: Record<ContractType, ClaimType[]> = {
  AUTO: ['COLLISION', 'VEHICLE_THEFT', 'VANDALISM', 'GLASS_BREAKAGE', 'FIRE'],
  HOME: ['WATER_DAMAGE', 'FIRE', 'BURGLARY', 'STORM', 'GLASS_BREAKAGE'],
};

export const CONTRACT_TYPE_LABELS: Record<ContractType, string> = {
  AUTO: 'Automobile',
  HOME: 'Habitation',
};

export const CONTRACT_STATUS_LABELS: Record<ContractStatus, string> = {
  NOT_STARTED: 'À venir',
  ACTIVE: 'En cours',
  EXPIRED: 'Échu',
  TERMINATED: 'Résilié',
};
