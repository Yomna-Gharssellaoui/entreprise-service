import { IsEmail, IsIn, IsNotEmpty, IsOptional, IsString, MinLength } from 'class-validator';

export class RegisterDto {
  @IsString()
  @IsNotEmpty()
  name!: string;

  @IsEmail()
  email!: string;

  @IsString()
  @MinLength(4)
  password!: string;

  @IsOptional()
  @IsString()
  @IsIn(['USER', 'ADMIN', 'MANAGER', 'EMPLOYEE'])
  role?: 'USER' | 'ADMIN' | 'MANAGER' | 'EMPLOYEE';
}
