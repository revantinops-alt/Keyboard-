# MILOS AI Keyboard

Starter Android project: custom Android IME keyboard with MILOS AI Chat, Rewrite, and Translate buttons.

## Build with GitHub Actions
1. Upload the contents of this folder to the root of a GitHub repository (extract ZIP first).
2. Push to the `main` branch, or open Actions and run **Build MILOS AI Keyboard APK** manually.
3. Download the `milos-ai-keyboard-apk` artifact from the completed workflow.

## Backend contract
Set an HTTPS endpoint in the MILOS AI app. It receives:
`{"task":"chat|rewrite|translate","text":"..."}`

It must return:
`{"result":"AI response text"}`

Keep provider API keys on your backend, never in the APK. This ZIP does not include an AI provider backend or API key. The backend must implement authentication, rate limiting, and provider calls.

## Notes
- This is a starter project, not a finished production keyboard.
- Rewrite/Translate operate on selected text if available, otherwise text before cursor.
- Chat replies can be inserted into the active text field.
- Keyboard layout is intentionally minimal and can be refined.
