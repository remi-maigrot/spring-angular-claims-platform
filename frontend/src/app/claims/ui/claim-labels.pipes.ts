import { Pipe, PipeTransform } from '@angular/core';
import {
  CLAIM_STATUS_LABELS,
  CLAIM_TYPE_LABELS,
  CONTRACT_STATUS_LABELS,
  CONTRACT_TYPE_LABELS,
} from '../data/claim.labels';
import { ClaimStatus, ClaimType, ContractStatus, ContractType } from '../data/claim.models';

@Pipe({ name: 'claimStatusLabel', standalone: true })
export class ClaimStatusLabelPipe implements PipeTransform {
  transform(status: ClaimStatus): string {
    return CLAIM_STATUS_LABELS[status];
  }
}

@Pipe({ name: 'claimTypeLabel', standalone: true })
export class ClaimTypeLabelPipe implements PipeTransform {
  transform(type: ClaimType): string {
    return CLAIM_TYPE_LABELS[type];
  }
}

@Pipe({ name: 'contractTypeLabel', standalone: true })
export class ContractTypeLabelPipe implements PipeTransform {
  transform(type: ContractType): string {
    return CONTRACT_TYPE_LABELS[type];
  }
}

@Pipe({ name: 'contractStatusLabel', standalone: true })
export class ContractStatusLabelPipe implements PipeTransform {
  transform(status: ContractStatus): string {
    return CONTRACT_STATUS_LABELS[status];
  }
}

@Pipe({ name: 'fileSize', standalone: true })
export class FileSizePipe implements PipeTransform {
  transform(bytes: number): string {
    if (bytes < 1024) {
      return `${bytes} o`;
    }
    if (bytes < 1024 * 1024) {
      return `${Math.round(bytes / 1024)} Ko`;
    }
    return `${(bytes / (1024 * 1024)).toFixed(1).replace('.', ',')} Mo`;
  }
}
