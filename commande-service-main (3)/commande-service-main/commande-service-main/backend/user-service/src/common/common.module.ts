import { Module } from '@nestjs/common';
import { EntrepriseClientService } from './services/entreprise-client.service';

@Module({
  providers: [EntrepriseClientService],
  exports: [EntrepriseClientService],
})
export class CommonModule {}
