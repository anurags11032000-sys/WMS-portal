# Logistics & Warehouse Management System

Role-based warehouse workflow system with:
- Spring Boot backend (`restcontroller`, `service`, `repository`, `security`)
- JWT authentication (credential login + optional Google endpoint)
- MySQL + Flyway migrations
- React frontend with role dashboards

## Roles and Capabilities

- `ADMIN`
  - Create inbound/outbound orders
  - Manage warehouses and inventory catalog
  - Cancel orders
  - Track/cancel shipments
- `MANAGER`
  - Validate inbound capacity and outbound stock
  - Approve/reject pending orders with remarks
- `STAFF`
  - Execute approved orders (inbound storage / outbound pick-pack-dispatch)
  - Update shipment tracking and status

## Workflow

1. Admin creates order (`INBOUND` or `OUTBOUND`) -> status `PENDING_MANAGER_REVIEW`
2. Manager approves/rejects:
   - Inbound: checks warehouse capacity
   - Outbound: checks stock availability
3. If approved -> `APPROVED_FOR_STAFF`
4. Staff executes:
   - Inbound: stock increases, warehouse occupancy increases
   - Outbound: stock decreases, shipment auto-created
5. Admin monitors orders/shipments and can cancel where applicable

## API Highlights

Auth:
- `POST /api/auth/login` (email/password/role)

Orders:
- `GET /api/v1/orders`
- `POST /api/v1/orders` (`ADMIN`)
- `GET /api/v1/orders/manager/queue` (`MANAGER`)
- `PATCH /api/v1/orders/{id}/manager-review` (`MANAGER`)
- `GET /api/v1/orders/staff/queue` (`STAFF`)
- `PATCH /api/v1/orders/{id}/staff-execute` (`STAFF`)
- `PATCH /api/v1/orders/{id}/cancel` (`ADMIN`)

Shipments:
- `GET /api/v1/shipments`
- `PATCH /api/v1/shipments/{id}/tracking` (`ADMIN`,`STAFF`)
- `PATCH /api/v1/shipments/{id}/cancel` (`ADMIN`)

Health:
- `GET /api/v1/public/health`

## Run MySQL (Docker)

```bash
cd /Users/anurag/Documents/Playground/backend
docker compose up -d
```

Note: if host `3306` is in use, map MySQL to another host port (example `3307`) and update `DB_URL` accordingly.

## Backend Env (STS Run Configuration)

Use these environment variables:

```text
APP_PROFILE=mysql
SERVER_PORT=8081
FRONTEND_URL=http://localhost:5173

DB_URL=jdbc:mysql://127.0.0.1:3307/wms_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=wms_user
DB_PASSWORD=wms_password

JWT_SECRET=your-very-long-jwt-secret-at-least-32-characters
JWT_EXPIRATION_MS=86400000

ADMIN_EMAILS=sanurag078@gmail.com
```

## Default Credential Users (auto-seeded)

- Admin: `admin@wms.local` / `Admin@123`
- Manager: `manager@wms.local` / `Manager@123`
- Staff: `staff@wms.local` / `Staff@123`

These are created automatically on startup if missing.

## Frontend Run

```bash
cd /Users/anurag/Documents/Playground/frontend
cp .env.example .env
npm install
npm run dev
```

`.env`:

```env
VITE_API_BASE_URL=http://localhost:8081
```

Open `http://localhost:5173`.
