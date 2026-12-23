# Rafiq Roadmap

This roadmap is a plan, not a statement that these capabilities are already implemented.

## Current foundation
- [x] Native Android / Kotlin / Compose shell
- [x] Local Room memory and activity log
- [x] Locally persisted chat transcript
- [x] Explicit disclosure that no AI provider is connected
- [ ] Verified Android build and APK artifact
- [ ] Gemini chat with user-supplied key (implemented in 0.5.0, not yet device tested)

## Next engineering gates
1. Build and run automated tests on CI; fix all compilation and migration issues.
2. Add repository and UI tests for memories, transcript persistence, and activity history.
3. Add a provider-neutral AI interface, secure user-supplied configuration, network consent, and usage limits.
4. Add voice input/output only after explicit microphone permission and foreground-use disclosure.
5. Add Android integrations one capability at a time, with scoped permissions, approval prompts, and device tests.
6. Add encrypted export/backup with a user-selected destination and restore verification.

## Release criteria
No feature is marked complete without implementation, automated coverage where practical, and a documented device-level verification result. Root access is not required or assumed.
