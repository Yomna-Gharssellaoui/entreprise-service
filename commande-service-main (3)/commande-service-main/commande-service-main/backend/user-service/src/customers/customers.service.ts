import { Injectable, Logger } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';

@Injectable()
export class CustomersService {
  private readonly logger = new Logger(CustomersService.name);

  constructor(private readonly config: ConfigService) {}

  async ensureCustomerForClientSignup(input: { name: string; email: string }): Promise<void> {
    const baseUrl = String(this.config.get('commandeServiceBaseUrl') || '').trim();
    if (!baseUrl) {
      this.logger.warn('COMMANDE service base URL is not configured; skip customer provisioning');
      return;
    }

    const email = String(input.email || '').trim().toLowerCase();
    const name = String(input.name || '').trim();
    if (!email || !name) return;

    const byEmailUrl = `${baseUrl}/customers/by-email?email=${encodeURIComponent(email)}`;
    const createUrl = `${baseUrl}/customers`;

    try {
      const existsResp = await fetch(byEmailUrl, { method: 'GET' });
      if (existsResp.ok) return;
      if (existsResp.status !== 404) {
        const txt = await existsResp.text().catch(() => '');
        this.logger.warn(`Customer lookup failed (status=${existsResp.status}) for email=${email}: ${txt}`);
        return;
      }
    } catch (e: any) {
      this.logger.warn(`Customer lookup failed for email=${email}`, e);
      return;
    }

    // Create customer in commande-service.
    try {
      const payload = {
        nom: name,
        email,
        telephone: '',
        adresse: '',
        tenantId: null,
      };

      const createResp = await fetch(createUrl, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });

      if (!createResp.ok) {
        const txt = await createResp.text().catch(() => '');
        this.logger.warn(`Customer create failed (status=${createResp.status}) for email=${email}: ${txt}`);
      }
    } catch (e: any) {
      this.logger.warn(`Customer create failed for email=${email}`, e);
    }
  }
}
