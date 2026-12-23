# Rafiq — Architecture

## Current implementation (0.3.0)
- Android application: Kotlin, Jetpack Compose, Material 3.
- Persistence: Room database in the app's private storage.
- Data: user-authored memories, activity log, and locally persisted chat transcript.
- Database migration: schema version 1 → 2 adds the chat transcript table without deleting existing memory or activity rows.
- AI: intentionally not connected. The UI reports this accurately; no remote data is sent.

## Trust boundaries
- No network permission or external service integration is currently declared.
- No Accessibility Service, microphone, contacts, SMS, call-log, location, or device-admin capability is enabled.
- Any future integration must declare its purpose, request the minimum Android permission, and distinguish read-only from write actions.
- Sensitive actions require explicit user confirmation before execution.

## Planned modular boundaries
`ui/` for Compose screens, `data/` for Room repositories, `ai/` for model providers and routing, `automation/` for explicitly granted Android capabilities, and `security/` for approvals and audit policy. These are target boundaries, not claims that the modules already exist.


## الإدخال الصوتي
تستخدم شاشة المحادثة Android SpeechRecognizer للغة العربية المصرية (`ar-EG`). لا يطلب إذن الميكروفون إلا عند الضغط على زر الإملاء، ويظل الإدخال النصي متاحًا عند رفض الإذن أو غياب خدمة التعرف. خدمة التعرف قد تعالج الصوت محليًا أو عبر مزود النظام؛ لا يوجد ضمان للعمل دون اتصال.


## Data export boundary
Backup export is user-initiated through Android's Storage Access Framework. The app writes a versioned JSON document containing local memories, chat messages, and the latest 200 activity entries. No broad storage permission or network access is required. Import, encryption-at-rest for exported files, and cloud backup are not implemented.

## Backup import/export
Backups use the Android Storage Access Framework. Export writes a versioned JSON document to a destination selected by the user. Import accepts only `rafiq-backup-v1`, enforces a 10 MiB input limit and a 10,000-record limit, and merges records in a Room transaction. Import does not delete existing user data. The format is not encrypted; users should store exported files in a trusted location.
