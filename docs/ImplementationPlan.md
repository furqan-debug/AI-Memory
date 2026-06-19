# MemoryOS Implementation Plan

## Phase 1: Core Android Foundation

- Establish Gradle, Hilt, Compose, Room, WorkManager, and app navigation.
- Ship `AudioRecordingService` with persistent notification and boot restart.
- Store chunked PCM audio with per-chunk metadata.

## Phase 2: Capture Intelligence

- Replace baseline energy VAD with WebRTC VAD first, then evaluate Silero JNI.
- Add session segmentation and heuristics for conversation boundaries.
- Add user-configurable recording policies for battery-sensitive devices.

## Phase 3: Offline Transcription

- Integrate `whisper.cpp` via JNI as the default local transcription engine.
- Provide `Vosk` as a low-RAM fallback profile.
- Add model download manager with `tiny` and `base` options.

## Phase 4: Structured Memory Extraction

- Keep rule engine for deterministic extraction.
- Add GLiNER or a compact NER TFLite model for improved people, date, and task extraction.
- Create joins across transcript, memory, person, task, and tag tables.

## Phase 5: Search And Retrieval

- Improve FTS indexing.
- Replace hashing embeddings with MiniLM or BGE-small mobile runtime.
- Add hybrid ranking: keyword match + embedding score + recency + importance.

## Phase 6: Chat

- Use retrieval-only by default.
- Add local LLM packaging profiles for stronger phones.
- Keep OpenRouter strictly opt-in for low-end devices or power users.

## Phase 7: Recaps And Exports

- Generate daily and weekly recaps from structured memory signals.
- Add export to JSON/Markdown/CSV.
- Add raw audio deletion, retention windows, and privacy controls.

## Phase 8: Production Hardening

- Add benchmarks for battery, RAM, and storage.
- Add crash recovery and database migration tests.
- Prepare for multi-device capture inputs and optional cloud sync.
