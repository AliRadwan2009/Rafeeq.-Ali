# Architecture

Current: Compose UI -> Room DAO -> SQLite. AssistantEngine interface -> NotConfiguredEngine.

Planned: domain/use-case layer; tool registry with permission/risk/reversibility metadata; approval gate; provider router for local/cloud models; audit events; opt-in encrypted backup.

Security: secrets never committed; sensitive actions require explicit approval and step-up authentication; no Root/bootloader changes in baseline.
