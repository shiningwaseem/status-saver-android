# Status Saver – Android App

A published Android app (client project) for viewing and saving WhatsApp statuses, with a private encrypted vault.

**Live:** https://play.google.com/store/apps/details?id=com.muneebdev.statussaver

## Tech stack

Kotlin · Jetpack Compose (Material 3) · Hilt · Room · Coroutines · Clean Architecture · Google Play Billing · AdMob

## Features

- Status scanning through Android's Storage Access Framework
- Encrypted private vault with biometric and PIN app lock
- New-status notifications through a scheduled job service
- Bulk save, share and cache auto-cleanup
- Premium upgrade with Google Play Billing; AdMob ads with GDPR consent (UMP)
- Clean Architecture: data, domain and UI layers with repositories and use cases

## Run locally

```bash
# Open in Android Studio and run the app module.
# For release builds, create your own keystore and keystore.properties (not included).
```

AdMob unit IDs are replaced with placeholders; the manifest uses Google's sample app ID.

## Security note

All passwords, API keys, tokens and signing keys have been removed from this public copy. Copy `.env.example` (where present) and add your own values before running.

---

Built by **Muhammad Waseem Akhtar** · Full Stack Developer · [mwaseemakhtar.com](https://mwaseemakhtar.com) · [LinkedIn](https://www.linkedin.com/in/shiningwaseem)
