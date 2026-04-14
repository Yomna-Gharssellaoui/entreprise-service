import { CanActivate, ExecutionContext, Injectable, UnauthorizedException } from '@nestjs/common';
import { JwtService } from '@nestjs/jwt';

type JwtPayload = {
  sub?: number;
  id?: number;
  email?: string;
  role?: string;
  name?: string;
};

@Injectable()
export class JwtAuthGuard implements CanActivate {
  constructor(private readonly jwt: JwtService) {}

  async canActivate(context: ExecutionContext): Promise<boolean> {
    const req = context.switchToHttp().getRequest<any>();
    const header = String(req?.headers?.authorization || '').trim();
    const [type, token] = header.split(' ');

    if (type !== 'Bearer' || !token) {
      throw new UnauthorizedException('Token manquant');
    }

    try {
      // Pour le développement local, on décode le token Keycloak sans vérification de signature stricte 
      // car le User Service n'est pas encore lié au JWKS de Keycloak.
      const payload = this.jwt.decode(token) as JwtPayload;
      if (!payload) throw new UnauthorizedException('Token illisible');
      
      // Adaptation des champs Keycloak vers le format attendu par le User Service
      req.user = {
        ...payload,
        id: payload.sub as any, 
        email: (payload as any).email || payload.email
      };
      return true;
    } catch (e) {
      throw new UnauthorizedException('Token invalide ou expiré');
    }
  }
}
