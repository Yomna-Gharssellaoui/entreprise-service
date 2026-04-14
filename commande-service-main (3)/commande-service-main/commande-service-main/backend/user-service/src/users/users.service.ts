import { Injectable, NotFoundException } from '@nestjs/common';
import { InjectRepository } from '@nestjs/typeorm';
import { Repository } from 'typeorm';
import { User, UserRole } from './user.entity';

export type CreateUserInput = {
  name: string;
  email: string;
  passwordHash: string;
  role: UserRole;
  tenantId?: string;
};

@Injectable()
export class UsersService {
  constructor(
    @InjectRepository(User)
    private readonly repo: Repository<User>,
  ) {}

  async list(tenantId?: string, role?: UserRole): Promise<User[]> {
    const where: any = {};
    if (tenantId && tenantId !== 'undefined' && tenantId !== 'null' && tenantId.trim() !== '') {
      where.tenantId = tenantId;
    }
    if (role) {
      where.role = role;
    }
    return this.repo.find({ where, order: { id: 'ASC' } });
  }

  async get(id: number): Promise<User> {
    const user = await this.repo.findOneBy({ id });
    if (!user) throw new NotFoundException('User not found');
    
    // Self-healing: Upgrade tenantId if entreprise is linked but tenant is still default
    if (user.entrepriseId && (user.tenantId === 'default-tenant' || user.tenantId === 'default')) {
      user.tenantId = user.entrepriseId.toString();
      await this.repo.save(user);
    }
    
    return user;
  }

  async findByEmail(email: string): Promise<User | null> {
    return this.repo.findOne({ where: { email } });
  }

  async create(input: CreateUserInput): Promise<User> {
    const user = this.repo.create({
      name: input.name,
      email: input.email,
      passwordHash: input.passwordHash,
      role: input.role,
    });
    if (input.tenantId && input.tenantId.trim() !== '') {
      user.tenantId = input.tenantId;
    }
    return this.repo.save(user);
  }

  async patch(id: number, patch: Partial<Pick<User, 'name' | 'email' | 'role' | 'entrepriseId'>>): Promise<User> {
    const user = await this.get(id);
    if (patch.name !== undefined) user.name = patch.name;
    if (patch.email !== undefined) user.email = patch.email;
    if (patch.role !== undefined) user.role = patch.role;
    if (patch.entrepriseId !== undefined) {
      user.entrepriseId = patch.entrepriseId;
      if (patch.entrepriseId !== null) {
        user.tenantId = patch.entrepriseId.toString();
      }
    }
    return this.repo.save(user);
  }

  async setPasswordHash(id: number, passwordHash: string): Promise<User> {
    const user = await this.get(id);
    user.passwordHash = passwordHash;
    return this.repo.save(user);
  }

  async delete(id: number): Promise<void> {
    const user = await this.get(id);
    await this.repo.remove(user);
  }
}
