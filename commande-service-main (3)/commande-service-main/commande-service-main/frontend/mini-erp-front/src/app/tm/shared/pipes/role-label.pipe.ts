import { Pipe, PipeTransform } from '@angular/core';
import { ROLE_LABELS, Role } from '../../core/models/role.enum';

@Pipe({
  name: 'roleLabel',
  standalone: true,
})
export class RoleLabelPipe implements PipeTransform {
  transform(value?: Role | null): string {
    return value ? ROLE_LABELS[value] : '—';
  }
}
