# DOKU Skin Store integration

## Supabase Edge Function secrets

Configure these secrets for the `skin-store` function before enabling checkout:

- `DOKU_CLIENT_ID`: Merchant Client ID from DOKU.
- `DOKU_SECRET_KEY`: Merchant Secret Key. Never place it in Android, Git, or logs.
- `DOKU_ENVIRONMENT`: `sandbox` for testing; use `production` only after successful sandbox verification.

The implementation defaults to sandbox when `DOKU_ENVIRONMENT` is omitted.

## Notification URL

Configure DOKU Checkout notifications to:

`https://vizmufbfaghqucsoukne.supabase.co/functions/v1/skin-store/doku-webhook`

The webhook validates the DOKU HMAC signature and body digest, then fetches the authoritative transaction status before granting the skin. Duplicate callbacks are handled by the existing idempotent payment RPC.

## Testing checklist

1. Apply the DOKU provider database migration.
2. Deploy the updated `skin-store` Edge Function.
3. Set sandbox secrets and the notification URL in DOKU sandbox.
4. Make a sandbox checkout; verify return to NekOS and status reconciliation.
5. Verify paid purchases grant ownership and automatic installation.
6. Test pending/failed/expired states and duplicate notifications.
7. Only then switch DOKU credentials/environment to production.

Midtrans remains disabled in the Android payment chooser. PayPal remains available.
