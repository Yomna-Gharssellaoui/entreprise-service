import { Body, ConflictException, Controller, Delete, Get, NotFoundException, BadRequestException, Param, ParseIntPipe, Patch, Post, Query, Headers } from '@nestjs/common';
import { UsersService } from './users.service';
import * as bcrypt from 'bcrypt';
import { CustomersService } from '../customers/customers.service';

@Controller('users')
export class UsersController {
  constructor(
    private readonly users: UsersService,
    private readonly customers: CustomersService,
  ) {}

  @Get()
  async list(@Headers('X-Tenant-Id') tenantId: string, @Headers('X-User-Role') requesterRole: string, @Headers('X-User-Id') requesterId: string, @Query('role') role: string) {
    let effectiveTenantId = tenantId;
    
    // If a Manager is on 'default-tenant' but has an entrepriseId, use it to filter clients
    if ((requesterRole === 'MANAGER' || requesterRole === 'ADMIN') && 
        (effectiveTenantId === 'default-tenant' || effectiveTenantId === 'default' || !effectiveTenantId)) {
      const user = await this.users.get(Number(requesterId));
      if (user && user.entrepriseId) {
        effectiveTenantId = user.entrepriseId.toString();
      }
    }

    const r = (role && role.trim() !== '') ? (role as 'ADMIN' | 'USER' | 'MANAGER' | 'EMPLOYEE') : undefined;
    const list = await this.users.list(effectiveTenantId, r);
    return list.map(u => ({ id: u.id, _id: u.id, name: u.name, email: u.email, role: u.role }));
  }

  @Get('by-email')
  async getByEmail(@Query('email') email: string) {
    const normalized = String(email || '').trim().toLowerCase();
    if (!normalized) {
      throw new BadRequestException('email requis');
    }
    const u = await this.users.findByEmail(normalized);
    if (!u) {
      throw new NotFoundException('Utilisateur introuvable');
    }
    return { id: u.id, _id: u.id, name: u.name, email: u.email, role: u.role };
  }

  @Get(':id')
  async get(@Param('id', ParseIntPipe) id: number) {
    const u = await this.users.get(id);
    return { id: u.id, _id: u.id, name: u.name, email: u.email, role: u.role };
  }

  @Post()
  async create(@Headers('X-Tenant-Id') tenantId: string, @Body() body: any) {
    // For compatibility with existing Angular CustomerService
    // Expected: { name, email, password, role }
    const name = String(body?.name || '').trim();
    const email = String(body?.email || '').trim().toLowerCase();
    const password = String(body?.password || '');
    const requestedRole = String(body?.role || 'USER').toUpperCase();
    const role = (
      requestedRole === 'ADMIN' ||
      requestedRole === 'MANAGER' ||
      requestedRole === 'EMPLOYEE'
        ? requestedRole
        : 'USER'
    ) as 'ADMIN' | 'USER' | 'MANAGER' | 'EMPLOYEE';

    if (!name || !email || !password) {
      return { message: 'name, email, password requis' };
    }

    const existing = await this.users.findByEmail(email);
    if (existing) throw new ConflictException('Utilisateur déjà existant');

    const passwordHash = await bcrypt.hash(password, 10);
    const u = await this.users.create({ name, email, passwordHash, role, tenantId });

    if (role === 'USER') {
      await this.customers.ensureCustomerForClientSignup({ name, email });
    }

    return { id: u.id, _id: u.id, name: u.name, email: u.email, role: u.role };
  }

  @Patch(':id')
  async patch(@Param('id', ParseIntPipe) id: number, @Body() body: any) {
    const u = await this.users.patch(id, { 
      name: body?.name, 
      email: body?.email, 
      role: body?.role,
      entrepriseId: body?.entrepriseId 
    });
    return { id: u.id, _id: u.id, name: u.name, email: u.email, role: u.role };
  }

  @Delete(':id')
  async remove(@Param('id', ParseIntPipe) id: number) {
    await this.users.delete(id);
    return;
  }

}
