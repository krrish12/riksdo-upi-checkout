# RIKSDO UPI API

Spring Boot 3 / Java 21 API for manual UPI order review and protected download release.

## API
- POST /api/orders — create an order
- POST /api/orders/{orderId}/utr — submit UTR and payment date
- GET /api/admin/orders — list orders (X-Admin-Token)
- POST /api/admin/orders/{orderId}/verify — verify after checking the actual bank statement (X-Admin-Token)
- POST /api/admin/orders/{orderId}/reject — reject submitted UTR (X-Admin-Token)
- GET /api/download/{orderId}?token=... — temporary download redirect after verification
- GET /api/health — health check

Never approve based on a screenshot or a UTR alone. Match the transaction in the recipient bank/UPI statement. Do not ask customers for PINs or OTPs.

## Render
Deploy this directory as a Docker web service, or use the repository root with Dockerfile path backend/Dockerfile. Configure PostgreSQL connection variables and a long random RIKSDO_ADMIN_TOKEN. Set PRODUCT_FILE_URL to a private, expiring product URL before approving any orders.

The free Render Postgres plan may have lifecycle/retention limits and is not guaranteed permanent. Review current Render pricing and database expiry policy before relying on it for real sales.

Email and WhatsApp notifications are not wired yet; this MVP returns an admin-generated download URL for manual sending.
