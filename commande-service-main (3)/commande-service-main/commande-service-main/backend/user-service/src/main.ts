import 'reflect-metadata';
import { NestFactory } from '@nestjs/core';
import { ValidationPipe } from '@nestjs/common';
import { AppModule } from './app.module';

async function bootstrap() {
  const app = await NestFactory.create(AppModule, { cors: false });

  app.enableCors({
    origin: [
      /^http:\/\/localhost:4200$/,
      /^http:\/\/localhost:4203$/,
    ],
    allowedHeaders: [
      'Authorization', 
      'Content-Type', 
      'Accept', 
      'X-Tenant-Id', 
      'X-User-Id', 
      'X-User-Role'
    ],
    credentials: true,
  });

  app.useGlobalPipes(
    new ValidationPipe({
      whitelist: true,
      transform: true,
      forbidNonWhitelisted: true,
    }),
  );

  const port = Number(process.env.PORT || 3000);
  await app.listen(port);
}

bootstrap();
