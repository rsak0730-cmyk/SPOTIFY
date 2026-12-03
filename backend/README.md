# GlassTone Streaming API

Free-tier-friendly serverless API for the GlassTone Android client. This service uses Audius public catalogue and stream endpoints; it does not host or re-upload audio.

## Routes
- GET /api/health — service health
- GET /api/catalog?kind=trending&limit=20 — trending tracks
- GET /api/catalog?kind=latest&limit=20 — latest tracks
- GET /api/catalog?kind=search&q=term — search
- GET /api/stream?id=TRACK_ID — resolves a provider stream

## Deploy
Create/link the Vercel project to this GitHub repository with the project root set to `backend`. The Vercel Hobby plan is sufficient for development within its current usage limits. No Supabase project or paid upgrade is required.

Optional: set `AUDIUS_API_KEY` in Vercel project environment variables to raise provider rate limits. Read-only endpoints may work without it. Never put an API secret in the Android app.

## Rights and limitations
Only play tracks the provider makes streamable and for which the provider/user has granted the relevant rights. This API does not bypass subscription, DRM, geographic, or rights restrictions. Provider availability and rate limits apply.
