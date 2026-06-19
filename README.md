# MemoryOS Android

MemoryOS is an offline-first Android memory assistant designed to continuously capture speech, transform it into structured memories, and make those memories searchable without relying on expensive cloud infrastructure.

## Architecture

```mermaid
flowchart TD
    A["Microphone"] --> B["AudioRecordingService"]
    B --> C["AudioRecord + Circular Buffer"]
    C --> D["VAD Engine"]
    D -->|Speech| E["AudioChunkManager"]
    D -->|Silence| F["Discard"]
    E --> G["WorkManager Queue"]
    G --> H["TranscriptionManager"]
    H --> I["MemoryExtractionEngine"]
    I --> J["MemoryScorer"]
    J --> K["EmbeddingService"]
    K --> L["Room / SQLite"]
    L --> M["MemorySearchEngine"]
    M --> N["LLMProvider"]
    N --> O["Chat UI"]
```

```mermaid
flowchart LR
    subgraph Device
        A["Foreground recording"]
        B["Offline STT"]
        C["Rule-based extraction"]
        D["Embeddings"]
        E["Room database"]
        F["Compose UI"]
    end
    subgraph Optional Cloud
        G["OpenRouterProvider"]
        H["Future sync API"]
    end
    A --> B --> C --> D --> E --> F
    F -. optional .-> G
    E -. future .-> H
```

## Package Structure

```text
app/src/main/java/com/memoryos/app
├── core
│   ├── ai
│   ├── audio
│   ├── database
│   ├── embeddings
│   ├── search
│   └── utils
├── data
│   ├── local
│   └── repositories
├── di
├── domain
│   ├── model
│   ├── repository
│   └── usecase
├── features
│   ├── chat
│   ├── home
│   ├── memories
│   ├── recap
│   └── settings
├── services
├── ui
└── workers
```

## Database Schema

| Entity | Purpose | Key Fields |
|---|---|---|
| `AudioChunk` | Tracks chunked PCM files | `id`, `filePath`, `startTimestamp`, `endTimestamp`, `processed`, `speechProbability` |
| `Transcript` | Stores STT output per chunk | `audioChunkId`, `text`, `language`, `confidence` |
| `Memory` | Searchable memory records | `summary`, `timestamp`, `importance`, `embedding`, `conversationId` |
| `Person` | Extracted people metadata | `name`, `aliases` |
| `Task` | Commitments and open tasks | `title`, `description`, `dueDate`, `status` |
| `Tag` | User and system tags | `name` |
| `ConversationSession` | Meeting and timebox grouping | `title`, `startTime`, `endTime` |
| `DailyRecap` | Generated recap snapshots | `dateEpochDay`, `title`, `body` |

## Cost-Minimized Technical Choices

- Recording, chunking, VAD, extraction, storage, and search run on-device.
- `VadEngine`, `TranscriptionManager`, `EmbeddingService`, and `LLMProvider` are interfaces so native or cloud-backed implementations can be swapped later.
- Initial semantic retrieval can rely on Room plus text search and lightweight local embeddings before moving to `pgvector`, `Qdrant`, or `Chroma`.
- Native `whisper.cpp` or `Vosk` should be added as a later implementation step without changing the rest of the app architecture.

## Gradle Dependencies

- Jetpack Compose + Material 3
- Hilt
- Room
- WorkManager
- DataStore
- Coroutines
- Kotlinx Serialization / Datetime

## Milestones

1. Phase 1: Project scaffold, manifest, Hilt, Room, Compose, foreground recording service.
2. Phase 2: Replace energy-based VAD with WebRTC VAD or Silero JNI wrapper.
3. Phase 3: Integrate `whisper.cpp` or `Vosk` through native bindings.
4. Phase 4: Expand extraction into GLiNER or TFLite NER pipeline.
5. Phase 5: Upgrade embeddings from hashing baseline to MiniLM or BGE-small TFLite.
6. Phase 6: Add local LLM runtime or optional OpenRouter-backed chat.
7. Phase 7: Improve recaps, exports, privacy tooling, and settings depth.
8. Phase 8: Benchmark battery, storage, latency, and end-to-end reliability.

## Battery Optimization Strategy

- Use VAD before chunk persistence to avoid writing silence.
- Keep chunk duration capped at 30 seconds to reduce long-running memory pressure.
- Use `WorkManager` for deferred transcription and recap generation instead of always-on heavy processing.
- Prefer charging-only or screen-off user-selectable transcription modes later for weaker devices.
- Delete processed raw audio automatically when enabled in settings.

## Security And Privacy

- Raw audio remains on-device by default.
- Cloud answering is optional and isolated behind `LLMProvider`.
- Backups are disabled to avoid silent leakage of sensitive audio.
- Future hardening should add SQLCipher, encrypted exports, and biometric app lock.

## Future Wearable Architecture

- Keep ingestion decoupled from source device.
- Add a future `CaptureSource` abstraction for phone, Wear OS, or ESP32 relay.
- Reuse the same chunk, transcript, memory, and search pipeline regardless of capture origin.

## Implementation Notes

- This repository currently contains the production-oriented scaffold and core contracts.
- Native STT, real vector embeddings, and richer entity extraction are intentionally abstracted so they can be added incrementally without rewriting the app.
