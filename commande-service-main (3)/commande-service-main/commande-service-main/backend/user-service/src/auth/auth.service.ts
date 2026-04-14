import { ConflictException, Injectable, UnauthorizedException } from '@nestjs/common';
import { JwtService } from '@nestjs/jwt';
import * as bcrypt from 'bcrypt';
import { UsersService } from '../users/users.service';
import { RegisterDto } from './dto/register.dto';
import { LoginDto } from './dto/login.dto';
import { CustomersService } from '../customers/customers.service';
import { ChangePasswordDto } from './dto/change-password.dto';

@Injectable()
export class AuthService {
  constructor(
    private readonly users: UsersService,
    private readonly jwt: JwtService,
    private readonly customers: CustomersService,
  ) {}

  async register(dto: RegisterDto) {
    const email = String(dto.email).trim().toLowerCase();
    const role = (dto.role || 'USER') as 'USER' | 'ADMIN' | 'MANAGER' | 'EMPLOYEE';
    const existing = await this.users.findByEmail(email);
    if (existing) throw new ConflictException('Utilisateur déjà existant');

    const passwordHash = await bcrypt.hash(dto.password, 10);
    const user = await this.users.create({
      name: dto.name,
      email,
      passwordHash,
      role,
    });

    // If the signup is for a client (role USER), also ensure it exists in mini_erp.customers
    if (role === 'USER') {
      await this.customers.ensureCustomerForClientSignup({ name: dto.name, email });
    }

    return {
      message: 'Inscription réussie',
      user: { id: user.id, name: user.name, email: user.email, role: user.role },
    };
  }

  async login(dto: LoginDto) {
    const email = String(dto.email).trim().toLowerCase();
    const user = await this.users.findByEmail(email);
    if (!user) throw new UnauthorizedException('Email ou mot de passe incorrect');

    const ok = await bcrypt.compare(dto.password, user.passwordHash);
    if (!ok) throw new UnauthorizedException('Email ou mot de passe incorrect');

    const access_token = await this.jwt.signAsync({
      sub: user.id,
      id: user.id,
      email: user.email,
      role: user.role,
      name: user.name,
      tenantId: user.tenantId,
    });

    return {
      access_token,
      user: { id: user.id, name: user.name, email: user.email, role: user.role },
    };
  }

  async changePassword(userId: number, dto: ChangePasswordDto) {
    const id = Number(userId);
    if (!Number.isFinite(id)) {
      throw new UnauthorizedException('Utilisateur invalide');
    }

    const user = await this.users.get(id);
    const ok = await bcrypt.compare(dto.currentPassword, user.passwordHash);
    if (!ok) {
      throw new UnauthorizedException('Mot de passe actuel incorrect');
    }

    const passwordHash = await bcrypt.hash(dto.newPassword, 10);
    await this.users.setPasswordHash(id, passwordHash);

    return { message: 'Mot de passe modifié avec succès' };
  }
}
