# RIKSDO UPI Checkout

Static, mobile-friendly UPI checkout starter for the RIKSDO Small Business Growth Kit.

## Configuration
- Product: RIKSDO Small Business Growth Kit
- Price: INR 199
- UPI ID: 9978603383-2@ybl
- Delivery preference: Email + WhatsApp, fulfilled manually after verification

## Publish with GitHub Pages
1. Open repository Settings → Pages.
2. Under Build and deployment, select Deploy from a branch.
3. Select branch main and folder /(root), then Save.
4. Wait for the Pages deployment, then test the published URL on a phone.

## Payment and delivery limitations
This is a static page. It launches a UPI payment intent and prepares an order message. It does not receive trusted payment status, store orders on a server, verify UTRs, send email, or deliver files automatically.
- Verify the actual INR 199 credit and matching transaction reference in your bank/UPI app before sending any files.
- Never treat a screenshot or a customer-provided UTR alone as proof of payment.
- Never request UPI PIN, OTP, password, or card details.
- Send the ZIP/download link to the customer's email and WhatsApp only after verification.
- Add a verified support contact, privacy notice, refund/cancellation policy, and customer support details before public launch.
- Confirm with your bank/UPI provider that the personal account is suitable for the intended commercial use.

## Next backend phase
A secure backend is required for persistent orders, admin login, payment review, private download tokens, and automated email/WhatsApp delivery. Direct UPI does not provide a trustworthy automatic confirmation callback on this static page.
