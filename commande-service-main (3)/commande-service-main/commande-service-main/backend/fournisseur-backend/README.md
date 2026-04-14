# Fournisseur Service — Microservices Project

## Architecture

L’interface **Fournisseurs** est intégrée dans **mini-erp-front** (`http://localhost:4200`, route `/fournisseurs`). Aucun second serveur Angular n’est nécessaire pour l’usage courant.

Le dossier `frontend/fournisseur-frontend` reste un projet Angular à part (optionnel / historique).

```
┌──────────────────────┐       ┌──────────────────────┐       ┌───────────┐
│  mini-erp-front      │──────▶│  Spring Boot 3.2.x   │──────▶│  MySQL 8  │
│  (port 4200)         │  HTTP │  fournisseur-service │  JPA  │  (3306)   │
│  route /fournisseurs │       │  (port 8083)         │       │           │
└──────────────────────┘       └──────────────────────┘       └───────────┘
```

### Services présents
| Service | Technologie | Port | Rôle |
|---------|-------------|------|------|
| **fournisseur-service** | Spring Boot 3.2.5 / Java 17 | 8083 | API REST CRUD fournisseurs |
| **mini-erp-front** (module Fournisseurs) | Angular | 4200 | Interface utilisateur |

### Services référencés mais non inclus
- **Eureka Server** (port 8761) — Service Discovery (désactivé par défaut)
- **API Gateway** — Non présent
- **Auth/User Service** (port 3000) — Backend Node.js d'authentification (non présent)

---

## Prérequis

| Outil | Version | Installation |
|-------|---------|-------------|
| Java JDK | 17 | [Adoptium](https://adoptium.net/) |
| MySQL | 8.0+ | [MySQL Downloads](https://dev.mysql.com/downloads/) |
| Node.js | 18+ | [Node.js](https://nodejs.org/) |
| IntelliJ IDEA | 2023+ | [JetBrains](https://www.jetbrains.com/idea/) |

> Maven est inclus via le wrapper (`mvnw`), pas besoin de l'installer.

---

## Configuration

### 1. Base de données MySQL

```sql
mysql -u root -p

CREATE DATABASE IF NOT EXISTS fournisseur_db;
```

### 2. Configuration backend

Fichier : `src/main/resources/application.properties`

```properties
# Adapter si nécessaire :
spring.datasource.username=root
spring.datasource.password=          # <-- votre mot de passe MySQL ici
```

---

## Démarrage

### Ordre de lancement
1. **MySQL** (doit être en cours d'exécution)
2. **Backend** Spring Boot (fournisseur-service)
3. **mini-erp-front** (`cd frontend/mini-erp-front` puis `npm start`) — pas besoin de lancer `fournisseur-frontend` sur un autre port si vous utilisez déjà Mini ERP.

### Backend (Spring Boot)

```bash
cd /Users/azizdouagi/Documents/esprit/microS

# Compiler
./mvnw clean compile -DskipTests

# Lancer
./mvnw spring-boot:run
```

Vérification : `http://localhost:8083/api/fournisseur/fournisseurs` (avec le profil `dev` par défaut, ou JWT Keycloak si profil `keycloak`).

### Frontend (Mini ERP — recommandé)

```bash
cd frontend/mini-erp-front
npm install
npm start
```

Ouvrir `http://localhost:4200/fournisseurs`.

### Frontend autonome (optionnel)

Seulement si vous maintenez encore le projet `frontend/fournisseur-frontend` séparément : `npm start` dans ce dossier (choisir un port libre si 4200 est pris, ex. `npx ng serve --port 4300`).

---

## IntelliJ IDEA — Guide de configuration

1. **File → Open** → sélectionner le dossier `microS`
2. IntelliJ détecte le `pom.xml` → cliquer **"Trust Project"**
3. **File → Project Structure → Project** → SDK = **Java 17**, Language level = **17**
4. Panneau Maven (droite) → cliquer **🔄 Reload All Maven Projects**
5. Ouvrir `FournisseurServiceApplication.java` → clic droit → **Run**
6. Terminal intégré : `cd frontend/mini-erp-front && npm install && npm start` (ou le front autonome `frontend/fournisseur-frontend` si besoin)

---

## Endpoints API

| Méthode | URL | Description |
|---------|-----|-------------|
| GET | `/fournisseurs` | Lister tous les fournisseurs |
| GET | `/fournisseurs/{id}` | Obtenir un fournisseur par ID |
| POST | `/fournisseurs` | Créer un fournisseur |
| PUT | `/fournisseurs/{id}` | Modifier un fournisseur |
| DELETE | `/fournisseurs/{id}` | Supprimer un fournisseur |
| GET | `/actuator/health` | Vérifier l'état du service |

### Exemple de création

```bash
curl -X POST http://localhost:8082/fournisseurs \
  -H "Content-Type: application/json" \
  -d '{"nom":"Fournisseur Test","email":"test@email.com","telephone":"12345678","adresse":"Tunis"}'
```

---

## Routes Frontend

| Route | Composant | Description |
|-------|-----------|-------------|
| `/fournisseurs` | FournisseurListComponent | Liste des fournisseurs |
| `/add` | FournisseurFormComponent | Ajouter un fournisseur |
| `/edit/:id` | FournisseurFormComponent | Modifier un fournisseur |
| `/login` | LoginComponent | Page de connexion* |
| `/register` | RegisterComponent | Page d'inscription* |
| `/admin` | AdminDashboardComponent | Dashboard admin* |
| `/users` | UserListComponent | Gestion utilisateurs* |

> *Ces pages nécessitent un backend d'authentification sur `localhost:3000` (non inclus).

---

## Problèmes fréquents et solutions

### Le backend ne démarre pas

| Problème | Solution |
|----------|----------|
| `Communications link failure` | Vérifier que MySQL est en cours d'exécution |
| `Access denied for user 'root'` | Vérifier le mot de passe dans `application.properties` |
| `Unknown database 'fournisseur_db'` | Exécuter `CREATE DATABASE fournisseur_db;` |
| Port 8083 déjà utilisé | Windows : `Get-NetTCPConnection -LocalPort 8083` puis arrêter le PID ; Linux/macOS : `lsof -i :8083` |

### Le frontend ne démarre pas

| Problème | Solution |
|----------|----------|
| `ng: command not found` | Utiliser `npx ng serve` au lieu de `ng serve` |
| Erreurs de compilation TS | Exécuter `npm install` puis réessayer |
| Port 4200 occupé | `npx ng serve --port <autre>` (ex. 4300) dans le dossier du front utilisé |

### IntelliJ

| Problème | Solution |
|----------|----------|
| Imports non résolus | Maven → Reload All Maven Projects |
| JDK non trouvé | File → Project Structure → SDK → Add JDK 17 |
| Lombok non reconnu | Settings → Plugins → installer "Lombok" + activer Annotation Processing |
| `.mvnw` permission denied | Terminal : `chmod +x mvnw` |

---

## Stack technique

- **Backend** : Java 17, Spring Boot 3.2.5, Spring Data JPA, Hibernate, Lombok
- **Base de données** : MySQL 8, Hibernate DDL auto-update
- **Frontend** : Angular 18, Angular Material, Tailwind CSS, RxJS
- **Build** : Maven 3.9 (wrapper), npm
