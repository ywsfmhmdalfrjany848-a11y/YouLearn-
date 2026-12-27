# YouLearn (Android)

A native Android rewrite of the **YouLearn** educational social platform built with **Kotlin**, **Jetpack Compose**, and **Material Design 3**.

## Features Ported
- **Home Feed**: Stories bar, quick post composer (text, lesson, question, poll), daily learning streak card, study journey summary card, curricula & teachers showcase, feed mode tabs, category filters, interactive reactions (5 emojis), poll voting, comments, bookmarks, and post sharing.
- **Smart Search & Curricula**: Real-time search across teachers, lessons, communities, and posts with recent search chips and teacher follow toggles.
- **Smart Study Plan (4-Station Roadmap)**: Interactive winding study map over meadow artwork with sequential unlocking across **Learn Lesson**, **Interactive Quiz**, **Quick Review (Mind Map + Worked Examples)**, and **Mastery Challenge** plus a plan customization wizard and progress persistence.
- **Quizzes & Contests**: Explore quizzes, create custom quizzes, full-screen quiz player with instant grading & explanations, weekly contests with points rewards, and leaderboard.
- **Educational Shorts (Reels)**: Vertical pager with likes, comments preview, saves, follows, and animated playback indicator.
- **Library & Courses**: Filterable educational resources (summaries, notes, books, mind maps), bookmarking, offline save action, add resource modal, and structured courses with enrollment tracking.
- **Communities**: Study groups hub, create group dialog, join/leave toggles, and group details with rules.
- **Messages & Notifications**: Direct and group chat inbox with filters, chat thread view with quick replies and emoji reactions, plus categorized notifications center.
- **Points Wallet**: Balance hero card, daily check-in streak, redeemable perks (post boost, star badge, gold avatar frame), and filtered transaction history.
- **Study Helper (AI Ecosystem)**: Multi-tool selector and 8 personality modes backed by a fast local curriculum assistant.
- **Profile & Settings**: Profile banner, gold avatar frame perk, stats, badges, profile editing, saved/my posts tabs, Dark Mode, Arabic (RTL) / English (LTR) switching, platform modes, feed visibility toggles, and privacy policy.

## Architecture & Tech Stack
- Kotlin + Jetpack Compose + Material 3
- Single-Activity MVVM (`MainActivity`, `YouLearnViewModel`, `StateFlow`)
- Bundled local Google Fonts (`Cairo`, `Plus Jakarta Sans`, `JetBrains Mono`)
- Local persistence via `SharedPreferences` (`YouLearnPreferences`)
- Custom adaptive launcher icon

## Stubbed / Local-Only Integrations (TODOs)
- Cloud backend (PostgreSQL/Express) & Firebase Authentication/Firestore are replaced by local reactive state and `SharedPreferences`.
- YouTube Data API / live HLS video streaming and WebSockets are replaced by local curated drawable previews and in-app lesson navigation.
- AI Study Helper uses a fast local curriculum knowledge responder; connect a live cloud AI API (e.g., Gemini via Firebase AI Logic) for open-ended responses.
- File/media upload pickers and push notifications are omitted for local build simplicity.
