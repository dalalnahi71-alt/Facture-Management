INVOICEFLOW FRONTEND — UPDATED

This ZIP contains only the frontend. It does not replace or modify your Spring Boot backend.

RUN
1. Extract this ZIP into one folder.
2. Open that folder in VS Code.
3. Open index.html with VS Code Live Server.
4. Use http://127.0.0.1:5500 (or http://localhost:5500).
5. Start PostgreSQL, the four Spring services, and the API Gateway.

BACKEND CONNECTION
The browser communicates only with the API Gateway at http://localhost:8080.
The routes and request/response fields were checked against the supplied GitHub project source:
- POST /auth/register, POST /auth/login, GET /auth/me
- GET/POST/PUT/DELETE /clients and /clients/{ice}
- GET/POST/PUT/DELETE /factures and /factures/{id}; PUT /factures/{id}/emettre; GET /factures/{id}/pdf
- GET/POST/PUT/DELETE /paiements and /paiements/{id}

FEATURES
- English, French, and Arabic language selector. Arabic switches the layout to RTL.
- Global search queries the real clients, invoices, and payments endpoints, then opens the matching section with the search applied.
- Table search fields filter the loaded records as you type.
- Analytics uses live GET /factures and GET /paiements data to calculate KPI cards, monthly invoiced/payment trends, invoice status distribution, and payment-method totals. No demo financial figures are inserted.
- Invoice creation sends clientIce, dateEcheance, and invoice lines using the backend DTO field names.
- Payment creation only offers invoices with status EMISE or EN_RETARD, as required by the supplied payment service.
- PDF downloads use the authenticated invoice PDF endpoint.

AUTH
The access token is stored in localStorage and sent as Authorization: Bearer <token>. The supplied backend is stateless and does not expose a logout endpoint; logout clears the browser token.

IMPORTANT TEST NOTE
Static JavaScript syntax and local HTML references were checked. The endpoint paths and JSON fields were matched to the supplied backend source. This package environment cannot connect to the PostgreSQL database or your Windows localhost services, so a live end-to-end test must still be performed with your backend running locally. The supplied Gateway CORS configuration allows both http://127.0.0.1:5500 and http://localhost:5500.
