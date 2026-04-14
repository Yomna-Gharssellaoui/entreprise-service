import { Module } from '@nestjs/common';
import { ConfigModule } from '@nestjs/config';
import { ConfigService } from '@nestjs/config';
import { TypeOrmModule } from '@nestjs/typeorm';
import * as mysql from 'mysql2/promise';
import configuration from './config/configuration';
import { UsersModule } from './users/users.module';
import { AuthModule } from './auth/auth.module';
import { CustomersModule } from './customers/customers.module';
import { User } from './users/user.entity';

@Module({
  imports: [
    ConfigModule.forRoot({
      isGlobal: true,
      load: [configuration],
    }),
    TypeOrmModule.forRootAsync({
      inject: [ConfigService],
      useFactory: async (config: ConfigService) => {
        const cfg = config.get('mysql') as any;
        const host = cfg.host as string;
        const port = cfg.port as number;
        const user = cfg.user as string;
        const password = cfg.password as string;
        const userDbName = cfg.userDbName as string;

        const conn = await mysql.createConnection({ host, port, user, password, multipleStatements: false });
        try {
          await conn.query(`CREATE DATABASE IF NOT EXISTS \`${userDbName}\``);
        } finally {
          await conn.end();
        }

        return {
          type: 'mysql',
          host,
          port,
          username: user,
          password,
          database: userDbName,
          entities: [User],
          synchronize: true,
          logging: false,
        };
      },
    }),
    CustomersModule,
    UsersModule,
    AuthModule,
  ],
  providers: [],
})
export class AppModule {}
