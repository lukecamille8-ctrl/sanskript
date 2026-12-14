# 21 — AUTHENTICATION & ACCOUNT SPEC (Google · Microsoft · Apple) — implementation-level
Replaces the one-paragraph treatment in 05§AU. Registry: AU01–AU04 + AU05–AU12 (added). Facts about SDK/console behavior MUST be re-verified against current official docs at build time (they change); items marked ⚠verify are known-uncertain.

## 1. Principles (binding)
1. **Optional:** typing and all local features work with no account, offline, forever. Sign-in only unlocks sync/backup, cloud clipboard, cloud-AI credits.
2. **Auth lives in the companion app UI only.** The IME never shows a login screen. If a token is needed and unavailable, R3 shows a chip "Sign in to sync" that deep-links to the app (`sanskript://account`).
3. **No raw provider tokens stored by our code.** The auth SDK persists its session; we store only an encrypted `AccountState` (uid, display name, email (if given), provider ids, plan flags) for offline UI.
4. **No content ever goes to the identity provider.** Auth traffic goes through `NetworkGate` (ledger entry "auth/<provider>", no payload); Offline mode disables sign-in with a clear message.
5. **OAuth only in a system browser surface (Custom Tabs / Credential Manager UI).** Never an embedded WebView.
6. **Provider-agnostic core:** features depend on `IdentityService` (interface), never on Firebase/MSAL types.

## 2. Architecture decision (ADR-AUTH-1)
| Option | Description | Verdict |
|---|---|---|
| **A (default)** | **Firebase Authentication as identity broker** for all three providers; one Firebase UID; backend verifies Firebase ID tokens | **Chosen**: one SDK, built-in account linking, only practical route for Sign in with Apple on Android, simple backend verification |
| B | Native provider SDKs + own backend verifying each provider's ID token and minting own sessions | More control/less Google dependency; more code and security surface — keep as future swap behind `IdentityService` |
| C | Hybrid: Credential Manager for Google, MSAL for Microsoft (needed for Graph/OneDrive tokens), Apple via web | Allowed *inside* A: use MSAL only when Microsoft Graph access is required (XD01) |
Risks of A (record in ADR): Google/Firebase dependency; behavior on devices without Google Play services ⚠verify (test on a non-GMS device; if Google sign-in is unavailable there, Microsoft/Apple web flows must still work or the UI hides the unavailable provider with an explanation).

```kotlin
interface IdentityService {
  val state: StateFlow<AccountState>            // SignedOut | SigningIn | SignedIn(user) | Error(kind)
  suspend fun signIn(provider: ProviderId, activity: Activity): Result<AccountState>
  suspend fun link(provider: ProviderId, activity: Activity): Result<AccountState>
  suspend fun reauthenticate(provider: ProviderId, activity: Activity): Result<Unit>
  suspend fun idToken(forceRefresh: Boolean = false): Result<String>   // for backend calls via NetworkGate
  suspend fun signOut(wipeLocalSyncData: Boolean)
  suspend fun deleteAccount(exportFirst: Boolean): Result<Unit>
  fun availableProviders(): List<ProviderAvailability>                 // flags + device capability
}
enum class ProviderId { GOOGLE, MICROSOFT, APPLE }                     // extensible
```
Modules: `:auth` (IdentityService + `FirebaseIdentityService`, `FakeIdentityService`), `:sync` (consumes `idToken`), `:app` (UI). Feature flags: `auth.providers.google|microsoft|apple` (remote config + local override) so a provider can be turned off without a release.

## 3. Provider flows
### 3.1 Google
1. Create Web OAuth client (server client ID) + Android OAuth client(s) (package + SHA-1 of debug, release and **Play App Signing** key) in Google Cloud / Firebase.
2. Android: **Credential Manager** with `GetSignInWithGoogleOption` (explicit "Sign in with Google" button flow), server client ID, **nonce** (random, hashed) → `GoogleIdTokenCredential` → `GoogleAuthProvider.getCredential(idToken)` → `FirebaseAuth.signInWithCredential`.
3. Handle: user cancelled (silent return), `NoCredentialException` (no Google account → prompt to add), network error, GMS missing/outdated (hide provider + explain), revoked access.
4. Button follows Google's official branding rules (fetch current guidelines; do not restyle the logo).
### 3.2 Microsoft (personal + work/school)
1. Entra app registration supporting "accounts in any organizational directory and personal Microsoft accounts"; configure the redirect that the chosen path needs (Firebase handler URL for the Firebase OAuth path; `msauth://<package>/<signature-hash>` for MSAL).
2. Default path: `OAuthProvider.newBuilder("microsoft.com")` with `tenant=common`, scopes `openid profile email`, `prompt=select_account`, `startActivityForSignInWithProvider`.
3. **Graph/OneDrive (XD01)**: separate *incremental consent* later with MSAL for `Files.ReadWrite.AppFolder` (⚠verify scope name) — never requested at sign-in.
4. Work accounts may be blocked by tenant policy → show a specific message ("Your organization doesn't allow this app").
### 3.3 Apple (no native Android SDK → web flow)
1. Needs Apple Developer Program: App ID with Sign in with Apple, **Services ID**, return URL (the Firebase auth handler), Sign-in key (.p8), team ID → entered in Firebase console (HUMAN H-5).
2. `OAuthProvider.newBuilder("apple.com")` with scopes `email name`; locale param.
3. **Quirks to implement:** (a) Apple returns the user's name **only on first authorization** → capture and store immediately (profile name field), never rely on it later; (b) email may be a **private relay** address → never use email as identity key, show "Private email" label; (c) **token revocation on account deletion** is required by Apple's rules for apps with account deletion → call revocation using the authorization code/refresh token (⚠verify whether the current Firebase SDK supports `revokeAccessToken`; otherwise do it from the backend with a client-secret JWT built from the .p8 key); (d) the flow opens in a Custom Tab and returns via the Firebase handler — test on devices with different default browsers.
### 3.4 Drive/OneDrive backup connect (XD01) — separate from sign-in
Google: Authorization API for `drive.appdata` ⚠verify scope sensitivity classification (sensitive/restricted scopes require Google OAuth verification which can take weeks → HUMAN task). Microsoft: MSAL incremental consent. Apple users: file export/import backup only. Backups are encrypted client-side before upload (key per `21§7`). Revoking consent = deletes nothing locally; "Disconnect" removes cloud app-folder file on request.

## 4. Account linking, collisions, identity rules
- Firebase setting ⚠verify: "Link accounts that use the same email" (recommended) vs "Create multiple accounts for each identity provider". With linking ON: same verified email across Google/Microsoft → one UID. Apple private-relay emails won't match → offer manual **Link provider** in Account screen.
- Handle `FirebaseAuthUserCollisionException` by keeping the pending credential, asking the user to sign in with the existing provider, then linking. Copy: "This email already has a Sanskript account. Sign in with Google to connect Microsoft."
- Never merge accounts silently; never treat unverified emails as identity proof; UID is the only identity key.
- Unlinking requires ≥1 remaining provider and recent re-auth.

## 5. Sessions, tokens, offline
Firebase ID token ≈1h, auto-refresh; backend calls call `idToken()` per request via an OkHttp interceptor (through NetworkGate). Persist nothing sensitive besides encrypted `AccountState`. Offline: UI shows cached identity; sync queues; AI cloud disabled with reason. Token expiry while offline → silent degrade; when online → refresh; if refresh fails with `USER_DISABLED/INVALID_REFRESH` → sign-out with explanation. **Re-authentication required** for: delete account, unlink provider, change sync passphrase, export all data, connect/disconnect Drive/OneDrive.

## 6. UI (extends 19§3.16)
Signed-out card: Google / Microsoft / Apple buttons (equal prominence, official branding, 48dp+), "Continue without account", short privacy line ("Used only for sync and backup. Your typing never leaves your device."). Loading: button shows spinner, others disabled, cancel after 20s. Errors (each with plain copy + Retry): cancelled (silent), offline, provider unavailable on device, account collision, tenant blocked, token/server error, Offline-mode-on (links to Privacy). Signed-in: avatar/initials, name, masked email, linked providers with Link/Unlink, devices (revoke), sync scope toggles, backup connect, **Delete account & data** (danger zone). All states in screenshot tests; TalkBack labels; RTL.

## 7. Sync keys (ties to AU03/AU04)
Per-device key in Keystore; account data key wrapped by a **recovery passphrase** (Argon2id/scrypt) → ADR with owner: *Option 1 passphrase (true zero-knowledge, lost passphrase = lost synced data)* vs *Option 2 device-bound with passkey/recovery codes*. Do not claim end-to-end encryption unless the server cannot decrypt. Sign-out offers: keep local data / wipe synced data.

## 8. Account deletion (Play-required) — end-to-end
1. User taps Delete account → shows what will be deleted (server profile, synced data, backups we control) and what stays local.
2. Offer **Export my data** first.
3. **Re-authenticate** (recent-login requirement).
4. Backend callable: delete `users/{uid}` + sync blobs + AI credit records; revoke Apple tokens if linked; delete Firebase user; (Drive/OneDrive app-folder files removed on user's request via their scopes).
5. Local: sign out, optionally wipe local data, keep keyboard working.
6. Confirmation screen + email-less (we may not hold email).
7. **Public web deletion page** (URL declared in Play Data Safety): lets a user request deletion without installing the app (HUMAN H-10; agent drafts content and a minimal verified-request flow or documented email process).
Tests: delete with each provider; delete while offline (queued + clear messaging); delete with expired session (forces re-auth).

## 9. Backend contract (if the owner provides one — H-6)
Verify Firebase ID tokens (Admin SDK or JWKS): signature, `iss`, `aud`, `exp`, `sub`=uid; reject others; per-UID rate limits; optional App Check/Play Integrity ⚠verify; logs never contain tokens/PII; schema `users/{uid}{createdAt, providers[], plan, deleted?}` + opaque encrypted blobs; no plaintext content; region/data-residency note in privacy policy. Without a backend: sign-in + Drive/OneDrive backup still work (XD01), cloud AI via BYOK.

## 10. Privacy & compliance
Collected: UID, provider ids, email/name if provided. Not collected: typed text, clipboard, contacts via auth. Data Safety form reflects this exactly; privacy policy names Firebase/Google as processor ⚠legal review; reviewers get test credentials but the app is fully usable without sign-in; Apple/Google/Microsoft branding rules followed; age/regional rules per H-10.

## 11. Testing
Unit: `FakeIdentityService` state machine; Firebase Local Emulator Suite for integration (⚠verify setup); UI tests for all states with the fake; **manual matrix** (HUMAN H-13): provider × {GMS, no-GMS} × {online, offline, flaky} × {first sign-in, repeat, collision, link, unlink, delete, token expiry, revoked consent}; security: nonce reuse rejected, redirect hijack attempt, no WebView, no token in logs/crash reports (scrubber test), backups exclude auth storage.

## 12. HUMAN setup checklist (what the agent cannot do) — copy into HUMAN_BLOCKERS.md at Stage 0
1 Firebase project; enable Auth; add Android app with all SHA-1/SHA-256 (debug, release, Play App Signing) · 2 Google Cloud OAuth consent screen + Web client ID · 3 Microsoft Entra registration + client ID/secret (Firebase) and/or MSAL config JSON + signature hash · 4 Apple Developer: App ID, Services ID, key, return URL, team ID → Firebase · 5 Choose account-linking policy · 6 Backend decision (H-6) · 7 Privacy policy + deletion page · 8 Test accounts (Google, Microsoft personal + work, Apple ID) · 9 Verification of any sensitive Google scopes (Drive) · 10 Branding assets approval.

## 13. Extending/removing providers
Add (e.g., email-link, GitHub, phone): implement `ProviderId` + builder in `FirebaseIdentityService`, add flag, UI row from config, registry row, tests, privacy map update. Remove: flag off → show "migrate" prompt to users with only that provider (link another) → after deprecation window remove code; deletion path must keep working for legacy users.
