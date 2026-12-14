# ADR-0001 — Paper as the initial keyboard palette

## Context

The owner supplied a warm, light keyboard screenshot as the desired visual direction. The Android 16 device is configured for night mode, while the current Sanskript keyboard was dark and still showed the early three-row spike.

## Options

1. Follow system night mode immediately.
2. Use the owner's Paper reference as the keyboard default and retain Graphite as a token set.

## Decision

Use the Paper palette as the initial keyboard appearance regardless of system night mode. Preserve the nine-row Sanskript geometry and do not copy the reference keyboard's assets or exact layout. A theme picker and system-following selection are outside this change.

## Consequences

- The keyboard visual direction is consistent with the owner's reference on the current device.
- The default is intentionally different from the earlier System Default decision in D-11; CR-0001 records the owner request.
- Graphite remains defined, but runtime theme selection is not yet exposed.
- Device validation remains blocked until the owner approves the pending APK installation.

## Rollback

Restore the pre-CR-0001 keyboard token selection and revert the active renderer/inset integration. Keep the nine-row renderer and its tests intact.
