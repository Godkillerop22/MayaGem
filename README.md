# MayaGem

An Android AI Assistant built with **Kotlin + Jetpack Compose**, uniting **Maya OS** UX & automation features with **AntiGem** developer & agentic capabilities (**MCP**, **Skills**, **Craft Anything**, **REA**).

## Key Features

### Maya OS Experience
- **Cosmic Orb Onboarding & Home**: Animated neural-mesh orb with Capabilities Wheel (Call, WhatsApp, YouTube, Phone Automation, Alarm).
- **Neumorphic Settings Suite**: Complete 25+ settings screens matching the Maya/AntiGem blueprint (`docs/MAYA_SETTINGS_BLUEPRINT.md`).
- **Event Triggers & Announcements**: Real-time `BroadcastReceiver` + `TextToSpeech` announcements for battery, charger, headphones, Bluetooth, Wi-Fi, and Airplane mode, with Sleep & Silent/DND overrides.
- **Voice Engine & Voice Guardian**: On-device owner voice enrollment (`AudioRecord` acoustic fingerprint) and verification, plus TTS/STT & barge-in settings.
- **Accessibility & Notification Automation**: `MayaGemAccessibilityService` (screen reading, WhatsApp/YouTube automation) & `MayaGemNotificationListener`.
- **Social Media Auto-Post**: Handle, default platform (Instagram/Facebook), caption style, Daily 9:16 quote story, and scheduled auto-post.
- **Security & Privacy**: App Lock, Pattern/PIN, Touch Guard, Emergency SOS, Khoya Phone Dhundo, Secret Settings.
- **Yaadein (Memory), Sub-agents & Report Formats**: Persistent memory store, sub-agent orchestration, WhatsApp group safety guard, and `{curly brace}` report templates.

### AntiGem Superpowers
- **MCP Hub**: Connect HTTP/SSE MCP servers, discover tools, and invoke them directly or from Maya Chat.
- **Skills Engine**: `SKILL.md`-style modular skills that inject specialized instructions into Maya's system prompt.
- **Craft Anything**: Generate interactive HTML/CSS/JS mini-apps via Gemini and run them live in an embedded WebView sandbox.
- **REA (Reverse Engineering & Device Inspector)**: Inspect installed Android apps, permissions, exported components, and device diagnostics.

## Build
GitHub Actions automatically builds `MayaGem-debug.apk` on every push to `main`.
