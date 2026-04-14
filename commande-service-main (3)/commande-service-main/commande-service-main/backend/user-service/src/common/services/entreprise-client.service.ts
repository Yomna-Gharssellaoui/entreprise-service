import { Injectable, Logger } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';

interface EntrepriseValidationResponse {
  valid: boolean;
  entrepriseId?: number;
}

@Injectable()
export class EntrepriseClientService {
  private readonly logger = new Logger(EntrepriseClientService.name);

  constructor(private readonly config: ConfigService) {}

  /**
   * Validates that an Entreprise exists for the given tenantId.
   * @throws Error if entreprise-service reports tenant does not exist.
   */
  async requireEntrepriseByTenantId(tenantId: string): Promise<EntrepriseValidationResponse> {
    if (!tenantId || typeof tenantId !== 'string' || tenantId.trim().length === 0) {
      throw new Error('Tenant ID is required');
    }

    const baseUrl = String(this.config.get('entrepriseServiceBaseUrl') || '').trim();
    if (!baseUrl) {
      this.logger.warn('Entreprise service base URL is not configured; skipping validation');
      return { valid: true }; // Default to valid in development mode
    }

    const url = `${baseUrl}/api/entreprises/validate/${encodeURIComponent(tenantId.trim())}`;

    try {
      const response = await fetch(url, {
        method: 'GET',
        headers: { 'Content-Type': 'application/json' },
      });

      if (!response.ok) {
        if (response.status === 404) {
          throw new Error(`Entreprise not found for tenant: ${tenantId}`);
        }
        const body = await response.text().catch(() => '<empty>');
        throw new Error(
          `Entreprise validation failed (status=${response.status}, url=${url}, body=${body})`
        );
      }

      const data: EntrepriseValidationResponse = await response.json();
      if (!data.valid) {
        throw new Error(`Entreprise not found for tenant: ${tenantId}`);
      }

      return data;
    } catch (e: any) {
      this.logger.error(`Failed to validate entreprise for tenant: ${tenantId}`, e.message);
      throw e;
    }
  }
}
