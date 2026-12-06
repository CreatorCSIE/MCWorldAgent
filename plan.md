# MCWorldAgent
## Minecraft Classic World Agent

> **Status:** Phase 0 complete (2026-11-12); Phase 1 write-side takeover verified — "first brick" place→explicit-save→re-enter read-back closed loop live-run on infdev 20100327 (2026-11-13); remaining planning sections still draft
> **Date:** 2026-11-13
> **Project Type:** Standalone Desktop Application
> **Target:** Minecraft Classic, Indev, Infdev, Alpha and Beta (pre-release history)
>
> **Important Notice:** This document describes the initial development direction, not a finalized technical specification. All planned features, architecture decisions, implementation priorities and compatibility assumptions may be modified, replaced, postponed or removed according to actual source-code investigation, prototype results and compatibility testing.

---

## 0. Reference Documents

This plan should be read together with the project's existing preliminary source-code research document.

The two documents have different responsibilities:

| Document | Purpose |
|---|---|
| Preliminary Source-Code Research | Records previously investigated source code, technical findings, historical implementation details and initial compatibility discoveries. |
| `plan.md` | Describes the proposed project architecture, development direction, module boundaries, UI structure and implementation roadmap. |
| Research Integration Memo | Maps confirmed research findings onto this plan: module cross-references, mandatory registry facts, vertical-slice version candidates and Phase 0 gaps. |
| Archaeology Workspace Handbook | The `minecraft-verification-analysis` workspace operating manual: version-existence indexes, evidence discipline (jar tri-state, SHA1 gate, source-tree-first-then-bytecode), physical jar base locations, standard forensics commands and a per-version readable source-tree corpus. |
| Phase 0 PoC Case File | Verified vertical-slice evidence: hook fingerprint table, Attic harness chain, old-verifier lesson, and the G1/G2/G3 answers that later phases must design against. |
| Phase 1 First-Brick Case File | Verified write-side evidence: set-side obfuscated names, place→explicit-save→re-enter read-back runs, UNSUPPORTED failure semantics, and the kill-race lesson (never force-kill while the player is in-world). |
| Phase 1 Command-Channel Case File | Verified external submit channel v1: file-queue protocol (ACCEPTED→terminal, idempotent, strict JSON subset), place/dig/getblock/save live ops, dig-persistence across re-entry, and the stale-handle fix (WORLD_SWITCHED). |

Concrete locations:

- Preliminary Source-Code Research: [minecraft-classic-to-infdev-internal-level-api-external-reuse-analysis.md](file:///E:/4k/github-projects/minecraft-verification-analysis/minecraft-classic-to-infdev-internal-level-api-external-reuse-analysis.md) (verification-analysis workspace; Classic→Infdev 20100327 scope, evidence-graded ✓/◐/？)
- Research Integration Memo: [docs/research/research-integration.md](file:///E:/4k/github-projects/MCWorldAgent/docs/research/research-integration.md)
- Archaeology Workspace Handbook: [README.md](file:///E:/4k/github-projects/minecraft-verification-analysis/README.md), with authoritative indexes [version-index.md](file:///E:/4k/github-projects/minecraft-verification-analysis/indexes/version-index.md) (client) and [server-index.md](file:///E:/4k/github-projects/minecraft-verification-analysis/indexes/server-index.md) (server)
- Phase 0 PoC Case File: [docs/research/phase0-agent-poc.md](./docs/research/phase0-agent-poc.md)
- Phase 1 First-Brick Case File: [docs/research/phase1-first-brick.md](./docs/research/phase1-first-brick.md)
- Phase 1 Command-Channel Case File: [docs/research/phase1-command-channel.md](./docs/research/phase1-command-channel.md)

**Note:** Any further source-code investigation MCWorldAgent requires (e.g. the Alpha/Beta Phase 0 gap) should be conducted directly in the archaeology workspace following its handbook workflow, reusing its indexes, readable source trees (`src-minecraft/`, 112 trees covering Pre-Classic→Beta, including 26 Beta trees) and jar base, instead of re-establishing tooling or version facts from scratch.

**No-tree fallback:** the tree corpus covers only part of the indexed versions (~112 trees vs ~306 index rows). For a version without a readable tree, the fixed "tree-first" order degrades to direct bytecode forensics: SHA1-gated original jar → `jar tf` (entry/obfuscation layout) → `javap -p -c` down to offset level; for readability, decompile with `tools/cfr-0.152.jar` and/or attach the ProGuard maps (`client0218.tiny` / per-tree `client.tiny`). The constant-fingerprint and anchor-walk strategy in the research document §6 was designed exactly for this tree-less path (the research document's own obfuscation findings were established this way).

### 0.1 How to Use These Documents

- The source-code research document provides the initial technical evidence and investigation results.
- This plan translates the research and subsequent architectural discussions into development objectives.
- Existing research should be reused rather than unnecessarily repeated; new investigation should ride on the archaeology workspace's existing indexes, source trees and forensics workflow (see the Note above).
- Unverified assumptions must remain distinguishable from confirmed findings.
- If a proposed design conflicts with actual source behavior, the implementation and verified research take precedence.
- Both documents may be updated as new discoveries are made.

**Neither document is a permanent specification. Actual source-code behavior and implementation results take precedence over initial planning assumptions.**

---

## 1. Project Overview

Minecraft World Toolkit is an independent desktop application designed for exploring, analyzing, editing and controlling historical Minecraft worlds.

The project focuses on Minecraft versions released before the official 1.0 release, covering multiple generations of Minecraft's world representation, storage formats, terrain generation and runtime architecture.

Rather than implementing a new Minecraft game engine, the project aims to build a unified toolkit around the original Minecraft runtime and world data.

The toolkit will provide two primary operating modes:

- **Standalone Mode:** Operates directly on world files or invokes the original Minecraft JAR for offline operations.
- **Agent Mode:** Connects to a running Minecraft instance through a Java Agent, enabling runtime inspection and control.

Both modes should share a common World Data Model and Version Adapter architecture.

### 1.1 Project Goals

- Provide a unified interface for working with historical Minecraft worlds.
- Support multiple Minecraft generations without assuming identical internal implementations.
- Integrate existing independent Minecraft research and utility tools.
- Enable runtime interaction with Minecraft through Java Agent instrumentation.
- Provide a 3D World Explorer for visualization and editing.
- Expose a stable API for external applications and AI agents.
- Remain independent of any particular Minecraft launcher.

### 1.2 Non-Goals (Initial Scope)

The following are not initial development priorities:

- Replacing Minecraft with a new game engine.
- Supporting modern Minecraft versions as a primary target.
- Reimplementing every historical terrain generation algorithm.
- Building a complete replacement for WorldEdit or Axiom.
- Developing a sophisticated AI terrain-generation Skill system.
- Replacing Attic Corner Launcher or becoming a general-purpose Minecraft launcher.
- Supporting arbitrary Minecraft modifications without version-specific investigation.

These areas may be reconsidered if later research establishes a practical reason to include them.

---

## 2. Target Minecraft Versions

The initial compatibility scope covers the following historical generations:

| Generation | Initial Scope |
|---|---|
| Classic | World inspection and supported runtime interaction |
| Indev | Finite world storage, editing and exploration |
| Infdev | Transition toward chunk-based and expanding worlds |
| Alpha | Chunk-based world data and runtime interaction |
| Beta | Chunk, entity and world data operations |

Exact supported version numbers must be established through source-code investigation and compatibility testing.

**Coverage scope (user reaffirmed):** the tool covers **original builds and high-fidelity reconstruction builds** (launcher-provided reconstructions of lost versions are first-class coverage targets, not a research-only side path). Registry entries must label each build's tri-state (original / high-fidelity / no jar). High-fidelity builds carry no behavioral guarantee of matching the original, so their hook fingerprint tables are pinned per-build independently; era/feature conclusions still rest on original builds plus index notes.

The project must not assume that all versions within one generation share the same world format or runtime architecture.

Each supported version should have an explicit compatibility profile.

### 2.1 Version Compatibility Registry

The registry should describe:

- Minecraft version identification.
- Main class and runtime entry points.
- World and chunk storage format.
- World generation capabilities.
- Entity and player access mechanisms.
- Lighting capabilities.
- Available runtime hooks.
- Supported data operations.
- Known limitations and unsupported features.

A version should be marked as supported only when its relevant operations have been verified.

First registry entry: **infdev 20100327** — runtime-agent observation operations verified (hook fingerprints, storage layout `saves/<world>/<base36-x>/<base36-z>` loose `.dat` + `level.dat`, save semantics, lighting trust semantics); write operations now also verified (setBlockWithNotify placement with render notify, explicit saveWorld, re-enter read-back, failure-path semantics — see Phase 1 case file). Metadata/entity writes remain unverified.

---

## 3. Architecture Overview

The initial architecture consists of six major layers.

### 3.1 Desktop Application Layer

**Proposed technologies:**

- Vue 3
- TypeScript
- Tauri (preferred desktop host)
- Optional Electron compatibility

Responsibilities:

- Application UI.
- World Explorer interface.
- Version and instance selection.
- Toolkit configuration.
- Operation management.
- Visualization and interaction.
- Communication with Java Core.

The application UI should remain independent of the selected desktop container.

The UI should follow a mature desktop-editor layout rather than a conventional administration dashboard.

### 3.2 UI Foundation and Template Strategy

**Initial proposal: shadcn-vue + custom desktop workspace.**

The project should reuse an established Vue component system and mature layout conventions to avoid unnecessary UI design from scratch.

Proposed references:

| Reference | Intended Use |
|---|---|
| shadcn-vue | Base component system and interaction patterns |
| shadcn-vue-admin | Sidebar, navigation, command palette and general application layout |
| Blender | 3D viewport, object hierarchy, inspector and editor workspace |
| VS Code | Explorer, tabs, command palette, logs and tool panels |
| Unity Editor | Scene hierarchy, Inspector and editing workflow |
| Tauri Vue templates | Desktop application structure and host integration |

These are design and implementation references, not mandatory dependencies in their entirety.

The project should not directly inherit an entire Admin Dashboard's business structure.

#### UI Design Principles

- Reuse mature components instead of inventing basic UI controls.
- Keep the 3D viewport as the primary workspace.
- Use familiar desktop-editor interaction patterns.
- Support resizable and collapsible panels.
- Separate application navigation from world-editing tools.
- Keep UI components independent of Java Core implementation details.
- Avoid introducing complex custom visual systems before actual interaction requirements are established.

#### Initial Main Window Layout

The initial layout should follow a Blender / VS Code hybrid structure:

| Area | Responsibility |
|---|---|
| Top Bar | File, Edit, View, Tools, Help, execution mode and common actions |
| Left Panel | World Explorer, object hierarchy and analysis layers |
| Center Viewport | Three-dimensional world visualization and editing |
| Right Panel | Inspector and selected object properties |
| Bottom Panel | Console, logs, problems and operation progress |
| Status Bar | Coordinates, connection status, current mode and application state |

The panel layout should be adjustable and collapsible.

#### Initial Workspace Organization

The first version may provide three major workspaces:

1. **World Explorer**
   - World browsing.
   - Chunk and block inspection.
   - Entity and player visualization.
   - Basic editing operations.

2. **World Analysis**
   - Slime Chunk Mapping.
   - Monolith Mapping.
   - Historical structure detection.
   - Terrain analysis overlays.

3. **Runtime**
   - Agent connection status.
   - Minecraft process information.
   - Player and Entity inspection.
   - Runtime operation controls.

These workspaces should share the same application shell and, where appropriate, the same 3D viewport.

#### UI Prototype Stage

Before implementing the full Java Core integration, create a static UI prototype.

Tasks:

- [x] Establish the Vue 3 project structure.
- [x] Integrate the selected component library.
- [x] Implement the main application shell.
- [x] Implement resizable side panels. (collapse/resize verified; physical pointer drag pending manual confirmation)
- [x] Implement the 3D viewport placeholder.
- [x] Implement Explorer and Inspector placeholders.
- [x] Implement the bottom Console panel.
- [x] Establish theme and typography conventions.
- [x] Verify the layout inside Tauri.
- ~~Evaluate Electron compatibility.~~ **CANCELLED** — shell decided: Tauri only (see §11 "Desktop shell").

The prototype should validate the application layout and interaction model without requiring real Minecraft data.

The final UI structure may change after actual workflow testing.

### 3.3 Java Core

The Java Core is responsible for Minecraft-specific operations.

Responsibilities:

- Java Runtime discovery and bootstrap.
- Minecraft JAR and classpath management.
- Java Agent packaging and lifecycle.
- Bytecode transformation.
- Runtime discovery.
- Version Adapter execution.
- World and Chunk data access.
- Offline Generator execution.
- Storage adapters.
- Runtime communication.

The Java Core should operate independently from the desktop UI and should not require a particular launcher.

### 3.4 World Data Model

The World Data Model provides a unified representation of Minecraft world data.

Proposed components:

- World
- Dimension (only where applicable)
- Region / Chunk
- Block
- Entity
- Player
- Environment
- Lighting
- World Metadata

The model must support differences between historical versions.

It should not force versions without a particular feature to expose artificial equivalents.

For example:

- A version without per-block lighting should not be represented as having zero-valued lighting data.
- A finite Indev world should not be forced into a modern infinite-world representation.
- Missing chunk data must not automatically be interpreted as a request to generate new terrain.

### 3.5 Rendering Layer

**Initial proposal: Three.js + WebGL2.**

Responsibilities:

- 3D world visualization.
- Chunk mesh construction and rendering.
- Camera controls.
- Block selection.
- Entity visualization.
- Visualization overlays.
- Editing interaction.

The renderer is a presentation layer, not the authoritative Minecraft simulation engine.

Minecraft's original runtime remains responsible for gameplay simulation in Agent Mode.

In Standalone Mode, the renderer displays stored world data without implicitly running Minecraft entity AI or world simulation.

The rendering implementation may be revised after performance and integration tests.

### 3.6 External Integration Layer

Proposed interfaces:

- Launcher Provider API
- Agent Bridge Protocol
- World API
- MCP Server

These interfaces should be independently versioned where appropriate.

External AI agents should interact through stable World API operations rather than directly manipulating internal Java objects.

---

## 4. Core Development Modules

### 4.1 Version Registry and Adapters

**Priority: Foundational**

Implement a version-aware compatibility system.

Tasks:

- [ ] Define version identification.
- [ ] Define version capability descriptions.
- [ ] Define Version Adapter interfaces.
- [ ] Investigate historical Minecraft class structures.
- [ ] Investigate world storage differences.
- [ ] Document verified version-specific limitations.
- [ ] Establish compatibility tests.

The adapter architecture must be based on actual source investigation rather than assumptions derived from modern Minecraft.

### 4.2 World Storage Engine

**Priority: High**

Provide direct access to historical Minecraft world data.

Tasks:

- [ ] Identify supported world storage formats.
- [ ] Implement format-specific readers.
- [ ] Implement format-specific writers.
- [ ] Support world metadata.
- [ ] Support block data.
- [ ] Support entity data where available.
- [ ] Implement safe write operations.
- [ ] Provide backup and recovery mechanisms.
- [ ] Validate data integrity after modifications.

Storage adapters should be version-specific when formats differ substantially.

### 4.3 Chunk and World Data Management

**Priority: High**

Provide a unified interface for loading and modifying world data.

Proposed chunk states:

- ABSENT
- LOADING
- CLEAN
- DIRTY
- SAVING
- EVICTED

Requirements:

- [ ] Lazy loading where appropriate.
- [ ] Dirty data tracking.
- [ ] Safe saving and eviction.
- [ ] Distinguish missing data from generated terrain.
- [ ] Support finite-world data layouts.
- [ ] Support chunk-based world layouts.
- [ ] Avoid unintended terrain generation during inspection.
- [ ] Preserve version-specific data.

Finite worlds may use a simpler in-memory representation if actual size and data layout permit it.

### 4.4 Standalone Generator

**Priority: Medium**

Invoke the original Minecraft implementation to generate worlds offline.

The project should reuse original generation logic rather than independently reimplementing historical terrain generation algorithms.

Tasks:

- [ ] Implement Java Runtime Bootstrap.
- [ ] Resolve Minecraft JAR and dependencies.
- [ ] Construct the required classpath.
- [ ] Build version-specific generation profiles.
- [ ] Execute generation in a controlled environment.
- [ ] Capture output and errors.
- [ ] Verify generated world compatibility.
- [ ] Prevent concurrent writes with a running Minecraft instance.

Standalone Generator and Agent Mode should share lower-level Java Runtime infrastructure, but use different execution profiles.

- Headless Profile: Offline generation.
- Client Profile: Minecraft runtime with Java Agent injection.

Advanced terrain-generation Skills are explicitly outside the initial scope.

**Design verdicts (2026-11-24, headless discussion batch):**

- Unified route = **client-jar direct invocation for all three eras** (Indev: `createLevel`/`initWorldGenSeed` on Level `a.a.f`; Infdev: fake session + touch-to-generate exploiting the load-path coupling; Beta: World `fd` constructor + chunk provider). The dedicated-server-jar detour is **rejected**: Beta client jars contain no server classes (b1.7.3 full dump: 0 hits) because singleplayer generation already lives client-side; borrowing server jars would add a dual-artifact matrix, build-mismatch risk (e.g. b1.5_02 is server-only) and coverage gaps for zero gain.
- Headlessness evidence: 0327 Level — 0 back-refs to the Minecraft client class; its only 3 `net.minecraft.client` refs are a pure-IO stream helper on the load/save path; `<clinit>` is a float light table; Level constructs its own observer impl (`a.a.a.c`), so render callbacks no-op on an empty observer list headless. b1.7.3 World (`fd`, 8040 disasm lines) — 0 client refs, 0 LWJGL/AWT. Dependency direction is one-way (`client → World`, never `World → client`); the observer interface is the inversion seam.
- Per-version gate = **runtime smoke test** (invoke the gen entry in a headless JVM; NoClassDefFoundError/UnsatisfiedLinkError = fail), not javap closure crawling; javap stays as post-failure forensics only.
- Fidelity trap on the ledger: 2010-era terrain noise depends on `Math.sin` float behavior which **varies across JVM versions** — "same seed, same world" requires pinning the JVM.
- F1 compiler new facet = **generation-entry anchor columns** (`genSeedMethod`/`createLevel`/`chunkProviderClass`) added to the existing per-version fingerprint table, same artifact, same forensics pass. Classic-era AWT ancestry (`MinecraftApplet extends Applet`) is a separate verdict when that line opens.

### 4.5 Java Agent and Runtime Bridge

**Priority: High**

Provide runtime interaction with Minecraft.

Initial injection strategy:

**Java Instrumentation `premain()`**

Attach-based injection is not part of the initial implementation plan.

Tasks:

- [ ] Build the Java Agent bootstrap.
- [ ] Register class transformers before Minecraft startup.
- [ ] Identify relevant Minecraft classes.
- [ ] Implement runtime discovery.
- [ ] Implement version-specific hooks.
- [ ] Establish Agent Bridge communication.
- [ ] Implement runtime lifecycle management.
- [ ] Report unsupported hooks explicitly.
- [ ] Verify transformed bytecode.

Instrumentation should use strict matching criteria:

- Class fingerprints.
- Method names and complete descriptors where available.
- Access flags.
- Instruction patterns.
- Expected match counts.
- Bytecode verification.

The system should prefer reporting an unsupported hook over applying an uncertain transformation.

Minecraft classes should generally be discovered as Minecraft loads them. The Agent should avoid unnecessarily forcing their loading during `premain()`.

**Phase 0 status:** the observation half of this module is built and live-verified (`java/agent/`: premain, fingerprint table, two-pass weaving, handle-①, tick drain, logs).

**Phase 1 status:** the write side is live-verified end-to-end — "first brick" reflection path (`FirstBrick.java`: setBlockWithNotify → explicit saveWorld → re-enter read-back → UNSUPPORTED failure semantics), zero new bytecode injection, full evidence in the Phase 1 case file. The external submit channel is now ALSO live-verified (file-queue v1: place/dig/getblock/save, dig+place persistence across re-entry — see Command-Channel case file). **Remaining-list updated 2026-11-14:** metadata/entity writes (setmeta batch), settime/setspawn/tp (tp/setw batches), batch writes (fill/replace batches) and the HUD observation hook (hud-overlay batch, EXIT mode) are now ALL live-verified — 33 ops total, see Command-Channel case file §18-23. What genuinely remains: the deeper hook layer (`getChunkFromChunkCoords`) — now carrying a hard constraint from the [0327 coverage audit](./docs/research/audit-0327-coverage.md): `getblocks`-style reads go through the provider and **in-place-generate whole unloaded chunks** (1729 vs 639 miss-count gap, Phase 0 lesson 5), so any read-only chunk export must gate on `chunkExists`/disk-direct and must not implicitly generate terrain (§3.4/§4.3 requirement). Desktop-shell command panel remains (workbench-model T1).

### 4.6 Player Controller

**Priority: Medium**

Integrate existing Player-related research and tools.

Potential operations:

- [ ] Locate player instance.
- [ ] Read player position.
- [ ] Read rotation and orientation.
- [ ] Modify player position.
- [ ] Modify movement-related state.
- [ ] Expose player status where supported.

Existing Position-Hack functionality should be investigated for integration.

The implementation should distinguish between direct runtime manipulation and ordinary game-controlled movement.

### 4.7 Entity Controller

**Priority: Medium**

Integrate existing Entity-related research.

Potential operations:

- [ ] Enumerate entities.
- [ ] Identify entity types.
- [ ] Read entity positions.
- [ ] Read entity bounding boxes.
- [ ] Modify entity state where safe.
- [ ] Support entity visualization.
- [ ] Track entity lifecycle events.

Existing Entity-Hack functionality should be evaluated as a starting point.

Entity simulation remains the responsibility of the Minecraft runtime in Agent Mode.

The 3D renderer should not independently reproduce Minecraft AI or physics.

### 4.8 World Analyzer and Structure Locator

**Priority: Medium**

Integrate existing analytical tools into the unified world coordinate system.

Potential capabilities:

- [ ] Slime Chunk Mapping.
- [ ] Infdev Pyramid Position Mapping.
- [ ] Stronghold Locator, subject to repository and version investigation.
- [ ] Monolith Mapping / Finder.
- [ ] Additional historical terrain analysis.

Existing independent repositories should be reused where practical instead of duplicating their established algorithms.

Monolith Mapping is an existing capability and should be treated as an integration task, not a new feature to develop from scratch.

### 4.9 3D World Explorer

**Priority: High for the application experience**

Provide a common visualization interface.

Initial features:

- [ ] World overview.
- [ ] Chunk visualization.
- [ ] Block inspection.
- [ ] Camera navigation.
- [ ] Entity visualization.
- [ ] Coordinate display.
- [ ] Selection and highlighting.
- [ ] Basic editing interaction.
- [ ] Multiple analytical overlays.

Potential visualization layers:

- Terrain.
- Slime Chunks.
- Monoliths.
- Brick Pyramids.
- Strongholds.
- Live Entities.
- Player Position.
- Other version-specific analysis results.

The rendering layer should use a common coordinate system while respecting version-specific world dimensions and data availability.

Lighting should be capability-driven rather than assumed to exist uniformly across historical versions.

**Design verdicts (2026-11-24, Three.js/MCEdit reference batch):**

- Era split: pre-Infdev worlds are **finite** (Indev fixed-size maps) — full load + full render is legitimate there; the streaming model below applies from Infdev onward.
- Two interaction modes, not one: **Live mode** — the game owns chunk streaming, so the view follows the *player*, not a free camera; distant editing = teleport the player (the player is the searchlight), unloaded chunks render grayed/read-only with click-to-focus = tp. **Offline mode** — camera-centric spiral streaming load (`iterateChunks`-style, view-distance threshold triggers swap), two independent pools (data chunk cap + VRAM/mesh cap, evict farthest first), edit session in a **CoW overlay** with explicit commit; only dirty chunks write back, level.dat last.
- Two-layer dirty separation (MCEdit-proven): data-dirty (drives save) vs render-invalid (drives mesh rebuild per layer), decoupled; box edits invalidate `expand(1)` neighbors; mesh rebuild runs on a per-frame budget (Web Worker + frame-time quota).
- Viewing authority splits from editing authority: global view = **per-chunk summary layer** (heightmap + dominant-color 2D overview, offline-generated from the storage readers — no new agent forensics), detail = voxel mesh near camera. Global-visible + local-detailed + distant-editable all hold without loading everything.
- Live feedback: optimistic local apply of op receipts (diff version-stamped on the envelope id), periodic region-checksum correction; game-originated changes (mob moves, block updates) need a **change-journal subscription surface** — the single biggest new T2 forensics item (blockUpdate hook → outbox append stream).
- Lighting: render from the real SkyLight/BlockLight nibbles on disk (G2 invariant), surpassing MCEdit's heightmap approximation.
- MCEdit reference ranking: ①load/dirty/save architecture ②2D overview interaction ③tool→op mapping table (box-select/brush/fill-replace/schematic clipboard ≈ our getblocks/fill/replace/clone faces). Not reusable: its format loaders (master has no Indev scattered-file support and asserts Anvil) — early-era loaders stay self-built; not reusable: display-list renderer, albow UI.

### 4.10 MCP and External API

**Priority: Medium / Later Phase**

Expose selected Toolkit operations to external applications and AI agents.

Potential operations:

- Inspect world metadata.
- List and inspect chunks.
- Read block data.
- Query entities.
- Locate structures.
- Modify selected world data.
- Control supported runtime state.
- Retrieve operation progress.

The MCP Server should call the same World API used by the desktop interface.

MCP must not become a separate implementation of world manipulation logic.

Advanced AI Skills, including procedural terrain planning, road design and architectural planning, are deferred.

---

### 4.11 Cross-Version Structure Transfer (versioned schematic + remap)

**Design verdicts (2026-11-24, schematic drift batch).** MCEdit-style raw `Blocks[]/Data[]` schematics carry **no version field** and break on downward import (new→old) with silent unmatched blocks. Our schematics must be **versioned artifacts** (source fingerprint id embedded), and cross-version import goes through a remap layer, never raw writes.

Drift has three layers:
1. **ID-table drift** (adds/removals/merges) — hard case on file: b1.2 "dye + new 16-color wool" merged separate color IDs into `35+data`; imports across that line change block identity.
2. **Data-value semantics drift** (id survives, meaning changes: stair/torch orientation, log-axis encoding) — subtler; first version warns via a known-drift blacklist, per-property translation rules accrue incrementally.
3. **World-parameter drift** (height 64→128 clipping; entity/TileEntity type names absent in target era).

Mechanism: **name-join translation** — source table `id→canonical name` joined to target table `name→id+data`, both sides derived from the existing per-version fingerprint block tables (F1/P3 assets; zero new forensics). Unmappable entries follow a tri-state policy (default `error` listing all misses; optional `substitute` with declared fallback id; `drop`), and every import emits a **remap report** — never silent.

Ledger consequence: the 21 desc-drift items upgrade from hygiene debt to **dependency debt** (they are exactly the name-join key holes); a block-table canonical-name cleanup batch is now a prerequisite for this layer. Relation to channel ledger §6.1: that section ruled id+data **forward** portability of the wire format; this section covers **bidirectional** world-data transfer.

---

## 5. Attic Corner Launcher Integration

Attic Corner Launcher is an optional Launcher Provider, not a mandatory dependency.

The Toolkit must remain independently usable.

### 5.1 Integration Goals

- [ ] Support launching Toolkit from Attic.
- [ ] Support both Electron and Tauri hosts.
- [ ] Define a unified Launch Request.
- [ ] Define Toolkit process lifecycle handling.
- [ ] Define local communication protocol.
- [ ] Support Agent Mode requests.
- [ ] Support opening a selected world or instance.
- [ ] Allow Toolkit to request supported launcher operations.

### 5.2 Dual-Host Integration

Electron and Tauri should use separate host adapters while sharing the same integration contract.

Electron may use its Node.js environment.

Tauri may use Rust to launch and supervise the Toolkit process.

Both should produce equivalent launch requests and session behavior.

### 5.3 Launcher Provider API

The Toolkit should define a provider capability contract.

Potential capabilities:

- Discover Minecraft instances.
- Resolve Java Runtime.
- Launch Minecraft.
- Inject Java Agent.
- Observe game process.
- Retrieve instance metadata.

Attic may implement these capabilities according to its existing architecture.

If a capability is unavailable, Toolkit should use another provider or request user-supplied launch configuration where appropriate.

### 5.4 Avoid Duplicating Launcher Responsibilities

The Toolkit should not gradually become a second full Minecraft launcher.

Shared Java Runtime Bootstrap functionality may be reused by Standalone Generator and Direct Java Provider, but their execution profiles must remain separate.

Attic-specific functionality must remain behind the Launcher Provider interface.

---

## 6. Existing Project Integration

Existing repositories and tools should be investigated before implementing equivalent functionality.

Initial integration candidates:

| Existing Project | Planned Integration |
|---|---|
| Position-Hack | Player Controller / Runtime Discovery |
| Entity-Hack | Entity Controller |
| Slime-Chunk-Mapping | Chunk Analyzer |
| Infdev-Pyramid-Position-Mapping | Structure Locator |
| minecraft-monolith-finder | Terrain Analyzer |
| minecraft-stronghold-finder | Structure Locator, pending investigation |

Integration does not necessarily mean copying all source code into the Toolkit repository.

Possible approaches:

- Shared libraries.
- Adapter implementations.
- Independent modules.
- Reimplemented interfaces where the original architecture cannot be reused cleanly.

The final approach should be determined after repository and dependency investigation.

---

## 7. Data Ownership and Concurrency

A strict data ownership model is required.

### 7.1 Standalone Mode

Toolkit Storage Engine is the authoritative writer.

Minecraft must not concurrently modify the same world.

### 7.2 Agent Mode

The running Minecraft process is the authoritative runtime state owner.

Toolkit communicates through the Agent Bridge.

The Toolkit should not directly write the same world files while Minecraft is running.

Per Phase 0 finding G1: the game cannot be relied on to persist agent mutations — Agent Mode must explicitly invoke `saveWorld` through handle-① (queued to the tick boundary) after committed changes. **Verified in Phase 1 first-brick**: explicit saveWorld on the tick boundary persisted the placement and survived re-entry.

Kill-race discipline (Phase 1 lesson): never force-kill the game process while the player is still in-world — confirm the user is back at the title screen first, or the kill×save race can intermittently corrupt level/chunk NBT.

### 7.3 Large Operations

Bulk modifications should support:

- [ ] Batching.
- [ ] Progress reporting.
- [ ] Cancellation.
- [ ] Frame or tick budget limits where applicable.
- [ ] Error reporting.
- [ ] Undo / rollback where feasible.

Operations affecting the running game should avoid blocking Minecraft's main thread for excessive periods.

### 7.4 World-Occupancy Lock, version-tiered (2026-11-24 verdict)

`session.lock` is itself a version-gated surface: introduced **Alpha v1.0.13**; absent 0327→a1.0.12. Verified on our own live lines (natural experiment across the boundary): a1.0.3 jar 0 string hits; a1.2.0 2 hits (class `cu`); b1.7.3 2 hits (class `fm`). Format: 8-byte BE int64 open-timestamp; semantics = **last opener wins + monitor-and-abort** (unlike typical locks).

- **Tier L1 (≥ a1.0.13)**: the offline layer may *read* session.lock as an occupancy hint (fresh ≈ recently opened; cannot prove liveness — the value is static during a session). **Red line: the offline layer never writes session.lock** — under last-opener-wins that steals the lock from a running game and makes the game abort its own world (MCEdit's hostile lock-grab model, explicitly rejected).
- **Tier L0 (0327/Infdev/a1.0.3–a1.0.12)**: the game has no lock concept; file-level probing yields nothing. Occupancy verdict = agent channel liveness (authoritative), else launcher process table / user confirmation. Our live lines a1.0.3, 0624, 0327 all sit in L0.
- Optional L0 forward-compat courtesy: the agent may stamp a session.lock (spec format above) — inert to the contemporary game, a valid warning for the offline layer and for future-version opens.
- General rule: the agent holds the authoritative lock; the offline layer queries it before any write (equivalent of checkSessionLock), plus write-time backup discipline.

---

## 8. Development Phases

The following phases represent an initial dependency-oriented roadmap, not a fixed release schedule.

### Phase 0 — Research Consolidation and Feasibility

- [x] Review the existing preliminary source-code research.
- [x] Map existing research findings to proposed modules.
- [x] Identify confirmed facts and unresolved assumptions.
- [x] Inspect existing repositories.
- [x] Investigate target Minecraft versions.
- [x] Document world storage formats.
- [x] Identify important runtime classes.
- [x] Test Java Agent instrumentation.
- [ ] Evaluate Three.js rendering integration.
- [ ] Evaluate the selected UI component system.
- [x] Establish initial capability matrix. (first entry: infdev 20100327)
- [x] Identify major compatibility blockers.

**Exit criteria:** A technically verified architecture for at least one representative historical version, with major UI and integration assumptions evaluated.

**Status: MET for the runtime/agent half** (infdev 20100327 vertical slice, full-chain live run 2026-11-12, see case file). The UI evaluation items (Three.js, component system) are deferred to the Phase 1 static prototype, where they will actually be exercised.

#### Phase 0 verified findings (design constraints for all later phases)

1. **Agent chain works on shipped runtimes.** premain + ASM strict-fingerprint weaving, five hooks, handle-① live-World capture, tick drain queue and log evidence chain all verified end-to-end on the Attic-launched infdev 20100327 client (including its legacyfix javaagent), with clean exit and no behavioral damage.
2. **Old verifier constraint (class major=49).** Passing an uninitialized `this` as an INVOKESTATIC argument inside a constructor throws VerifyError, and the Applet launcher swallows it as a "clean exit". Instrumentation of pre-Alpha versions must follow the two-part handle pattern (constructor ENTRY captures reference-slot args only; live object captured from a guaranteed early method call such as the constructor-tail `saveWorld(false)`).
3. **G1 — no in-session autosave to rely on.** Vanilla 0327 bytecode autosaves every 200 world-ticks, but the shipped runtime's legacyfix `AutoSavePatch` rewrites that interval to (by default) 5 minutes — accepted as a known cost of mounting legacyfix as an additional javaagent, not pursued further. **Agent Mode must explicitly invoke `saveWorld` through handle-① after mutations; "quit-to-title" is not a save guarantee either.**
4. **G2 — lighting data is trusted from disk.** `readChunkNBTData` loads SkyLight/BlockLight/HeightMap as-is; `generateHeightMap` runs only when the data is missing/invalid. Verified invariant `lightRecalc == chunkMiss` (recalc only accompanies newly generated chunks). World-writing components must therefore produce valid light/height data alongside blocks, or deliberately trigger recalc.
5. **Hook-layer coverage limit.** Disk chunk count exceeded the `ChunkProviderLoadOrGenerate.loadChunk` miss count (1729 vs 639), proving generation/loading paths bypass that layer. Chunk-level interception in Phase 1+ must hook the `World.getChunkFromChunkCoords` layer for complete accounting.
6. **Attic integration path settled.** Attic exposes no CLI; the harness `require`s its `@attic/runtime` CJS dist, uses `dryRunLaunch` for the LaunchConfig and spawns the JVM itself with `-javaagent` injected — zero changes to the Attic repository, SHA1-gated jar.
7. **Version mapping drift is real.** Obfuscation names from adjacent versions (e.g. 0325 maps) are invalid for 0327; every version requires fresh javap fingerprinting before any hook claim.

### Phase 1 — Foundation and UI Prototype

**Write-side takeover pre-laid and verified (2026-11-13):** the "first brick" closed loop — place via setBlockWithNotify on the tick boundary → explicit `saveWorld` → re-enter read-back → failure-path semantics — is live-verified on infdev 20100327 (see Phase 1 case file). The external submit channel (file-queue v1, place/dig/getblock/save, persistence verified) is live-verified the same day (see Command-Channel case file). The checklist below covers the remaining foundation/UI scope.

- [ ] Create the Toolkit repository.
- [ ] Establish project structure.
- [ ] Implement Version Registry.
- [ ] Define World Data Model.
- [ ] Define Java Core communication.
- [ ] Implement Java Runtime Bootstrap.
- [x] Establish desktop UI foundation.
- [x] Integrate shadcn-vue or the selected component system.
- [x] Implement the main application shell.
- [x] Implement Explorer, Inspector and Console panels.
- [x] Implement the 3D viewport placeholder.
- [x] Verify Tauri desktop behavior.
- ~~[ ] Evaluate Electron compatibility.~~ **CANCELLED** (shell decided: Tauri only).
- [ ] Define error and logging conventions.

**Exit criteria:** Desktop application can communicate with Java Core, identify a supported Minecraft version and provide a usable static workspace prototype.

### Phase 2 — Standalone World Access

**First slice landed (2026-11-14):** `java/storage` read-only chunk exporter (NbtReader + ChunkExport CLI, pure JDK8, zero game contact) live-verified against the static World2 save — 10/10 assertions green incl. Furnace TE/items matching the te-1 live-run ledger, `present:false` for absent chunks and a 2813-file SHA1 zero-write guarantee (see [chunk-export spec](./.trae/specs/chunk-export/spec.md) and [reconcile](./integrations/attic/out/chunk-export-1/reconcile.md)). Bytecode-corrected layout facts: flat 16×16×128 chunk, Blocks idx = `x<<11|z<<7|y` (y innermost), nibble even=low/odd=high. Remaining Phase 2 scope: writers/dirty tracking/safe save (unplanned so far — Agent Mode covers live writes), multi-chunk iteration, metadata surface.

- [ ] Implement initial storage adapter. ← **first read-only adapter landed (java/storage, 2026-11-14)**
- [ ] Load world metadata.
- [x] Read blocks and chunks. (chunk-export batch, static-save verified)
- [ ] Implement dirty tracking.
- [ ] Implement safe save operations.
- [ ] Verify data preservation.
- [ ] Display basic world information.

**Exit criteria:** A supported historical world can be opened, inspected and safely saved.

### Phase 3 — 3D World Explorer

- [ ] Integrate Three.js.
- [ ] Implement world coordinate system.
- [ ] Implement Chunk Mesh Builder.
- [ ] Implement camera navigation.
- [ ] Implement block selection.
- [ ] Implement basic visualization.
- [ ] Add analytical overlays.
- [ ] Connect the viewport to Explorer and Inspector.
- [ ] Validate rendering performance.

**Exit criteria:** A supported world can be explored in 3D through the desktop application.

### Phase 4 — Runtime Agent

Foundation partly pre-laid by Phase 0 (agent observation chain live-verified on infdev 20100327; see §4.5 status).

- [ ] Implement Java Agent.
- [ ] Implement strict class and method matching.
- [ ] Implement runtime discovery.
- [ ] Implement Agent Bridge.
- [ ] Implement initial Player Controller.
- [ ] Implement initial Entity Controller.
- [ ] Validate runtime synchronization.

**Exit criteria:** Toolkit can safely inspect a running supported Minecraft instance.

### Phase 5 — Generator and Analysis Integration

- [ ] Implement Headless Generator Profile.
- [ ] Verify original generation behavior.
- [ ] Integrate existing analysis tools.
- [ ] Add additional version-specific adapters.
- [ ] Implement common analysis visualization.

**Exit criteria:** Standalone generation and selected historical analysis tools work through the unified interface.

### Phase 6 — Launcher Integration

- [ ] Define Launcher Provider API.
- [ ] Implement Attic Provider.
- [ ] Implement Electron host adapter.
- [ ] Implement Tauri host adapter.
- [ ] Establish unified launch requests.
- [ ] Establish local session communication.
- [ ] Test both desktop containers.

**Exit criteria:** Both Attic desktop variants can launch and communicate with Toolkit.

### Phase 7 — MCP and External Integration

- [ ] Define stable World API operations.
- [ ] Implement MCP Server.
- [ ] Expose read-only operations.
- [ ] Add controlled modification operations.
- [ ] Add progress and error reporting.
- [ ] Validate external agent workflows.

**Exit criteria:** External clients can operate the Toolkit through the documented API.

---

## 9. Initial Repository Structure

Proposed structure; subject to revision after implementation prototypes.

```text
minecraft-world-toolkit/
├── apps/
│   ├── desktop/
│   │   ├── src/
│   │   └── ...
│   └── ...
│
├── packages/
│   ├── ui/
│   ├── world-model/
│   ├── core-spec/
│   ├── api-client/
│   └── ...
│
├── java/
│   ├── core/
│   ├── agent/
│   ├── adapters/
│   ├── storage/
│   └── generator/
│
├── integrations/
│   ├── attic/
│   ├── mcp/
│   └── ...
│
├── docs/
│   ├── architecture/
│   ├── compatibility/
│   ├── research/
│   └── ui/
│
└── README.md
```

This is an initial organizational proposal. The final repository structure should follow actual module dependencies and build-system requirements.

---

## 10. Engineering Principles

The following principles should guide implementation.

1. **Source-Code First:** Historical Minecraft behavior must be verified through source investigation, bytecode inspection or reproducible tests.
2. **Version-Aware Design:** Do not assume modern Minecraft architecture applies to historical versions.
3. **Original Runtime Preservation:** Reuse original Minecraft generation and simulation where practical.
4. **Strict Instrumentation:** Avoid uncertain bytecode transformations.
5. **Independent Operation:** Toolkit must not depend on Attic.
6. **Shared Contracts:** Standalone, Agent, UI and MCP should use common data and operation contracts.
7. **Explicit Capability Detection:** Unsupported features must be represented explicitly.
8. **Safe Data Ownership:** Avoid concurrent writes to active worlds.
9. **Incremental Compatibility:** Add verified versions progressively.
10. **No Premature Abstraction:** Architecture may evolve when actual source investigation reveals a better model.
11. **Template-Based UI Development:** Reuse mature UI components and editor layout conventions instead of designing every interface from scratch.
12. **Viewport-Centered Workflow:** Keep the 3D World Viewport central to world exploration and editing.
13. **UI / Core Separation:** UI components should communicate through defined interfaces rather than directly depending on Minecraft internals.
14. **Index-Authoritative Version Pinning:** Version identification and existence claims must go through the Archaeology Workspace indexes (`version-index.md` for client, `server-index.md` for server) as the sole authority — a version number not listed is treated as nonexistent; every jar must match its index row by SHA1 before being used as evidence; jar tri-state (original / high-fidelity reconstruction / no jar) determines evidential weight, and high-fidelity reconstructions must always be labeled as such when cited. Coverage scope = original + high-fidelity (user reaffirmed): high-fidelity builds are formal coverage targets, but the labeling and per-build fingerprint-pinning discipline is never relaxed. High-fidelity source: `nasko222/the-minecraft-recreation-project` (reconstruction of lost/internal client builds, client-only; jars stored per stage branch, `main` holds only `hashes.info` MD5 list, `testing` is the pre-release community area) — match its jars against the index row and label tri-state before use. Notes-column claims must be cited as "index note (maintainer summary)", not as "community record".
15. **Classic Is a Different Shape, Not a Different Name:** The G1 Classic line (`com.mojang.*` readable topology) differs from the 0327 path structurally, not just in obfuscation names — class paths, method presence (`setBlockWithNotify` vs bare equivalents), and semantics all diverge (no metadata plane, no TileEntity, mob construction plane unknown). The Version Registry must model three tiers — method absent / signature differs / semantics differ — not mere name substitution; WorldOps execution likely splits into per-family adapters (G1 vs G2/G3). Cross-family extrapolation (B3 clustering included) is forbidden at the G1/G2 boundary. Classic-line op evidence is scoped by the user to a minimal set: world manipulation (place/dig/fill/getblocks/getinfo) + single-mob spawn (G-key equivalent); the remaining ops map to `UNSUPPORTED(capability-absent)`. Estimate Classic work as a new plane, not a new column.
16. **Capability-Flip Windows Need a Mode Dimension:** Classic 0.24–0.30 is a special-judgment zone (survival introduced ~0.24, removed, then creative/survival as selectable modes later — exact per-build flip must be pinned by item-by-item scan, not memory). Within a flip window the same version has different capability planes per mode; `spawn` availability must therefore hang on the runtime-condition tier of the five-state model, not the version table alone. Also note the G-key path (client-local keypress spawn) and the agent path (direct `new Entity + spawn`) are NOT isomorphic — mode gating on one does not imply gating on the other (cf. 0327 peaceful-difficulty mob kill precedent).

---

## 11. Open Questions and Research-Dependent Items

The following decisions are intentionally unresolved.

| Topic | Current Proposal | Required Investigation |
|---|---|---|
| Renderer | Three.js / WebGL2 | Performance and Tauri integration |
| UI component system | shadcn-vue | **In use** (reka-nova, Tailwind v4, dark-first); reka-ui 2.11 forwardRef pitfall documented in docs/ui/phase1-desktop-shell/notes.md §3 |
| Main UI layout | Blender / VS Code hybrid | Workflow validation |
| Desktop host | Tauri preferred | Host integration and platform behavior |
| Electron support | Optional compatibility | Shared UI and runtime integration |
| Desktop shell | **DECIDED: Tauri only** — single shell, no Attic-style dual-shell | Component base: shadcn-vue template; workspace paradigm: Blender + VS Code (§3.2) |
| Java Core protocol | Local RPC | Process lifecycle and cross-platform behavior |
| World Model | Unified version-aware model | Historical data structure differences |
| Chunk caching | Lazy loading and dirty tracking | Actual storage and memory behavior |
| Agent hooks | Premain + ASM | **Verified on 0327** (strict matching, two-pass, old-verifier rules); per-version drift re-forensics remains |
| World editing | Shared World API | **0327 write path verified** (first-brick: setBlockWithNotify + explicit saveWorld + re-enter read-back); shared World API and broader write coverage pending |
| Generator | Original Minecraft JAR | Headless compatibility per version |
| Lighting | Capability-driven | **0327 answered**: trusted from disk, recalc only on missing/invalid (G2); other versions pending |
| Entity model | Common entity abstraction | Version-specific entity structures |
| Attic integration | Launcher Provider | **Settled**: no CLI; harness requires `@attic/runtime` dist + self-spawn, Attic zero-change |
| MCP | Shared World API | Appropriate operation boundaries |

**All items in this section may be changed after source-code research and prototype validation.**

If research shows that an assumed feature does not exist in a particular version, the compatibility profile should document that limitation rather than forcing an artificial implementation.

---

## 12. Initial Milestone Definition

The first meaningful milestone should not be a complete multi-version toolkit.

Instead, it should demonstrate the entire architectural path on one carefully selected historical Minecraft version:

1. Identify the version.
2. Open an existing world.
3. Read its world and chunk data.
4. Display the world in a 3D viewport.
5. Start the original Minecraft runtime with the Java Agent.
6. Identify the running world and player.
7. Read selected runtime state.
8. Demonstrate a safe, controlled operation.
9. Confirm that the world remains valid after saving.

The UI should be validated through a separate static prototype before the full runtime integration.

This vertical slice will validate the most important architectural assumptions before the project expands to additional versions.

---

## 13. Change Policy

This plan is an initial development reference, not a commitment to implement every listed item.

The following circumstances may justify changing the plan:

- Source-code investigation reveals different runtime behavior.
- Historical world formats differ from initial assumptions.
- Java Agent instrumentation proves unreliable for a particular version.
- A prototype demonstrates that a proposed technology is unsuitable.
- Existing tools already provide a better implementation.
- Integration with Attic requires a different provider contract.
- Performance or memory constraints require a different design.
- UI workflow testing reveals a more suitable layout or component system.
- A feature is determined to be outside the project's actual scope.

Changes should be documented in the relevant architecture, research or UI notes.

**The actual implementation and verified compatibility take precedence over this initial plan.**

---

## 14. Current Status and Decision Queue (updated 2026-11-26, headless window batch T1–T9)

This section supersedes the §11 open-questions table as the live status board. Detailed ledgers live in `docs/` (architecture/, research/, compatibility/); commit history carries per-batch verdicts.

### 14.1 Where the agent is

| Layer | Status |
|---|---|
| Command channel v1 | Live and hardened: file-queue protocol (protocolVersion 1, tmp/inbox/processed/outbox), tick-boundary execution, **48 ops** (place…grow/clear/getbiome + D8 quartet + D10 xp/effect + D11 hunger + D13 gamemode + D14 read-face + T2 sleep), save-policy table, targetGeneration, listops self-surface with shell echo diff-check; guard batch: strict-vs-lenient fingerprint loading, MiniJson boundary assertions, envelope fuzz, KNOWN_OPS↔LISTOPS consistency gate (commit cffbf95) |
| Version coverage | 17 fingerprint JSONs (2 runtime-schema + 15 anchors; b1.8 landed as draft then calibrated against real-jar javap — T8 389371a, b1.8.md B/C/D/E rows proven misattributed = F6 value-drift case #3); **9 versions wired** (0327/0618/0629/a1.1.2_01/a1.2.0/b1.2_02/b1.7.3/b1.8.1/**b1.9-pre2**), **6 live-verified** (…+b1.9-pre2: three live batches closed 2026-11-25/26 — four hooks / 30+12 commands / level.dat roundtrip / health triple-shadow fix sd.a·uo.a·fv.a / TNT no-segment + pig with-segment); first wave b1.5_01/b1.3_01 anchors on file, live promotion pending — weather boundary chain rebuilt (b1.3 absent → b1.5 introduced → beta-wide same-shape getter shuffle o()Z=isRaining/m()Z=isThundering confirmed across dy/ei/rl/sx by NBT ground-truth javap; former "b1.7.3 key-case break" claim retired = F6 drift case #4 → b1.9-pre2 flag-setter convergence), WorldInfo migration boundary corrected to b1.2_02..b1.3_01, effect/xp/hunger surfaces pinned |
| Industrialization | P1/P2/P3/F4/F1×2/F6-eval all closed: F1 compiler covers 113 facets, F5 matrix 627/627 green, F4 verdict = cliff structure (obfuscation dictionaries regenerate per version; 86 effective tables; anchors cannot cross versions → compiler is the only scalable forensics route); 13 cluster-representative anchor drafts pending promotion |
| Desktop shell | T1 command panel implemented and live-run passed (shorthand translator + dual-source polling + kill×save race UI); D5 alias table + D8 ops + getbiome gap-fill landed (40-op mirror, vitest 10/10); T2 (Editor registry + Three.js real render) and T3 (split/drag/palette/persistence) queued per workbench-model.md |
| Launcher integration | Attic sidecar `launch` path verified (game start channel); kill/stop semantics deliberately out of shell v1 |

### 14.2 Decision queue (next steps, ordering = user's call)

| # | Item | Nature |
|---|---|---|
| D1 | ~~F6 retirement execution batch~~ **DONE** (headless window T3 4c198a4: superseded annotations ×11 + 7 open-case writebacks + gap-routing ledger in pilot §14; b1.8 table→JSON transcription; hooks schema unification split out and executed as T6 082bf15 — 5 anchors backfilled, 13/17 now carry hooks) | Offline |
| D2 | Draft promotion first wave: 2-3 cluster representatives per live boot (live harness scripting via Attic sidecar can compress manual-in-loop); **b1.9-pre2 fully promoted** (runtime enablement 7ade240 + live closed); remaining first wave = b1.5_01/b1.3_01 live promotion pending arrival pack | Live |
| D3 | Version-expansion pilot version pick: 0330 (free anchor reuse via F4 implicit borrowing) vs Classic c0.28 cluster (4 versions / 1 anchor) — note: Beta spine first wave already landed offline (5858e7a) | Mixed |
| D4 | T2 kickoff: Editor registry research + chunk export agent batch (read-only hard constraints) + listops v2 capability-metadata batch (T2 prerequisite per workbench-model §6) | Frontend+agent |
| D5 | ~~Shell alias table small batch~~ **DONE** (alias table + clear-trap ruling landed in shorthand.ts; §6.1) | Offline |
| D6 | Follow-up ledger: difficulty BLOCKED new criterion, b1.2.zip missing-6-classes borrow-side list, 21 desc-drift items (upgraded to dependency debt per §4.11), a1.2.6 headless fixture vs real-jar note | Offline |
| D7 | Storage write-side batch — **mcr leg DONE** (T4 a9d5014: NbtWriter.writeRaw + RegionStore.writeChunk, b1.3 single-unit semantics, in-place reuse vs tail-append allocation, >4092B refuse-not-truncate, StorageTest 60/60); remaining legs: level.dat read/write + scattered-file writer + write-gate/backup discipline per §7.4 | Offline |
| D8 | ~~Gating+zero-forensics op batch~~ **DONE both halves** (headless half 61a14e4/cffbf95; live half closed via b1.9-pre2 three-batch live run; weather full semantics landed T1 9b44b67 = WorldInfo flag-setter dual-write, gated wiSetRainM/wiSetThunderM null→old float-only path byte-identical, zero ripple on legacy lines) | Mixed |
| D9 | T2/T3 pre-accounts: change-journal subscription surface (biggest new forensics), chunk-summary export (offline, storage-side, zero forensics), optimistic-update version stamping, block-table canonical-name cleanup (§4.11 prerequisite), headless smoke-test harness (§4.4) | Mixed |
| D10 | **New op pipeline from mining (§6.1 addendum 2026-11-25)**: hunger/effect/xp/gamemode landed in prior batches; **sleep/wake DONE ×2** (T2 163ee30 first pin; **h10 e76055c live-crash reversal**: raw flag write left bedChunkCoordinates=null → EntityPlayer.tick NPE crash W173 — setSleep now calls game API sleepInBedAt/wakeUpPlayer, slots sleepInBedM/wakeUpM/sleepOkF across all five capSleep anchors, fakes model the tick NPE regression line; **173 live re-run 14/14 PASS** incl. 191-tick survival + dawn-skip self-wake + level.dat raining/thundering=1; setchest iz.d private fix live-verified dmg=3 roundtrip; 181/pre2/1501 sleep letters javap-pinned, 181 live round pending); remaining: entitylist type-filter widening | Mixed |

Design verdicts 2026-11-24 recorded in §4.4 (headless unified client-jar route), §4.9 (Three.js dual-mode/two-tier render), §4.11 (versioned schematic + remap), §7.4 (session.lock L0/L1 tiers); evidence dumps under %TEMP%\mcaut\b5\{fx0327,lockprobe}.

Headless window 2026-11-26 (T1–T9, commits 9b44b67→f361539): weather full semantics = WorldInfo flag-setter dual-write gated (T1); sleep op first pin (T2); F6 retirement execution batch + b1.8 table→JSON + real-jar adjudication (T3/T8 — b1.8.md B/C/D/E rows = F6 drift case #3, rv.n/p + nu.a(II) now measured); RegionStore.writeChunk mcr writer leg (T4); hooks schema normalization ×5 anchors (T6); b1.9-pre2 TE container surface promotion — hc=IInventory a/e_/a, acb/fv fields pinned, getfurnace int-type gate added after fv.a boolean shadow proved name-collision escape (T7); README current-state refresh (T9). Final headless run: 33/33 GREEN, StorageTest 60/60, HookSnapshot byte-identical (123 lines).

Live batch 2026-11-26 late (173/W173 TE+sleep+weather smoke → crash → **h10 reversal batch e76055c**): FAIL2 crash = raw sleeping write left bedChunkCoordinates null, gs.am tick NPE (frame-for-frame match); FAIL1 = iz.d=itemDamage private (fake claimed public, masking the break) + no (II)V ctor. Fix: setSleep via sleepInBedAt/wakeUpPlayer API (all five capSleep anchors re-slotted), resolveTe getDeclaredField+setAccessible+atomic-cache+ctor2-null, h9 worldSleepFlagM=m mispin corrected to fd.y()V, bed id 26 pinned, fakes gained tick-NPE regression models. Live re-run 14/14 PASS (gates d/c, 191-tick survival, dawn-skip self-wake, dmg=3 roundtrip, level.dat flags=1). New datum: ~~rainTime/thunderTime are TAG_Long in 173 level.dat~~ **W-1/W-3 翻案作废：tagType=3 即 TAG_Int（旧 check 注释误标 Int=4 诱发连锁误读）——类型化 walker 盘上真值 + 四版 javap 写侧终判全 TAG_Int，无宽度断代（b1.7.3.md §12）。**

### 14.3 Next headless window plan (3.5h, unattended, no game launch)

Priority order; all offline (javap/fakes/docs/storage), stop-and-log on any ambiguity.

1. **W-1 (30m) 181 live-round prep**: write `%TEMP%\mcaut\smoke_h10_181.ps1` (181 letters: sleep on=sz.d via same op, bed 26, rv.k daytime, provider acz gate not exercisable in overworld — keep d/c gates only; setchest ul.d private dmg roundtrip; weather+level.dat leg incl. TAG_Long-aware checker update in check_wx173181.ps1); dry-parse JSON envelopes; no launch. → **DONE a42dc10**（偏差：TAG_Long 本身即 tag 号误读，checker 改 3=Int/4=Long 宽度自适应；181 门形 h10 反汇编复核与 173 字节同形；dry-parse 15/15 未触队列未启动）。
2. **W-2 (60–90m) root1501 fake tree + tests**: b1.5_01 currently JSON-only (no FakeOps/A2Table coverage). Build root1501 fakes from %TEMP%\mcaut\b5 forensics + h10 sleep pins (gh=EntityPlayer, et=World, ii=ItemStack d-private, co=EnumStatus a-e, bed field **a:Lbk;** trap letter, isSleeping=O()Z); FakeOps1501Test (sleep four gates + tick NPE model + setchest) + A2Table1501Test (builtin absent → JSON↔fake slot parity); run.ps1 must stay green for all existing items. → **DONE 80a68f3**（root1501 假件 20 件；FakeOps1501 46 checks：门序实为 e→b→c→d 且 **1501 无头部 isRemote 旁路**（gh_disasm @0 直入 O()Z，与 173/181 断代）、A2Table1501 314 checks（v1 档运行时不可载→测试侧 injectTable 注入对账）；b1.5_01.json +1 行 capWeather 门旗；开放欠账：WorldOps resolve 缺 `(ZLwr;)V` 双参分支，零参分支误绑 `et.a()Lwl;` WCM 同形陷阱——转正批必修，已记 b1.5_01.md §9）。
3. **W-3 (30m) TAG_Long cross-audit**: javap WorldInfo NBT write-side (173 ei / 181 rl / pre2 sx / 1501) for rainTime/thunderTime put-method width (setInt vs setLong) → writeback verscan where doc claims Int; if widths differ across beta spine, table note per version. → **DONE acef6d6**（终审=四版全 TAG_Int：m:I/o:I 字段 + setInt `a(String,I)V` + getInt `e(String)I`，NBT 类字母 my/nu/xb/za 断代方法字母同形；无断代，回写 b1.7.3.md §12 + b1.8.1.md）。
4. **W-4 (45m) verscan doc gap-fill**: b1.9-pre2.md + b1.5_01.md + b1.8.md formal docs (evidence currently scattered in fingerprint notes; format per b1.7.3.md sections; mark draft rows). → **DONE e1994fd**（b1.5_01.md 61 行 + b1.9-pre2.md 65 行新建；b1.8.md 复核=已是正式旁证文档不重复产出，W-3 宽度证据按 per-build 钉表纪律**不**搬入（审计跑的是 b1.8.1 jar）；三处证据矛盾 ⚠️ 在档不静默裁决）。
5. **W-5 (stretch) D7 level.dat leg**: read-side key-extraction generalization (typed NBT walker replacing byte-scan in check scripts) + write-side gate/backup discipline design note per §7.4 (no live writes this window). → **DONE ce6fc36**（docs/architecture/leveldat-write-gate.md 设计稿：G1-G5 写门 + B1-B4 备份纪律 + LevelStore 接入位 + 3 待钉；nbt_walk.ps1 泛化=pos 精确全遍历+KeyPath 类型查询，三世界 END pos=size 自证）。

Window 2026-11-27 executed W-1→W-5 (commits a42dc10 → 80a68f3 → acef6d6 → e1994fd → ce6fc36): final headless run **35/35 GREEN**（+A2Table1501 314 / FakeOps1501 46），StorageTest 60/60，HookSnapshot byte-identical (123 lines)；队列零触碰、游戏零启动、14 件 EOL 噪音未混入（终核 `git diff --ignore-all-space` 仅真实改动）。

#### 14.3-续 窗口 2026-11-27 续（同窗追加，W-6..W-9，全离线）

6. **W-6 agent 静态欠账**：WorldOps.resolve saveWorld 补 `(ZL…;)V` 双参分支（Class.forName 内嵌类名）+ saveWorld() 调用面 `(false,null)` 配方 + FakeOps1501Test save 腿（46→48 检）。→ **DONE dd39151**（run.ps1 35/35 GREEN 复验；b1.5_01.md §9 欠账同步销账）。
7. **W-7 三矛盾离线复核**：① pre2 天气键=nbt_walk W19P2 原盘实扫**全小写**（note③ 大写说翻案）；② heartsLife=**lh.Z**（javap lh 有 `public int Z`、xx 无；tiny L5057 落 lh 块；note"xx.Z"翻案）；③ 1501 jz.B ↔ 173 kv.B=**同字母同义 showDebugInfo**（双版 tiny 对榫；note"异名/非 173 showFPS"措辞翻案）。→ **DONE 45e4a71**（docs-only，b1.9-pre2.md×4 + b1.5_01.md×1 回写；JSON 零触碰）。
8. **W-8 1501 存储链补钉**：pk/qi/hk/kh/fc/gw 六件 + 外围（vk/mp/sm/tu/vp/sk/az/ao）tiny 直钉 + javap -c 实扫（两 int[1024] 表、`e(II)=d[z*32+x]`、4096 扇区串面、"r."/"region"/".mcr" 宿主）——**判决 b1.3→b1.5 存储无断代，region adapter 复用 173 型成立**；顺改 §1"fm→vk"错位（正=wt→vk/fm→fc）。→ **DONE e1c4202**（docs-only，b1.5_01.md §6 全钉+§10 判据追加）。
9. **W-9 扩版自主判决**：b1.4_01/b1.6 双 jar 三态过闸（MOJANG_C 签名=原始，SHA1 6f157f26/ecc0288d 双位同件）；**不建全指纹表**（无活体证据+全表需 1501 批等深 javap，仓促=F6 漂移温床），产**边界锚批** b1.4_01-b1.6-boundary.md：睡眠面下界=b1.4 钉死（四门链+provider 门全码在，字母表 fm/eb/ay/cb/sy.c 双验）；**"b1.6=下界/disablePlayersleep 门下界"翻案**（b1.4_01 已有 WorldProviderHell=sf 全套+门2 消费；b1.6 真边界=isNether 更名+MaterialPortal=oq）；saveWorld 双参世代下界前移 b1.4_01；b1.7.3.md §10 床/火弹两行改口。→ **DONE 4896892**（docs-only，运行时零消费）。

续窗终态：run.ps1 **35/35 GREEN**、FakeOps1501 48、队列零触碰、游戏零启动、b1.9-pre2.json/b1.2_02.json/inf-20100618.json 等 14 件 EOL 噪音未混入；1501 活体批前置欠账（resolve 双参+存储链静态）已全清，verscan 三处 ⚠️ 矛盾全部终判无遗留待钉悬账（除活体面）。

Exit criteria: run.ps1 all-green (new items included), one commit per W-item (author discipline), plan.md 14.3 ticked with commit hashes; anything blocked → leave annotated note, do not guess.

Disciplines unchanged: live runs require per-batch user approval; evidence chains archived per run; protocol evolution goes through channel ledger only ("panel follows protocol"); no implicit world generation on read paths.

### 14.4 无头窗 2026-11-27 V 批（5h 无人值守，V-1..V-5+收尾，全离线）

戒律：零启动游戏、零触队列、卡点留注不猜、每件独立提交、**提交信息中文详账式**（用户纠偏后 project_memory.md 在案；h10 批 11 笔已推送英文不回改）。

1. **V-1 b1.4_01 全草稿指纹表**：javap -p 全量 dump（9903 行/619 类块）+client.tiny 三级直钉→`b1.4_01.json`（11967B 草稿锚，>4096B 运行时不消费；ops 77 键/hooks 4/caps 42=37 OK+5 UNSUPPORTED）。核心钉值：World=eb/Entity=pb/EntityLiving=jm/EntityPlayer=fm/InventoryPlayer=hh/ItemStack=hi/Item=fg/EntityList=hj/GuiIngame=qv/WorldInfo=dj；getWorldInfoM=**w**（1501=x 同形陷阱）；isEntityAlive=**pb.U()Z**（边界批 N()Z 误判终判）；saveWorld=`a(ZLtw;)V` null 守卫 @14/@30；四大边界判决（天气/群系下界、Giant 未到世、worldTime 五版同形）。GuardTest 17→18 JSON 闸。→ **DONE fce2620**。
2. **V-2 root1401 假件树+双测试**：假件 18 件（不建 tq 群系假件=判决②树侧自证；dj 无 boolean/eb 无 float=判决①负锚反射复核；fm 睡眠三槽全 private a/c/b）+ **A2Table1401Test 335 checks**（ops 全表+断代重点+hooks 四节+caps 双对榫+访问位 15 节）+ **FakeOps1401Test 45 checks**（sleep 四门 e→b→c→d+tick NPE+wake null-safe+setchest c_ 回环+oy 熔炉门+UNSUPPORTED 五件分道：四 require 槽名+weather capWeather Boolean 门）；新取证 fm_c.txt（四门/OK 尾/wake/tick/isInBed 全反汇编实锤，@111 lo.w_ super 回调 1401 实形）。run.ps1 35→**37 全绿**。→ **DONE 35de5d6**。
3. **V-3 b1.4_01.md 调研批文档**：十节格式（四大边界判决成文+saveWorld 双参断代带下界=b1.4_01+isEntityAlive 勘误件+HUD 门 A 非 B 翻面账+存储链 W-8 下界前移 1401+活体判据预登记 §10+转正批欠账清单）；边界批 §2 isEntityAlive 误行改口。→ **DONE ed4ef2c**。
4. **V-4 1501 活体脚本**：`%TEMP%\mcaut\smoke_h10_1501.ps1`（16 腿含 **getbiome 首测腿**+weather 双写+am() NPE 观测窗+save 双参配方；头注=1501 字母判决全引防借表）；**仅 DryRun**=DRYPARSE 16/16 PASS（零触队列、零启动）。b1.5_01.md §9「1501 活体批未建」欠账销记（剩余欠账=活体执行本身，窗口外另约）。→ **DONE badc154**。
5. **V-5 b1.6 真 jar 复验（富余）**：javap -p 18 类+gq_c.txt 全量 -c（%TEMP%\mcaut\exp\b16\，SHA1=ecc0288d 对榫索引）→ 边界批 **§3.1**；**头号警示=sister 仓 b1.6 tiny 字段面 ≠ 真 jar**（Entity 系错位一位：worldObj aI→aH/pos aM..→aL..；gq 睡眠三槽 tiny u/a/v→真 jar u:Z/b:I/a:Lbp;——转正批以真 jar 为准）；+1/版规律复验严格成立；RUN_TICK=`k()V` 断代下界提前至 b1.6；主类六字段全洗牌；ChunkCoordinates=bp 补钉；iw 仅 (III)V/d_ 同 1501/群系链 jz.n/xm.a(II) 在位复验。→ **DONE f01be2c**。
6. **V-6 b1.6 全草稿指纹表**（用户「继续下一步」自主判定补批）：javap -p 全量 9465 行/666 类块+定向 -c 四件（gq/fb/mc/uk）→`b1.6.json`（13307B 草稿锚，>4096B 运行时不消费；ops 77 键/hooks 4/caps 42=**39 OK+3 UNSUPPORTED**——与 1501 能力面同世代）。核心钉值：World=fb/Entity=si/EntityLiving=lo/EntityPlayer=gq/InventoryPlayer=iu/ItemStack=iw/WorldInfo=eg；**字段字母全按真 jar**（tiny 错位警示入表注）；天气判决正半轴（rainStrF=**j**/thunderStrF=**l** 经 fb.E()V 反汇编语义钉死+wiSetRainM=b/wiSetThunderM=a）；biome a/a/n（jz.n public）；giant=**np 首到世**；iframes=null；RUN_TICK=k 入钩表；主类六字段全洗牌；saveLevel=D()V private 访问位翻面注。GuardTest 18→**19 JSON 闸**。→ **DONE d16bdaf**。
7. **V-7 root16 假件树+双测试**：假件 20 件（gq 睡眠三槽按真 jar 钉 protected u/private b/private a:Lbp;，四门 e→b→c→d+OK 尾+wake null-safe+tick am() NPE 全复刻；fb 天气四 float protected i/j/k/l+eg 旗标 setter；不建前代件）+ **A2Table16Test 327 checks**（身份三锚 ecc0288d+ops 全表+tiny 错位警示注+hooks 四节+caps 39/3 双对榫+null 槽 9+访问位复核 14 节）+ **FakeOps16Test 50 checks**（**weather 双写 OK 腿**+**getbiome 首测腿**+sleep 四门全腿+NPE 复刻+setchest d_ 回环+UNSUPPORTED 响亮三件）；run.ps1 37→**39 全绿**（两新项首跑即过，HookSnapshot byte-identical）。→ **DONE b7913f2**。
8. **V-8 b1.6.md 调研批文档**：十节格式（头号警示成文+七核心判决+撞车位实录 8 组+存储链三段全洗牌/方法形同形延续+活体判据预登记 §10+转正批欠账）；边界批 §4「不建全表」判决**改口注记**落盘（草稿锚纪律化解 F6 顾虑，转正路径不变）。→ **DONE（本笔）**。

收尾终态：run.ps1 **37/37 GREEN**（A2Table1401 335/FakeOps1401 45 新增，GuardTest 102/StorageTest 60 无回归）；git status 残留恰 **14 件** EOL 噪音未混入（b1.9-pre2.json 禁改件未触）；队列零触碰、游戏零启动；V 批五笔提交全中文详账（fce2620→35de5d6→ed4ef2c→badc154→f01be2c，未 push）。

V-6..V-8 续账终态（用户「继续下一步，还没到截止时间」驱动的第二波）：run.ps1 **39/39 GREEN**（A2Table16Test 327/FakeOps16Test 50 新增首跑即过，GuardTest checks=104/StorageTest 60 无回归）；git status 残留恰 **14 件** EOL 噪音（禁改件未触）；队列零触碰、游戏零启动；续账三笔全中文详账（d16bdaf→b7913f2→V-8 本笔，未 push）。窗口内 b1.6 链闭环=V-5 复验→V-6 表化→V-7 测试化→V-8 文档化+判决改口；窗口外欠账不变（1501/1401/b1.6 活体执行、两份 JSON 精简转正、b1.3/b1.2 系回扩）。

### 14.5 活体批（2026-11-28，用户「可以活体测试了」解禁）
- **L-1/L-2 1501 转正（8a084bb）**：活体前置=运行时消费面（草稿锚不消费）。VersionRegistry.build1501() 内建表（76 槽+mobs 9+hudXyzPaint=FALSE 边界线，仿 pre2 体例）+HookTargets.TARGETS_1501 钩组（SAVE_WORLD=et 双参实体 ENTRY/RUN_TICK=**j()V**/LOAD_WORLD 3 参 EXIT/HUD tl EXIT）+A2Table1501Test 转正对榫段（314→432 checks：内建表 vs 锚库逐槽+TARGETS 六元组）+InjectSmoke1501Test（37 checks：织入 et/Minecraft/tl 实形+跨组隔离双验+双参实体钩 ILOAD 1 观察位）+root1501 补 tl/Minecraft 桩两件；run.ps1 39→**40 全绿**。
- **L-3/L-4 启动链**：build.ps1 重建 jar（19 资源件）；sidecar 首轮破碎=legacyfix javaagent 参数 gameDir 空格未引号（主类位空）→手工直组命令行成功；`.attic\versions\b1.5_01.jar` 首启自动装件（SHA1=e2a692e5 对榫原件）；**VERSION SHA1 自动对榫命中（未钉强制保险丝=戒律 14 活体半区证据）**；computer-use 建世界 w1501（press_key 逐字符入名，type_text 后台键入对 raw-input 游戏无效）。
- **L-5 活体 16/16 全中**：钩四项 HOOKED（j()V 首证/HUD xyz-injection-exempt）；SAVE_WORLD 双形态（#1 indirect=true 游戏直调、#10 =false ops 配方）；四门 d-far=d/h-dayon=c 恰拒、e-on OK、**f-alive 190 tick 存活（am() NPE 红线未触）**；setchest→getchest `slots=27 0=2x5 d3` 回环；**weather 双写 OK+level.dat 四键终核（raining/thundering Byte=1+rainTime/thunderTime Int 在位——判决②活体闭环）**；**getbiome=Seasonal Forest 首证**；RandomSeed 与 getinfo 逐位同。**副作用实录=game-dir 重定向未生效，世界落 `C:\Users\GAME\saves\w1501`**。
- **产线小修（随本批提交）**：WorldOps setSleep OK 消息「bed=v set」硬编码 173 字母→「bed coords set」通用措辞（零行为变更）。
- **L-7 补腿批（同日，游戏续跑期，判决账入 b1.5_01.md §11）**：spawn pig/giant OK+entitylist 回环（`Giant@h=200` 首报=mx 活体实锤+ik.b() 查名中；N=136→138 增量对榫）；**invulnerable UNSUPPORTED `slot iframesF not pinned for b1.5_01`**（判决④实报）；region r.0.0.mcr 头细验=**McRegion legacy 全解**（无 version 字段+偏移/时间戳双表+comp=2 zlib——与 173 §8 静态判决同形）。陷阱实录：PS5 `$args` 参数名撞自动变量（信封假 REJECTED）、mcr FileShare 共享读。
- **L-6.5 P1-P5 销案（实体证据链，本窗 CLI 问题报告后续）**：argv 探针（sidecar spawn 18 参数全对，javaagent 带引号单参）→RAW 命令行回放真 java（窗口起）→sidecar 原命令复测（b1.4_01/b1.5_01 双版本成功，agent 注入+hooks 落日志）→WMI 抓 pid 命令行逐字节对榫；legacyfix 全 jar 扫描无 re-exec 代码。**P1 原判（空主类/组装不一致）作废**；P2-P5 经用户归因核定=**网络波动+沙箱干扰瞬态**（14:49 现场为首次 provisioning 中间态，补丁面残缺指纹在档），全部销案；P6（versions 子命令）保留为功能缺口。方法论入账：活体失败先重放再定罪，前台 harness 进程树/管道不可信。
- **L-8 1401 活体（同日，判决账入 b1.4_01.md §11）**：**启动链切 sidecar**（`launch --version b1.4_01 --java jdk1.8.0_202 --jvm-arg asm --jvm-arg agent` 后台宿主，P1 销案后链路首用）；SHA1 自动对榫 6f157f26=build1401 命中；**钩四项 HOOKED 全中（`j()V` 活体首证）**；SAVE_WORLD 双形态（#1 indirect=true `dir=?` 构造断代降级自证+#2..#8 autosave false）；computer-use 建世界 w1401；**15 腿直读全中**：sleep OK（1401 睡眠面活体首跑，玩家拉床 x=4.5 实锤）、getinfo difficulty=1（getWorldInfoM=w）、setchest/getchest `0=2x5 d3`（jp.c_+hi.d）、sethealth `17->10`（healthF=V）、**UNSUPPORTED 响亮四件全中**（weather capWeather 门控/getbiome biomeWcmM/invulnerable iframesF/spawn giant `bad-kind` REJECTED 道）；harness 实录=smoke 收集循环沙箱文件可见性延迟 0/15 假 miss（直读 15/15 为准，与 P2-P5 归因同型）。
- **L-9 b1.6 转正+活体（同日收口，判决账入 b1.6.md §11）**：转正=build16() 76 槽+mobs 9+TARGETS_16 四钩（**k()V 翻面下界首钉**）+InjectSmoke16Test 37+run.ps1 41→42 全绿。**healthF 勘误案 Y→X（活体翻案第二例，1401 U 先例）**：sethealth 写 Y 心形不动+初值 0 未死→真 jar javap 三重实锤（NBT "Health" 双向绑 X+构造保底 10+clamp 20；Y=hurt 快照备份）→+1/版规律 V/W/X/Y 复位→勘误四连（JSON+表+测试+假件）→活体复验 20→10→**截图心形减半**+Giant[h=188] 掉血自证。活体 30 件回包：k()V HOOKED 首证、四门谱全中（门1=N()Z）、weather 双写+level.dat 四键在位（旗标 tick 归零自证；w16 落 .attic saves=game-dir 重定向本代生效非普适）、getbiome=Shrubland（n 字母首活体）、giant np 首到世（null→mx→np 三段链闭环）、invulnerable UNSUPPORTED、setchest d_ 链、saveWorld(false)。harness 两课：-File 子 powershell 读 %APPDATA%=沙箱可见性盲区（判决一律 inline 直读）；PS `-X -42` 负数吞参假拒（内联字面量重发）。
- **L-8.5 1401 sleep 三门谱补腿（同日，b1.4_01.md §12）**：三启 sidecar 误进 w16（列表新→旧排序实录）就地补腿八腿全中——d-far=d/e-on=OK（三槽 a/c/b private 形首跑）/e-dup=e/f-alive 存活/g-day/h-dayon=c/i-off；白天抢序废谱变废为宝=**四门序 e→b→c→d 活体钉死**；§11 遗留腿全销。
- **L-10 Beta 采样收尾批（2026-11-28，lite 配方首用）**：181+pre2 两代活体-lite（复用 w16 不建新世界+10-12 腿，成本≈旧法 1/3）——181 四钩 HOOKED（rv/ny/sz/abj+k()V）/sleep d 门高差实录→同高 OK/e 门/off；pre2 四钩（ti/pd/uo/adm）+**门1 时序发现**（睡眠旗标被游戏 tick 自动清除，dup 判决窗口=同 tick 内——背靠背复验实锤非表错）；两代 weather/chest d_/save 单参 wrapper/tick 存活全绿；**setmeta UNSUPPORTED=observersF 未钉 181**→完整床配方受阻（用户二次指正 c-bed2=双 foot，bit3 头脚位——纠正账入 b1.5_01.md §11 通用账）。文档落点=b1.8.1.md §12+b1.9-pre2.md §11。
- **L-11 药水双版活体批（2026-11-28，pre2+pre3 首启）**：`potiontest` 三段（predicted=dd_d 引擎/applied=程序化喝药不入包/readback=activePotionsMap）双版判决——pre2 位型组全中（2048=heal 主料、18496=slowness+heal II **双效实测修正姊妹仓手验 heal+fireRes**、32767=饥饿+反胃**用户肉眼人证**、reqTableSize=19）；pre3 跨版翻案四对全中（糖 1→heal、2048→废、18496→刷锅水、reqTableSize=8）+**跨版效果存续实锤**（pre2 存盘效果经 pre3 加载 readback 残留 {17,18,4,9}=PotionEffect NBT 链兼容）；pre3 首启 SHA1 命中 build19pre3 四钩全 HOOKED 含 k()V 活体首证。**产线缺陷二笔入账**：①place 缺未注册 ID 守卫（pre2 锅腿垃圾 ID 118 写脏 chunk→游戏线程崩溃，铁证=同 tick pt-8192 永停 ACCEPTED；w16 磁盘大概率干净待消毒腿）②pre3 save 腿 NPE=最小转正 require 缺口（应响亮 UNSUPPORTED）。GUI harness 教训：Select World 列表不响应自动化输入（LWGL 真实焦点轮询），进世界=人工协作位。后续批候选：place 守卫修复+save require 缺口+give 373 入包腿。文档落点=b1.9-pre2.md §13。
- 未销：**无**——Beta 全代活体覆盖完成（1.4/1.5/1.6/1.7.3/1.8.1/1.9-pre2 六代+173 el 批）+pre3 药水面活体；Infdev/Alpha 家族锚 lite 待跑；可选腿=b1.6 存储链 javap 抽样复验、qr TNT 面复验、**产线缺陷修复批（place 守卫+save require）**。
- **N-1 `locate` op 立项（2026-11-28 剖树调研批，设计已钉死待实现）**：
  - 签名：`locate(kind=structure|biome, target=<village|mineshaft|stronghold|dungeon|biome名>, radius?=100)` → `{nearest:{x,z,dist}, candidates:[前N]}`；
  - 数据源（b1.8.1 混淆对榫表 18 项在位，client.tiny↔jar javap 全验）：structure=「`zo.e` HashMap 缓存快路 → 环展开反射 `zo.a(cx,cz)` canSpawn 补算（种子确定性=与游戏真生成 100% 一致，村庄 spacing32/salt10387312、矿井 nextInt(80) 判据）→ 要塞 `sd.g[3]` 直读」三合一，**最近语义与现代 26.3 `findNearestMapStructure` 同心环算法逐一对齐**；biome=环采样 `nu.func_35562_a`（GenLayer 纯种子函数，比现代更自由）+ `vh`/BiomeGenBase 静态实例 name 反查（getbiome 名字典复用）；
  - 门控（**下确界实证批 2026-11-28，姊妹仓树面实锤**）：
    · `locate biome` ≥ **a1.2.0**——`WorldChunkManager.java`+`getBiomeFromLookup` a1.2.0 首现（a1.1.2 零命中）；**与 getbiome 同数据源同下确界自洽（用户指正）→门控复用 biome 槽面零新门**；
    · `locate structure(dungeon)` ≥ **inf-20100625-1917**——WorldGenDungeons 阶梯 624 no/625-1 no/**625-2 YES**（同日晚 build，jar inf-20100625-1917 在位；该版未转正=未来转正批顺带补 Infdev 锚）；已钉代中 0629/1121 起可用，0327/0618 在界下；
    · `locate structure(村庄/矿井/要塞)` ≥ **b1.8**（MapGen 三族；625-1917~b1.7.3 区间=仅地牢，与「b1.8 前只有地牢」修正账自洽）；
  - **Infdev~Beta 覆盖评估（同日批，**全谱规模勘正 2026-11-28**：旧「37 版」账作废——按姊妹仓 `indexes/version-index.md` 官方索引，Infdev 32+Alpha 59+Beta 22+ 行，剔除「已丢失，无原始副本」与 dev 快照后≈**110 版**（Infdev ~27+Alpha ~48+Beta ~35）；产线转正 13 代+registry 25 JSON（2 运行时+23 草稿锚），待转正≈**91 版**——逐版人工取证不可行，批产策略见 L-12）；产线 13 代≈全谱 12%（Infdev 4/~27、Alpha 2/~48、Beta 8/~35）——采样代表策略产物；活体=Beta 六代+Infdev 三件+pre3 药水面，**Alpha 家族锚零**；
  - 关键判决（剖树实锤）：b1.8.1 结构**生成即弃零落盘**（五重证据，StructureStart 无 NBT 方法/区块键全集无结构项/无 VillageCollection/jar 常量池零命中）；**26.3 现代格式=区块 NBT `structures→starts→<资源ID>`+References LongArray（level.dat 不参与，"(cx,cz)" 键式属 1.16-1.18 旧格式）**；b1.8.1 无神庙（Temple 类零命中，沙岩=自然生成不可作指纹）；
  - 新表槽 ≈8（adp/zo/lu/mp/sd/nu/vh/cq）；W181 真盘指纹旁证在位（村庄 door4+planks148@chunk(-21,8)、矿井三例、要塞超探索圈符合预期）；
  - headless 备选=.mcr 指纹簇扫描（spawner/door/rail 判据，Python stdlib 原型 mcr_probe.py 已验）——视野=已探索区。
- **L-11.5 守卫复验活体批（2026-11-28，pre2 w16，c6c5ccf 销案）**：place 118→**REJECTED unregistered-block**（写前拦截，后续 7 腿连跑游戏存活——二次崩溃根因案全链闭环）；place 999→out of range（校验层分工正常）；**give 373 1 18496→OK saved=true**（物品入包腿闭环）；sanitize place 0→returned false=**w16 本无脏 chunk 落盘自证**；potiontest 18496 双效回归复现（守卫零连坐）；save OK。
- **L-12 全覆盖批产试点批（2026-11-28，b1.6 家族六版，SlotVerify v1 定型）**：全谱 ~110 版逐版人工取证不可行→**「家族锚人工取证+邻版 SlotVerify 自动继承校验」流水线**经 b1.6 家族试点验证成功——
  - **工具**=`java/agent/tools/SlotVerify.java`（包 mca.tools，~530 行，ASM 全量载 jar）：宿主类派生链八钉（World=hooks.SAVE_WORLD 类、EntityPlayer=LOAD_WORLD desc 末位 L 参、EntityLiving=EP.super **非 Entity.super**、TileEntity=World.teGetM 按 `III)` 前缀匹配返回型防同名重载、WorldInfo/InventoryPlayer/ItemStack/EnumStatus/Chest 各按语义谓词）；**字节码语义锚三腿**（防移位假绿核心）：healthF=LDC "Health" 后首个 int GETFIELD、yawF/pitchF=**全部 (DDDFF)V 方法** FLOAD 7/8 后首个 PUTFIELD F（b=委托壳、c=实体写者，不限方法名扫）；check 后语义≠表值→草稿 ops 自动采纳新字+ADOPTED 打印；自带全功能 J 解析器（MiniJson 4096B/256 字符子集不敷工具侧）；exit=0 全绿/1 有 MISS；
  - **六版判决**：1.6.1/1.6.2/1.6.3/1.6.4=**69/69 全绿零断代**（b1.6 自对榫复验通过）；**1.6.5/1.6.6=三槽断代**——healthF X→**Y**（lo int 组整体右移+1：D→E/S→T/X→Y/Z→aa/aa→ab/ac→ad）、yawF aR→**aS**、pitchF aS→**aT**（si float 组整体右移+1：aR→aS/aS→aT/aT→aU/be→bf）；double 组 aL-aQ 不动=**插入点在 aQ 与原 aR 之间**；断代起点=**b1.6.5**；
  - **首版教训入账**：pitchF=aS 移位后**字母存在性假绿**，唯语义腿抓到真断代——语义锚为批产防假绿的必要条件；
  - **六草稿锚入 registry**（b1.6.1-1.6.6.json，补详账 note 后 5762/6321B>4096 运行时不消费；1.6.5/6.6 ops 已带语义采纳新字；jarSha1 实算）；GuardTest 19→**25 JSON 闸**升账，复验 **116/0 全绿**；文档落点=b1.6.md §12；
  - **批产推广账**：待转正 ≈91 版按断代带分家族（Infdev/Alpha/Beta 各带选一家族锚人工取证→带内 SlotVerify 批产）；活体降级=**家族锚抽样+可疑槽升级**（用户认可）；b1.6.1-1.6.6 转正批（内建表转写+TARGETS+InjectSmoke+1.6.5/6.6 活体腿=sethealth 写 Y+tp 转向）留后续批。
- **L-12.5 试点转正批（2026-11-28，b1.6.1-1.6.6 转正落地，账入 b1.6.md §13）**：VersionRegistry **derive16 单源派生**六表（继承 build16() 76 槽+9 mob，覆写 id/sha+三语义锚槽——1.6.1-4=X/aR/aS 零断代、1.6.5/6.6=Y/aS/aT 断代采纳）+BY_ID/BY_SHA1 双索引（13→19 表）；HookTargets GROUPS 六 id 复用 TARGETS_16 同数组（钩四项六元组六版全等=SlotVerify 真 jar 验，断代仅字段面不动方法面）；新测试 **A2Table16FamilyTest 626 checks**（逐版注册三态+76 槽 vs 草稿 JSON+三槽钉值+同对象断言+逐版 transform 冒烟+主表回归）首跑全绿；run.ps1 43→**44 项全绿**；产线转正 13→**19 代**。遗留腿=1.6.5/6.6 活体确认（sethealth 写 Y+tp 转向，待用户窗口）。
- **L-12.6 b1.6.5 活体复验批（2026-11-28，W1.6.5 新世界，账入 b1.6.md §14）**：derive16 派生表**首活体 BY_SHA1 自动对榫**（sha=90ed9854 零 forced）+四钩 HOOKED+新建世界零崩；**healthF=Y 心形人证+setlook aS/aT 转向人证全中**；**pos 翻案头号**——getplayer 循环错位 (z,x,y)+motX≡posZ 戳破「double 组不动」字母假绿二案，si aD 起整段右移（pos aM-aO/mot aP-aR），三确认=javap 对拍+tiny 1.6.6 命名+tp 逐位对榫；修复=derive16 dblShift+草稿 JSON 翻案注+家族测试位移锚+**SlotVerify 补 pos DLOAD 语义腿/mot 布局腿**（DUP 族保留 pending 修正，复跑 1.6.5 九 MISS 全采纳/1.6.1=75/75 自证）；套件 44/44；教训入账=人证腿须活着+鼠标静置（d(FF)V 相对增量淹没+死亡屏不跟转）、giant 补刀=敌对行为活体首证、PS5 三自伤（protocolVersion 漏/null args/-File 盲区复发）。
- **L-13 全覆盖批产 b1.7 带批（2026-11-28，三版转正，账入 b1.7.3.md §13）**：家族带=b1.7/b1.7_01/b1.7.2（基准锚 T_173 转正件+h10 活体在案；version-index L370-373 钉版——b1.7.1 不存在、b1.7.10 假件不收；jar 实际位 .minecraft\versions）。**SlotVerify v2.1** 三版 **75/75 零断代**（派生链同形+hooks 六元组全等）；唯一首轮 MISS=setMetaSilentM=**工具假红**（校验硬码 (IIII)Z vs 真件 (IIII)V——**锚自件同样假红**，三腿复核=tiny fd.d=setBlockMetadataWithNotify (IIII)V+b1.7↔1.7.3 方法体逐帧同+WorldOps getMethod 不校验返回型且调用侧丢弃）→v2.1 放宽 Z|V，教训第三案=**假红也须断代级复核**（假绿教训的对偶：工具判据严于运行时=假红源）。转正=derive17 三表（覆写 id/sha 两键）+GROUPS 复用 TARGETS_173+A2Table17FamilyTest **314 checks**+GuardTest 25→28 闸+run.ps1 44→**45 项全绿**；产线转正 19→**22 代**；registry 25→28 JSON。活体账=家族锚抽样降级满足（带内零断代+锚 h10 全收），三版无独立欠账。下一带=b1.8 带（锚 b1.8.1 已转正+活体在案，目标 b1.8/b1.8-pre 系待索引钉版）。
- **L-14 全覆盖批产 b1.8 带批（2026-11-28，两版转正+pre1 留案，账入 b1.8.1.md §14）**：家族带=b1.8/b1.8-pre2（基准锚 T_181 转正件+el181-* 活体在案；version-index L374-379 钉版六件——121559 构建不在库不收、pre1 两件见留案；在库五件 SHA1 全对榫+内嵌 stamp 三件自证）。**SlotVerify v2.1** 两版 **74/74 零断代**（派生链同形+hooks 六元组全等；旁证腿=181 批 116/117 dump 全同判决）；**pre2 与 final 同混淆表**=1.8 重映射在 pre2 已完成。**pre1-1/pre1-2=类身份独立映射带留案**：对 b1.8.1/b1.7.3 两锚派生链均即崩；tiny 反查 World ru/Entity ki/EntityLiving wc/WorldInfo rk/GuiIngame abi/Item su/IProgressUpdate nx（EP/TE/ui/ul/um 与 final 同字母=过渡态），两件互查 12/12 同形→单取证锚可覆盖对件，留后续独立取证批。**旧 F6 draft 终裁**：b1.8.json 旧件 gb/hy/q/p/y 漂移面由真 jar 校验判死，新草稿替换（>4096 档案闸）。转正=derive18 两表（覆写 id/sha）+GROUPS 复用 TARGETS_181+A2Table18FamilyTest **218 checks**+GuardTest 28→29 闸+run.ps1 45→**46 项全绿**；产线转正 22→**24 代**；registry 28→29 JSON。活体账=家族锚抽样降级满足（带内零断代+锚 el181 全收）。下一带=b1.9-pre 带（T_19pre2/T_19pre3 已在产线，目标 b1.9-pre1(1350)/pre4 系待索引钉版）+pre1 取证批+Alpha/Infdev 开荒。
- **L-15 全覆盖批产 b1.9-pre 带批（2026-11-28，四版转正+两件留案，账入 b1.9-pre2.md §14）**：**带判决=pre 系逐版独立混淆映射**——pre 六件对 pre2 锚形态 javap 探针全 False、SlotVerify 派生链即 NPE，字母继承路径整带死路（vs b1.7/b1.8 带零断代惯例翻面）。**TinyAnchor 产线建成**（java/agent/tools/TinyAnchor.java，复用 SlotVerify 静态面）：`genspec`=基准锚字母反查 tiny 出 deobf 语义规格（SLOT_TABLE 87 槽宿主+obf desc 模式，`*` 通配+`{槽名}` 占位消歧）；`anchor`=deobf 正查→混淆形+实 jar ASM 逐槽核验出 100 ops 键草稿。**校准腿**=spec19 回灌 pre2 PASS=99+ops/hooks 与活体终账锚逐槽全等（宿主错位四案由 diff 暴露后修正：IBlockAccess 声明位/EntityLiving 效果面/iframesF=Entity/hudDebugGateF=GameSettings.showDebugInfo——SlotVerify 弱检 Minecraft.E=mcDataDir 假面翻案）。批跑判决：**pre1 99/pre3-2 99/pre5 97 槽零假绿**；**pre3-1(1350)=pre3-2(1402) 同构建 reupload**（SlotVerify 74/74 零断代，草稿继承改 id/sha）；**pre4/pre6 无 tiny 无同映射邻件=留案**（BY_ID/BY_SHA1 双负判决入家族测试）。pre5 真结构断代两案钉死：xpLevelF=null（双 level 收敛，setxp/getxp=UNSUPPORTED 禁借 playerLevel 顶槽）+clearEffectsM=null（换代 onNew/onChanged/onFinished，removeeffect 逐 id 不连坐=OK）；xpF 命名漂移 pre2 'xp'→pre5 'totalXP' 走 spec n2 别名。**saveNullArgOk 守卫取证批**：pre1 td.a / pre3 uc.a / pre5 uu.a javap 全部 @14/@30 ifnull 双点=TRUE（与 pre2 pd/1501 wr 同位）。转正=VersionRegistry 三新表（build19pre1/derive19pre3_1350/build19pre5，tables 24→**27 代**）+HookTargets TARGETS_19pre1/19pre5+GROUPS 四 id+A2Table19PreFamilyTest **509 checks**（留案负判决+100 ops 槽 vs 终账锚+ASM 合成织入冒烟+专项钉值 pre1 aZ/aY 互换/pre5 null 断代）+A2Table19pre3Test 最小转正段翻面全量钉值断言+GuardTest 29→**33 闸**+run.ps1 46→**47 项全绿**。registry 29→33 JSON（pre1/pre3-1402/pre3-1350/pre5 四件终账锚，4345-5075B）。遗留腿=pre1/pre3/pre5 活体窗（草稿 capabilities 为结构判决）。下一批=P2 b1.8-pre1 取证（TinyAnchor 直建，基准锚 b1.8.1 genspec 出 spec18，pre1-1/pre1-2 两件转正）+Alpha 带（基准 T_1121/T_120/a1.0.3）+Infdev 带（基准 T_0618/T_0629/inf-20100624）。
- **L-16 b1.8-pre1 取证批（2026-11-28，L-14 留案翻正+两版转正，账入 b1.8.1.md §15）**：TinyAnchor 产线复用（L-15 建成）——genspec b1.8.1 锚出 spec18（63 槽+4 钩）+**MCP 稳定名手工扩展 21 槽**（field_35211_aX 系 field_/func_ 稳定名跨映射对榫——b1.8.1 tiny 半命名 vs pre2 tiny 全语义名差异判决；setMetaSilentM 假红腿注入 WithNotify=(IIII)V）。**校准腿**=spec18 回灌 b1.8.1：76 重叠槽+mobClasses 与活体终账锚逐槽全等+扩展 21 槽与 build181 表值全等=产线双账自证。**tiny 补丁腿**=pre1 两件 tiny SHA1 全同（单映射）+EMPTY-NAMED-CLASS x2 翻正=Minecraft jar 真名不混淆（恒等类行补位后成员行全活，hud 三槽+双钩 MISS→PASS）。批跑=pre1-1/pre1-2 各 **PASS=97 零 MISS+互查 99 ops 键全同**（同映射两构建）；vs 181 六断代（kj→ki/bz→bx/E→D/as→e/sv→su/ny→nx）+XP 右移群 aX/aY/aZ/ay/aG→**aT/aU/aV/au/aC**+effectsMapF bP+PotionEffect add+饥饿 an/kb+**xpOrbClassG=bg 新钉**（181 旁证留补钉）。saveNullArgOk=TRUE（ru.a(ZLnx;)V javap @14/@30 ifnull 双点两件同体）；mob 槽双件不登记（tz abstract 双件实锤——"pre1-2 起断代"说修正）。转正=build18pre1/derive18pre1_2 两表（27→**29 代**）+TARGETS_18pre1 新组（ru/nx/abi 断代禁复用 181，双件同数组）+A2Table18Pre1FamilyTest（98 槽对榫+跨组零钩+ASM 冒烟+专项钉，forClass 空数组教训首撞）+GuardTest 33→**35 闸**+run.ps1 47→**48 项全绿**；registry 33→35 JSON。遗留腿=两件活体窗+181 xpOrb 补钉。下一批=Alpha 带（T_1121/T_120/a1.0.3 基准 genspec；在库 a1.0.x/a1.1/a1.2 系）→Infdev 带。
- **L-17 Alpha a1.2 子带批（2026-11-28，五版转正+dump 模式新建，账入 a1.2.6.md §9）**：TinyAnchor 新增 **dump 模式**（硬编码表+GROUPS 反射转写→锚 JSON 形——老 B5 代锚 targets 段异构非 ops，genspec 输入改走内建表零手抄）。specA12=dump a1.2.0→genspec v1.2.0 tiny（39 槽+2 钩）+**手工修正 10 槽+2 钩+3 别名**（alpha 结构断代群：无 WorldInfo=六槽宿主改 World、无 BiomeGenBase=群系三槽 WorldChunkManager/MobSpawnerBase 顶替、Minecraft 不在 tiny=恒等类行补丁+bn/bd 降级直验、addStack/createExplosion/health 三别名）。**校准腿**=回灌 a1.2.0 PASS=60 与内建表逐槽全等+mob=ex 全等。**批跑七件 PASS=60 零 MISS 四钩全中**；带内断代=Entity lk→lu/lv/lw+pos 右移 aw-be+IProgress ph→ps/pt/pu+Gui mz→nj/nk/nl+World 直读面左移+mob 全表右移；a1.2.3 系四件互查全等。**mob=fb concrete 在册（与 beta 带 mob:null 断代反向）**；alpha 结构缺位 **14 op UNSUPPORTED 实钉**（TE 容器/sleep/XP/药水/饥饿/gamemode）；saveNullArgOk=null 禁假绿；explodeM DRIFT 采纳返回型断代。a1.2.6 交叉验证通过（vs 老 B5 锚 targets 面全中，老锚保留不覆盖）。转正=build123+derive123×3+build125 五表（29→**34 代**）+TARGETS_123（含 WORLD_CTOR）/TARGETS_125+A2Table12FamilyTest（61 槽+mob 专项+跨组零钩+ASM 冒烟+基线不回退）+GuardTest 35→**40 闸**+run.ps1 48→**49 项全绿**；registry 35→40 JSON。留案=a1.2.1_01/a1.2.2-1/-2/a1.2.3_05/a1.2.4_01 无 tiny 五件（负判决入测试）；a1.0.x/a1.1.x 子带后续批。下一批=Alpha a1.1/a1.0 子带（基准改 a1.1.2_01 dump）→Infdev 带。
- **L-18 Alpha a1.1 子带批（2026-11-28，三版转正，账入 a1.1.2_01.md §12）**：TinyAnchor dump a1.1.2_01→genspec v1.1.1 tiny 出 specA11（MCP 稳定名修正 7 槽），回灌校准逐槽全等+mob=ek 全等（产线自证）。批跑三件 **PASS=57 零 MISS 四钩全中**；a1.1.0-1/-2 互查全等=同映射两构建；a1.1.2 与 1121 全同形→**TARGETS_1121 钩组复用**。断代=a1.1.0 系 IProgress nt→nu（saveWorldDesc）+pig mu；a1.1.2=pig mv。**LOAD_WORLD 两参形 a(Lcn;String;)V ENTRY**（a1.2 起三参 EXIT，断代方向与 beta 带反向）；16 op UNSUPPORTED 实钉。转正=build110/derive1102/build112 三表（34→**37 代**）+TARGETS_110+GROUPS 三 id+A2Table11FamilyTest **264 checks**+GuardTest 40→**43 闸**+run.ps1 49→**50 项全绿**；registry 40→43 JSON。下一批=Infdev 带（基准 T_0618/T_0629/inf-20100624 dump+genspec；在库 inf jar 盘点）；a1.0.x 子带可选后续。
- **L-19 Infdev 带批（2026-11-28，十版转正=B5 运行时 JSON 路线，账入 campaign-ledger.md §10）**：**带判决=逐版独立混淆映射**（0607-0617-2 对 0618 锚 diff=12-13=setBlockM/healthF/saveWorldM/RUN_TICK 面，SlotVerify 继承死路同 b1.9-pre 带）。**tiny 双命名系**判决=0227-0625 retromcp game/* vs 0627-0630 src/*（简名一致）→TinyAnchor 四补丁（HOST_ALIAS genspec 宿主别名+resolveCls anchor 简名回退含 desc L 型+c 槽点斜杠规范化+mobs/IBA 回退）。产线=specInf（0618 dump+genspec，回灌 PASS=42 逐槽全等自证）+specInfB（0629 dump+手工修正 WI 五槽/spawnEntityInWorld/HUD 降级/giant）。批跑 11 件：五件 **PASS=42 零 MISS**；0624=既有活体件跳过（0625-1 互查 diff=0 同映射+0625-2 healthF 单槽 delta；SAVE=indirect a(La/b;)V 钉）；0627 **PASS=50**（vs 0629 diff=11 独立映射）；0630-1/-2 互查 diff=0（SAVE=fe.a(Ljd;)V+HUD=gl.a(**FZII**)V 双钩 javap 钉，0630 起 HUD 与后带同形）。转正=**10 件 mca-runtime-v1 运行时 JSON**（2502-2635B，零 Java 表，FingerprintLoader 自动入双索引）+A2TableInfdevFamilyTest **246 checks**+B5LoaderTest/GuardTest 清单 2→12 件/json 闸 43→53+run.ps1 50→**51 项全绿**。留案=早期段 0227-0420（0227 探针=钩三件 MISMATCH+EntityList 缺位+spawn float 断代）+无 tiny 件共 13 件；十件活体窗（status=draft）。下一批=Infdev 早期段（specInfA=0327 dump+钩手工）或 a1.0.x 子带。
- **L-20 Infdev 早期段批（2026-11-28，四版转正+六版断代留案，账入 campaign-ledger.md §11）**：specInfA=0327 dump+genspec 路线**改道**=specInfEarly（复用 specInf 0618 语义面+三别名注入 randomSeed/runTick/changeWorld2，零手工槽段——genspec 0327 基线 12 UNRES 教训=0618 语义面在早期 tiny 正查更全）。TinyAnchor 三补丁=genspec 基准缺钩跳过（0327 组无 LOAD_WORLD NPE 翻正）+anchor 钩段 n2/n3 别名与名唯一 HOOK-DRIFT 放宽（0327 changeWorld2 单参形采纳腿）+MOB_SIMPLE_ALT（0327 起 EntityTNT/EntityGiant 树改名）。批跑 11 件：**0413/0414/0415/0420 四件 PASS=42 零 MISS 四钩全中**（0413=0414、0415=0420 同形；断代腿 worldTime c→b/spawn 左移/HUD c/m→c/n）；0327 PASS=40 与硬编码基线对榫不重复转正；**0227-0325 六件=结构断代留案**（javap+可读树三腿=worldTime **int** %12000、spawn **float**、0313 setBlock 6 参 `(IIIIII)V`/0316 无名、saveWorld/seed/changeWorld tiny 无名、EntityList 缺位——B5 ops 语义面不承载，转正需 ops 代码适配批）。转正=4 件 mca-runtime-v1（2567B，blockClassG=a/a/b/x 注入）+A2TableInfdevEarlyTest **114 checks**+B5LoaderTest/GuardTest 清单 12→**16**/json 闸 53→**57**+run.ps1 51→**52 项全绿**；产线转正 37→**41 代**。遗留=四件活体窗+0227-0325 ops 适配批+0330 等无 tiny 件。下一批=a1.0.x 子带（specA11/A12 直移 v1.0.x tiny）或各带活体窗。
- **L-21 Alpha a1.0.x 子带批（2026-11-28，六版转正，账入 a1.0.3.md）**：在库 28 件/tiny 六件（v1.0.1_01/1.0.4/1.0.5/1.0.6_01/1.0.6_03/1.0.14-2）。产线=specA10（specA11 a1.1.2_01 基+三别名 setLocationAndAngles/options/notifyBlocksOfNeighborChange+**11 槽手工注入**=entityType/IInventory 三/TE 炉两/light6/Minecraft hud 三/WorldGenMinable——specA11 基=a1.1 结构缺位而 a1.0 带实有）。批跑六件 **PASS=67-68**（唯 a1.0.1_01 playerListF=树证结构缺位 null——World 无 playerEntities 仅 playerEntity）；带判决=逐版独立映射（a1.0.1_01 vs a1.0.3 同 fi 但字段布局已异）+**a1.0.6_01=6_03 全等**+断代腿 healthF au→z（1.0.4→1.0.5）/saveWorldDesc NBTBase 字母逐版 jl/jp/la/lx/nc/LOAD-RUN 宿主 av→ax→y→Minecraft 恒等名（1.0.6 起不混淆）。WORLD_CTOR javap 钉六件 ctor(File,String)V 全 public。**教训腿=provenance 311>MiniJson MAX_STRING 256=六件静默跳过**（B5LoaderTest 16≠22 暴露→缩 201 转正）。转正=6 件 mca-runtime-v1（3177-3280B，G3 五钩 mobs 9 键）+A2TableA10FamilyTest **191 checks**+B5LoaderTest/GuardTest 清单 16→**22**/json 闸 57→**63**+run.ps1 52→**53 项全绿**；产线转正 41→**47 代**。留案=a1.0.x 无 tiny 21 件+六件活体窗。下一批=a1.0.x 无 tiny 件 SlotVerify 旁证批或各带活体窗。
- **L-22 旁证改道批（2026-11-28，两判决+ops 适配一腿，账入 campaign-ledger.md §12）**：①a1.0.x 无 tiny 21 件 SlotVerify 旁证**死路判决**=a1.0.6 vs a1.0.5 字母断代实锤（World=cf 同但 MC 类 y→? 与 saveDesc la→lx 漂移；PASS=14/MISS=54），同 pre4/pre6 先例=留案（需 probe 工具或活体窗）。工具腿=SlotVerify EP 派生两回退（playerF/hudPlayerF 字段类型，a1.0 两参 LOAD 形主路塌）——保留=无害增强（b1.7.3 三参形主路不变）。②Infdev 0227-0325 六件=**WorldOps 类型自适应三腿转正**（getLongV/setLongV/getIntV/setIntV=field.getType 分支 long/int/float；int time %12000 树证+float spawn 系翻正；既有带零行为变化=run.ps1 53 项全绿+HookSnapshot 字节恒等）。javap 取证进度=setBlock/getBlock/getMeta/entityList/worldTime 部分字母命中，**saveWorld (Z)V 与 seed 六件全未命中**（存档走独立 writer 类+seed=Random 内嵌）=转正需 probe 工具批（jar 特征扫描定位宿主类，TinyAnchor 四模式不覆盖无 tiny 件），留案升级判决。下一批=probe 工具批（0227-0325+0330+a1.0.x 21 件+pre4/pre6 共用）或各带活体窗。
- **L-23 邻件旁证批（2026-11-28，三件死案实锤，无转正件）**：SlotVerify 邻版继承试点=**inf-20100617-3←0617-2 PASS=18/MISS=49、inf-20100330←0327 PASS=12/MISS=56、a1.0.5_01←a1.0.5 PASS=20/MISS=48**——三件全=逐版独立映射（字母断代实锤，同 b1.9-pre 带判决），继承路线收口=仅同映射对可用（6_01=6_03/pre3-1=pre3-2 先例）。工具腿=SlotVerify 三补丁（lw null 跳钩段 NPE 翻正×2：LOAD_WORLD 缺形+mobClasses dump 顶层/draft ops 内双源）。run.ps1 53 项全绿（补丁无回归）。**Infdev~Beta 带收口账**：Infdev 17 件转正+0227-0325/0330/0226 系留案（probe 批）、Alpha 15 件转正+a1.0.x 21 件/a1.2 5 件留案、Beta 全带+pre4/pre6 留案——留案集共同根因=无 tiny 且无同映射邻件，唯一无人值守路线=probe 工具批（jar 特征扫描）。
- **L-24 probe 工具批一腿（2026-11-28，Probe.java 建成+0316/0325 类名翻正+save 结构断代新证，账入 campaign-ledger.md §13）**：①probe=asm core visitor（ctor(File,String)V 腿+setBlock(IIII)Z/getBlock(III)I/NBT 单参 V 合取），留案集共用资产。②首用翻正=0316 World=**a/a.e**（setBlock=b）、0325 World=**a/a.g**（setBlock=a）——L-20 draft 的 a/a.f 系=tiny 派生走错宿主（0316/0325 SAVE JAR-MISMATCH 根因定位）。③save 结构断代新证=0316/0325 World 零 NBT 方法+零 File-ctor 类+AnvilWorldWriter 不存在=存档完全外部 writer 结构（类名待深取证）；0227/0313/0320/0321 四件 save=a(La/a/b;)V（writeToNBT 型）javap 命中=可转正路径在。判决维持=六件留案，后续=四件先行+0316/0325 writer 另案。
- **L-26 RC 带转正批（2026-11-29，四件转正+iframesF 翻案，账入 1.0.0-rc1.md；L-25=活体线批账在 README/verscan 未入本表，编号让位）**：1.0.0-rc1+rc2 三构建（1633/1649/1656，launcher ID=rc2-1/rc2-2）=TinyAnchor 直建终账（tiny=tools\retromcp zip 内 rc1/rc2 client.tiny；四件 SHA1 全对榫=4df7880d/9e04e60e/6a6b67d3/6e54fbe1）。**rc1=pre6 同映射带双路交叉**（pre6 无 tiny 结构匹配 vs rc1 tiny 正查——97 槽+四钩+Block=ns+龙 nh/agc 逐字母全等=pre6 表最强旁证）；**rc1→rc2 真漂移四槽**（zombie afx→afy 被 BlockFenceGate 占位/tnt adh→adi/PotionEffect ahs→aht/addEffectDesc=(Laht;)V）+派生钩面 zw→zx/agc→agd/**GuiIngame afq→afr**（TARGETS_100rc2 独立组；rc2 tiny×rc1 件 PASS=81=断代实锤）；**rc2 三构建同映射**（三方 ops+hooks+mobClasses 全等+三行 SHA1 独立=非字节 reupload，1649/1656=1350 式单源派生）。**iframesF 翻案=Y（本批核心新发现）**——rc1/rc2 tiny mh.heartsLife=Y:I+实 jar 七活读写位（attackEntityFrom i-frame 窗口同偏移 341/349/354）→pre6 断代①「查 Z 漏 Y」误判销案，invulnerable UNSUPPORTED→OK（b1.9-pre6.json+build19pre6 随案补钉；活体复测腿留 RC 活体批）。工具修复=TinyAnchor.parseTiny 恒等类行兼容（RC tiny `c\t真名\t` obf 列空=Minecraft 主类未混淆；split -1+deobf 回退——L-16 EMPTY-NAMED-CLASS 同族）。末地正名兑现（air=BlockEndPortalFrame/ais/ait/aiu/aiv/aiw+dy/fj/hm/ij，pre6 批「留 RC1 tiny 正名」账清）。转正=锚库 64→**68** 件+VersionRegistry 38→**42** 硬编码代+HookTargets 两组四 ID+A2TableRcFamilyTest **526 checks**（漂移钉+同映射等值+pre6 交叉+跨组零钩+ASM 冒烟）+GuardTest 64→68 闸+**run.ps1 53→54 项全绿**（本窗修 run.ps1 双 BOM 解析炸）。活体批用户指示暂挂（rc1 18 腿+invulnerable 复测+龙腿+末地 119 配方腿+rc2 差异腿）。下一批=RC 活体窗或 probe 工具批（0227-0325+无 tiny 留案集）。
- **L-27 Infdev 早期段六件调研批（2026-11-29，六腿全表+无存档时代实锤+L-24 save 判决翻案，账入 campaign-ledger.md §20）**：六件 SHA1 台账（0227≡1433/0325≡1640 同字节=索引已存档原始件；`.minecraft` 0227=513601B≠betacraft 原始件=以 betacraft 为权威；-1545=mod 还原品不收）。Probe 批跑+树双证=**六腿全表**（宿主 0227 e/0313 f/0316 e/0320-21 f/0325 g；0227 双候选翻案=a/a.f 系 ChunkProviderGenerate 诱饵；notify 腿=0227 a(IIII)Z 在位/0313 六参 a(IIIIII)V/0316 **缺位**/0320+ c(IIII)Z 与 0413 setBlockM=c 同形跨带旁证；time=int j/l、spawn=float、seed=rand 内嵌）。**L-24 翻案**：`a.a.b`=监听器接口（blockChanged+粒子+d()V）非 NBTBase，`a(La/a/b;)V`=addWorldAccess→「四件 save 命中可先行」误读撤销；原始字节串扫方法论错误（DEFLATE），解包常量池重扫=六件 level.dat/RandomSeed/SpawnX/world 全零（0327 阳性对照全中）→**六件全=无存档时代**，「0316/0325 外部 writer」同案翻正=writer 不存在。砍/恢复盘点（树探针）：0227 砍光/time/meta/entityList→0313 复光+昼夜+meta→0316 复实体（notify 未复）→0320 复 TileEntity→0325 unloaded 表+包移→0327 复存档。**转正判决=六件全不转正**（save/seed 槽结构缺位=B5 schema 强制非 null 不兼容，转正需 schema 能力面扩展批）。活体交接=外挂 level.dat 注入方案腿基础（seed=rand.setSeed/time int/spawn float/place 腿逐件在表），窗需用户批准。run.ps1 54 项全绿（零代码/表改动）。下一批=六件外挂注入活体窗（需批准）或 RC 活体窗（r5 挂起件）。
- **L-28 恢复面盘点批（2026-11-29，agent 功能恢复视角+姊妹仓四案引用，账入 campaign-ledger.md §21，纯账零改动）**：48 op 基线（0227≈22→0325≈35）上按恢复语义三档重估——A 档纯反射（notify 重建/EntityMap.entities 迭代/addEntity 三参形+构造器六件全在位免 NEW_CTOR/rand.setSeed/0227 playsound 异档/getlight float 换算）、B 档注入专批（存盘=level.dat 外挂 writer+IChunkProvider 换 q 字段=用户方案完全体）、C 档物理不可恢复（0227 Chunk=byte[] 单数组→meta/光无处安放；五 mob 叶类不存在；XP/饥饿/天气系=未发明）。**修正天花板 29/31/32/35/36**。姊妹仓三案冲击：0313/0316 y=127 光照冻结雷→place/dig 需 y≤126 版本闸；容器 NPE 案→0227~0316 游戏自身容器即死（被砍功能非 agent 无槽）、冶炼闭环六件不可达；0413/0414 放置 NPE 案→13 个 null-box id 人测腿必崩、agent ops 走 WorldOps 免疫。放置案 §7 版本表与 §20 六腿宿主**逐字吻合**=独立二背书。**Creative 子模块=记可行性不承诺实施（用户判决）**：残骸探针四版全中（playerController public 字段+isInTestMode+31 行壳+instanceof 闸健在），一阶零注入 allocateInstance（≤0414 `<init>` 被剥，GameModeSwitch 先例）拿瞬破/无冷却/无校验残壳特权；定性≠b1.8（飞行/伤害旁路/堆叠语义/取块/持久化五面物理不存在），二阶暂不做。下批取证点=tp setPosRotM 形制、0325 TE tick 面、registeredBlocksList 非空性。
- **L-29 外挂 0327 存档格式注入设计批（2026-11-29，六件无存档版本读写接入=取证+设计零代码，账入 campaign-ledger.md §22）**：①区块链六件全表——0227 **无 ICPI**（World.k=CPG a.a.f 直挂+**内部 Map chunk 缓存**）；0313+ q/u=ICPI e.a（0313 三腿含 a()V／0316 两腿／0320+ populate 腿 a(ICPI,II)V），LOSG=e.b 双槽缓存，**CPG 无缓存每次 new Chunk=原版编辑失忆**；Chunk 注入构造器 `public (World,byte[],II)V` **六件全在位**（0227=`(CPG,byte[])V`+key 形）；0325 CPG 包移 **a.a.a.b**。②**确定性判决（同日「世界级还是区块级」问修订定稿）**：六件噪声=**世界级对象**（CPG 构造 new Random() 无种子洗牌 Perlin 表，全区块复用）→原版裸行为跨会话不可复现；但 Random 构造后即弃、Perlin 状态封闭（permutations[512]+3 double）→**地形跨会话可复现**：48bit 种子枚举近乎免费（SeedBench 实测 6ms/枚、7 流合计 14ms）→**seed 主形态**（7×long≈56B 入 level.dat 扩展段，load 重放 private (Random,int) 构造器=0327 单 RandomSeed 同款简洁）+状态表回写降为校验/兜底——「隐式存档」不撤销改形态（seed/表+编辑日志），显式全量归档仍为 robust 基线；残余漂移=Math.random() 2% 花草（矿脉=逐 chunk setSeed 确定性）。0327 原生=CPG(World,long) 种子播种（public 构造器）；六件 private (Random,int) 在位=噪声替换腿另案。③Entity NBT 腿六件零命中（pos=double h/i/j 0227 即 double；玩家参照=World.b public）→Player=agent 自 schema。④codec=agent 自写最小 NBT（GZIP+十 tag，零混淆耦合；反射游戏类路线否决）；**真样对榫=用户指认 Attic World3**（level.dat 解压 402B+c.0.0.dat 82360B，键名与 0327 树源逐字全吻合=codec 验收锚在案）。⑤注入架构定稿：捕获=RUN_TICK 钩读 client.d.d（public theWorld 六件全同）；LOAD=0313+ **q 换 Proxy(ICPI)** 自有 HashMap 缓存（顺带治好双槽失忆）+Chunk public 构造器+NibbleArray 反射补腿（六件无 (byte[]) 构造器=0327 独有）；0227=CPG.h map 直塞；SAVE=遍历表序列化 Level/Data 复合；回灌=spawn float/time int/rand.setSeed+**噪声种子腿**（读 Perlin x/y/z double→2²² 枚举还原各流 seed（SeedBench 实测 6ms/枚、7 流 14ms）→7×long 入 level.dat 扩展段 MCA 键→load 重放 private (Random,int) 构造器换字段=地形逐位复现；全表回写降为校验/兜底）+**RandomSeed 对照面（用户判决）**：0327 原生 tag 恒写（主种子兼 rand 回灌源），派生制=七流由 `new Random(RandomSeed)` nextLong 导出（单 tag 决定地形=真 0327 语义）／捕获制=MCA 段另记枚举 Streams[7]；缺键分支禁止；**升级风险面（用户点破）**=未落盘区块按新版噪声生成→跨版本边界撕裂（同版本零风险；撕裂=代际事实非格式缺陷；RandomSeed 语义收窄为 schema+同版本复现对照；缓解=Origin 标记预警/预生成过渡环带/拼接世界定性）；写闸 y≤126+0227 零占位。六件能力矩阵成文（Blocks 全通／Data·光 0227 降级／TE 0320+／time 0227 不可／地形再生=状态表腿六件全可达）。转正影响=无（六件留案不变，本批=活体恢复线设计资产）；Indev 扩面=后续批（用户判决）；活体窗需批准未开。run.ps1 免跑（零代码/表改动；工作区 Beta/Alpha 带在途改动=他线不混提）。下一批=六件注入活体窗（需批准，codec 单测先行）或 RC 活体窗（r5 挂起件）。
- **L-30 mod 件旁证批（2026-11-29，saving-pre1 底座判决+同日翻案，账入 campaign-ledger.md §23，纯取证零代码）**：用户指认 `inf-20100227-saving-pre1.jar`（SHA1 737d23fd/221 class/saving-beta1/beta2 三件套）。**初版误判「0327 栈 port 进 0227」，用户追问后类表对账翻案=方向反**：**216/221 类与 0327 原件逐字节全等**，仅换 5 类（CPG/noise/Minecraft/GuiIngame/EntityPlayerSP=retromcp 真名重编译，noiseGen4/5/6+generateNoise 泄漏铁证）；mod CPG=**0227 地形反向移植**（6 噪声实例/13871 砖柱/Math.random 花草/无 341873128712L/**(World,long) 签名保留但 long 弃用**=new Random() 无种子坐进 0327 接线）。经验五条重写：①第三路线实物=0327 底座换生成器（5 类 vs 重建整套栈，省一数量级）；②**seed 面反面教材（最硬旁证）**——mod 连穿 seed 都没做=0227 地形配 0327 栈时 RandomSeed 纯装饰，我方「0227 地形+可复现」（捕获 Streams/派生真穿+噪声替换腿）=mod 没做到的增量；③0227 byte[] 地形装 0327 Chunk 格式实证（Blocks 直装+游戏自跑光零填充=§22 零占位判决同款）；④Entity NBT/TE/ICPI saveAll/NibbleArray(byte[]) **皆 0327 原生非 mod 回补**（初版回补清单撤销）；⑤映射纪律机制改写=mod 件映射是 **0327 映射**（非撞字母），§20 六腿表对 saving-* 不适用维持，测 mod 件用 0327 锚表。白捡=0327 CPG 仅 4 噪声实例（六件 6/7→代际差实锤，派生制流数按件钉）。**三件套演化链（收口）**：beta1（158b0e67/差异 8 类=最广，World 回补 0227 天色三 static+onRespawn+EntityPlayer）→beta2（451ef52f/差异 **2 类**=终态最窄，纯地形换体外围全回滚）；三件 CPG 地形指纹全同（0227 体+弃用 long）。判决=modder 试过时代面扩展最终只留地形换体→「六件全时代保真+存盘」生态位空白确认；实用腿=只要「可存盘 0227 地形世界」beta2 现成可用，要真时代仍只我方外挂路线。未验=三件可运行性。run.ps1 免跑。
- **L-31 GUI 存盘劫持腿（2026-11-29，账入 §24，纯取证）**：用户问劫持 Save file.../五存档位（非指令）。判决=**可**：六件 pause 菜单 `c.b` 恒含 "Save level.."→`c.o` GuiSaveLevel（Indev 五槽+Save file... AWT FileDialog 原封）→`client.f` PlayerLoader→`a.a.a.a()V`=**活体 no-op 空壳**（进度文案+NBT 即弃，不崩，仅留 0 字节文件）；0327 反而删了整套=六件专属劫持面。正腿=ASM 钩 actionPerformed id==2→submit 外部 writer 排队 tick 边界（EDT 只取路径，保存本体回游戏线程）；反射改按钮文案=半腿（点击行为仍 no-op）。价值=第四触发通道（时代原生 UX 存盘入口），与 §22 共用落盘核心。**同日深查修正（用户点破名称页+树 jar 双验）**：五槽=Indev 中央服务器槽（`c.e` 线程 GET `listmaps.jsp?user=`，服务器死→按钮 0-4 永 hidden→命名页正常 UI 不可达）；命名页 `c.p` 独立第二死点（Save=dead `name.trim()`+关屏，但 64 字符白名单输入 UI 全活）；load 屏 `setLevel(null)`=崩溃雷勿碰；**"Save file..." 弃用**（单文件语义≠0327 目录制）。劫持定稿=反射直开 `c.p` 或钩 id==2 换屏+钩 `c.p.actionPerformed` id==0 读 `name`→作世界名（Windows 非法字符清洗）→**beta1.3 才回归的自定义名 UX 在六件死栈完整幸存，生态位比 0327 原生 World1-5 更强**。**LOAD 侧判决（用户再点破：folder 驱动五槽不如 FIXED NAME）**：0327 原生=World1-5 硬循环+getWorldNBTTag 存在性（确定性零枚举）；folder 枚举三硬伤=共享 saves 捞他生态件（.attic 里 World2/World3 同目录，level.dat 过滤不够）/五槽无滚动溢出/清洗不可逆需 MCA.Title 回环。定稿=**load 采 FIXED NAME World1-5**，占用链=level.dat 可读+MCA.Origin（本代正常/他代或无标=撕裂预警/冲突永不覆盖，分配只取空槽或本代槽）；自定义名降级=归档导出命名腿（CLI 复制 WorldN→<名>/或 zip）+可选 Title 装饰。**劫持 v3+session 判决（同日三查）**：GuiNameLevel 随 FIXED NAME **全废**（唯一消费者 c.o.openLevel(int) 一并钩掉），劫持点收进 c.o/c.e 本屏=五槽死 UI 用 `setLevels` 假数据复活为固定名选择器（updateScreen 游戏线程喂，避原网络线程竞态）+钩 openLevel(int) 双屏分接 save/load+button[5] 双 file 腿隐藏（setLevel(null) 雷连带拆）；**Save/Load 按钮禁用单条件=`session==null` 确认**（六件树全同+0227 字节码 ifnonnull/ifnull 双守卫复核；launcher 带 username=天然可点）。**写档进度屏（四查，用户点破）**："Writing.." 串=Classic/Indev `LevelLoader.save()` 原生、Infdev 六件串死（零命中）但**渲染器 `client.a` 七件恒定字母全活**（dirt 底+双行字+Display.update 同步自绘；tiny loadingScreen 字段互证）→v3 补正=槽点击关屏回游戏；实例零构造（loadingScreen 字段初始化器直建，串由 agent 常量池作实参传入，目标池存废无关）；**节奏=单次 drain 内跑完 save 循环每 N 区块刷一次**（立即模式渲染器，多 tick 会被盖屏闪烁，Indev 原生即阻塞循环内刷）=时代原生进度 UX 白捡。**0327 进度屏对照（五查）**：0327 client.a 带真条 setTitle/setText/setProgress(int)（灰轨绿填；类内混 NbtIo 静态=retromcp 合并名）但**原生仅 load 侧 changeWorld1 用**（"Loading level"/"Loading chunks"），save 静默无屏；**采择六查修正=0327 侧 save 保真形制是静默**（初版「配原生条非穿越」作废——bar-for-save 是 0624 语义，Notch 没错）；六件侧 Writing 文字屏=Indev 形制回魂（GUI 本为 Indev 遗留）+可选复刻条腿（记可行性）。**进度 UX 三时代图（六查，用户判决）**：0227-0325=Create! 马上进世界（client.a 无条无预热）；0327=空槽先进 Generate Level 条屏（changeWorld1）再进世界、save 静默退标题；0624=Save and quit 复用 Generate Level 屏（**八查修正：存盘进度屏自此才有，条仍未上 save**）。**条谱系七查+三动词八查总表（用户两轮点破）**：条=祖传非后代——Classic 0.30 setLoadingProgress 几何全同版→Indev 三腿但**条=Generate 专属**（驱动仅 LevelGenerator L663；EntityRenderer 那串复核=等距大截图管线假阳性已剔；Save/Load 皆 -1 无条）→六件条腿整删（与懒生成自洽）→0327 setProgress 还魂（空槽 load-or-create 与 Load 融合同走 changeWorld1 同条；save 静默）→0624 **三动词共屏但 save 借屏不借条**（"Saving chunks" 纯字自驱；条=Generate L915 961 预热+Load LOSG L176）。定稿：六件 save=Writing 纯字（Indev 形制，与 0624 save 同规）；load 配条=时代合法位走复刻腿。**条腿终审九查=不值得，维持 Indev 复用线**：load/save 皆 1-3 秒级（条为数十秒 genLayer 而设，秒级=残影；Indev 存盘单文件也正因秒级纯字）+条在六件本不存在（复刻=手绘从未有过的像素，破「只用引擎画布」线）+成本已降（树全齐 tiny 机械反查）但低成本≠有收益；挂起条件=>5s 相位（预生成环带/超大归档/Indev 扩面）再启用。附带翻案：**0321 树存在**（§20 待查结案，六件树全齐）。**0624 末层十一查收口（用户「再一层差异比较」）**：0624 save=**借屏且借条**翻案（saveChunks 预数 needsSaving 得分母+每 10 块 setLoadingProgress=条首次上 save 侧、宿主第三形"运行时预数"）；Load 条归属修正（八查表 LOSG L176 实为 saveChunks 内腿，真 load 条=preloadWorld 961 箍新建/载入/respawn 共用、逐块粒度+20ms 节流）；九查④「agent 记账条=借引擎壳非历史用法」**翻案**——0624 saveChunks 即直系先例，我方 drain 预数条=0624 语义时代合法；终审不翻（不值得维持），理由收敛量级单维，>5s 复活形制钉死=预数制；全谱系规律「条随有界循环、字随无界段」Classic→0624 成立，六件=处处无有界阶段的缺席方。run.ps1 免跑。
- **L-32 六件 entity 恢复腿 jar 实锤批（2026-11-29，账入 campaign-ledger.md §25，纯取证零代码）**：用户点破「构造器需 javap 核，可读树有 patch」→六件实 jar javap 全量转储复核，**树高估实锤**：0227/0313 叶 mob 构造器（EntityPig(World) 等 12 类）**实 jar 零命中**（NMS 剥未引用成员，类因 RenderManager 引用存活），0316+ 六叶恢复**但 Giant `a.c.a.a` 六件全缺（同日修正二）**。**六件恒定在位**：Entity=a.c.b（public (World)V+onUpdate=j()V 恒定字母）、五级基类（Living/Mob/Creature/Animal/Player）(World)V 全在位、RenderManager=client.a.a.i 单例+Map 全在位、Item/TNT/Arrow/particle 构造器全在位。**断代表**：EntityMap=0227 a.a.h/0313 a.a.g（public List[] 网格，0316+ 被 loadedEntityList 取代）；spawnEntityInWorld=0316+ public final a(Entity)V 四件全中（0227/0313 零）；引擎 tick 循环=0316+ 在位（0227/0313 只 tick 玩家）；renderEntities=0227 活（调用点 client.a.d 实锤）/**0313 字节码死闸**（ifnonnull→return 恒假=树 ==null&&!=null 编译形）/0316+ 活。**方案判决**：0316+ 四件=A 档纯反射（new+spawn+引擎自 tick 自渲染零注入）；0227/0313=B 档三腿（EntityMap.d 网格直塞+RUN_TICK 钩内 agent 调 j()V tick+0227 原生可见/0313 默认不可见为时代保真、开闸=可选 ASM 腿记不承诺）；叶构造器复原=**GIANT_CTOR 先例主案**（合成 (World)V 单行 super 委托+agent 手置 width/height/hearts，allocateInstance 降兜底）；EntityList 注册表不复原（agent 自持映射）；持久化=agent schema（§22③重申）。**优先级判决（用户问先做哪个）**：第一批=**A 档 entity ops 批（0316+ 四件）∥ codec 单测（离线）**并行（entity 档=ops 面最大缺口+同活体窗；codec=save 线门），B 档 save 注入主线随后，0227/0313 entity B 档第三档（收益 2/6 件+0313 无渲染+基类 mob 兜演示面）。**同日修正（用户点破）**：0227 renderEntities=**腿活源死**（entityGrid 全树零写入、玩家不入格→原生零实体可见含玩家本体，F5=空景；初判「原生可见」作废）——净影响正向：渲染链完整，agent 网格直塞=首个写入方**零注入即得可见**；0313=源闸双死，B 档排序不变。**同日修正二（用户点破「0227~0414 Giant 构造器一直缺席，这里你没查」）**：初判「0316+ 十二类全在位」数错对象——a.c.a 组仅 b/c/d/e/f 命中，**Giant `a.c.a.a` 六件零命中**（与 §18 0413/0414 合成案底+§19 0415 回归连成七段一致曲线：0227~0414 全程缺席、0415+ 才回归）；giant spawn **无条件走 GIANT_CTOR 合成腿**（A 档四件亦然）+h=200 手置（§19 合成体 h=20 vs 原生 h=200 对照锚）；教训=命中数≠类全存，叶类断代逐字母点名。**同日修正三（用户两问实证，全量 javap -c）**：①0227/0313 实体 tick 缺席坐实=全 jar onUpdate 调用位仅玩家单腿无循环（mob 造出永不动，物理亦在 onUpdate 内）；②**onUpdate 字母断代翻案（高危）**：0227/0313/0316=`a_()`、0320+=`b_()`，`j()` 六件恒=setEntityDead 置位器——初判「j()=onUpdate 恒定」作废，B 档 tick 腿照 j() 写=进世界即杀；③**掉落物不生成=Entity 侧插入 API 缺席实证（用户假设证实）**：0227 EntityItem 构造器+六处构造点全存活但构造后置 pickupDelay 即 dead store 弃置（World 插入腿被剥致调用方平铺成死存储），0316 同位点后接 `World.a(Entity)V`=链全——0227 掉落物恢复=零注入（构造+入格+tick=Notch 原腿复活）。run.ps1 免跑。
- **L-33 EntityMob 不可见时代判决（2026-11-30，账入 §26+§25 修正四，mod+活体+jar 三方互证）**：姊妹仓首轮方向错，用户自制 mod（`inf-20100316-hidden.jar`，diff 原 0316 仅 3 类）把不渲染实体丢进箭调试列定靶=**`a.c.a.e`**；0327 活体（agent 通道 z1-z6）spawn kind=mob（=a.c.c）可见不攻击=**EntityCreature**（§25 字母对调修正：链=Living←**Creature(a.c.c)**←**Mob(a.c.a.e)**←叶，表 mobBase 备注原正确）。锅=**Notch 查找表设计盲区**：entityRenderMap 五件（0316~0420）Mob/Creature 均不注册+`getEntityRenderObject` **一层回退即止**（Mob→Creature=null→静默跳过=不可见但全活）；**0607 递归回退**（invokespecial 自调用@29 爬到 Living 命中=biped）=「0607 恢复」真凶（vanilla 从不裸生成 Mob，bug 未暴露，递归化顺带覆盖）。时代范围=0316~0420 可造可 tick 不可见；0227/0313 三重死无从观察；叶类全程不受影响。ops 影响=spawn kind 语义修正（现 "mob"=Creature；Mob 基类 kind 若加=时代保真不可见属正确行为，可见性增强腿记不承诺）；§25 方案链复核不受影响（A 档演示用叶类+Creature）。附带再证：用户 mod 给 giant `a.c.a.a` 补构造器=giant 0227~0414 持久缺席实证+1。**同日补记**：EntityMonster=同层改名非新类（Mob 0227~0316→Monster 0327~0420→Mob 0607+，字母 `a.c.a.e` 恒定，retromcp 改名波同 §10/§11 案底；0607 恢复命名面与渲染面巧合同批）；`a.c.a.a`=Giant 非 Monster（树双对榫+§18 活体）；0413/0414 Creature/Mob 构造器均在位=持久缺席名单维持 Giant 独缺；kind 提案留案=加 `"monster"`→`a.c.a.e`（0327~0420 不可见但全活=历史演示件，现 "mob" 名实错位随实现批正名）。**案 B 收编**：姊妹仓独立收敛同判决+wiki 逐字锚（0607 "Monsters now use the player model and texture. Before this version, they were invisible."）+EntityList strMap 实 jar 对榫（`"Mob"→Living` 命名化石/`"Monster"→a.c.a.e` 恒两版；0316「新增」=注册串非类层）。run.ps1 免跑。
- **L-34 A档entity落地+codec批（2026-11-30，账入 §27，无人值守窗无活测）**：四件运行时指纹 `inf-20100316/0320/0321/0325.json`（mca-runtime-v1 实体面部分画像+三钩 RUN_TICK/LOAD_WORLD/GIANT_CTOR+mobs 11 键 monster/creature 正名落地；提交=41642e4）。翻案腿：**pos=g/h/i**（§22③ h/i/j 证伪，setPosRot 体实锤）；**0316 World=a.a.e**（0313-0325 a.a.f 账对 0316 不成立）；**0321 runTick=f→g 漂移**（新增 e() 挤位，run()@1464→g 实锤）；**EntityList 缺席三证（0316~0327 全代无）**→§26 收编④「0316 新增注册串」证伪，首现代=0413（a.c.e 双 static Map 实锤），0316~0327 命名=entityTypeM=p 基类 null 落 simpleName（时代保真）；捕获腿=LOAD_WORLD `a(World)V` 单参 setter（四件无 saveWorld，SAVE_WORLD 钩不可挂）。A2TableInfdevEntityTest 189 checks，清单闸 22→26/json 68→72，RegistryEquals 0327 mobs 9→11（kind 正名同步）。**codec 批**（提交=d9d924a）：agent 侧 `NbtCodec`（TAG 0-11+GZIP+Root 三段保真，零依赖）——真盘 World3 抓出**空表型字节=1 非 0**（Inventory/TileEntities 盘上 `01 00000000`）→NbtList 保型载体；**字节恒等判据=载荷段**（gzip 头 OS=0xFF 异源，文件级不可求）；**根名钉正**=两件根名恒=""，"Data"/"Level" 系根下子件名（§1/§9「根 Level」混账修正）；level 354B/chunk **82360B 恒等**+键名型别全中，NbtCodecTest 64 checks。run.ps1 **56/56 GREEN**。待活体窗：四件五腿（spawn 含 Monster 隐形=案 B 预期观察/entitylist/kill/tp/giant+h=200 手置）；codec→B 档外挂 save 线收口。
- **L-35 静态面三件套批（2026-11-30，账入 §28，无人值守续窗无活测）**：**① kind 正名 sweep**（提交=39119cf）——G2 十二件逐件 javap 实锤 a.c.c/a.c.a.e 链在位补 mob/monster 键（0624 只补 monster）；G3 三件单字母链四层同形（Living 层双证=healthF 声明位+`"Mob"` 注册化石）0627=hf/gj、0630 两件=hn/gr；**0629 表 mob=gl→hh 改钉案底**（原「无 Creature 层」证伪，hh=EntityCreature 层实锤；spawn kind=mob 活体行为变化待冒烟窗）；FakeOps0629Test 双降级+假类补 hh。**② candidate 审计**（提交=c4d4ce6）——六件锚实测 22 槽（前账 23 系截断行误计）jar 全在库 sha1 全对榫，逐槽 javap **22/22 全升 confirmed 无待件无 rejected**；消费面不变（0618 itemClass/0629 setBlockSilent 转正仍不消费）；provenance L35-audit 注记+三测试断言同步。**③ 0227/0313 部分画像**（提交=a14dc84）——两件 draft 运行时 JSON（World=a.a.e/a.a.f 旧账钉死；**entityTypeM=o 断代新账**非 0316 代 p；playerF=b=client.d a(World)V@146/196 赋值 runtime client.g.a 与 0618 同形；RUN_TICK f()V run@1397/1411；三重死负腿 spawn/dead/list/save 全 null 响亮；mobs 10 键串锚自验 bow/fuse/sheep/pig/smoke+spider a()Entity 形制）；新对榫件 A2TableInfdevProtoTest；清单闸 26→28/json 72→74。run.ps1 **57/57 GREEN**。
- **L-36 monster 腿活体收口（2026-11-30 活测窗，账入 §29）**：agent jar 重建（21:05:57 含 L-35 全量 74 JSON）后双版实弹——**0327** spawn monster=实体在册 h=20+AI 漂移+玩家受击但**屏幕无模型=案 B 隐形实锤**（0316~0420 时代保真定案）；**0607** spawn monster=**可见玩家模型+char.png 纹理截图实锤**（Steve 青衫紫裤，HUD javaagents 双挂=接管在位；wiki 0607 行逐字命中=递归回退 RenderLiving+ModelBiped 定案）；对照 mob 腿 0327 可见（d997be2 判决活体追认）。kind 语义全链闭环。续测 0629（L-35 批一改钉冒烟 PASS）：spawn mob→`hh[h=10]`（Creature 默认血=hh 改钉活体生效，名显 hh=串表无条目 simpleName 回退）+spawn monster→`Monster[h=20]`，截图双可见皆玩家模型（0607+ 递归回退时代同形制）。仍挂：四件五腿（tp/kill/giant；**0321/0325 暂缓**——0325 待性能修复模块、0321 待砍 "Session Conflict!" 无效检测小模块，用户指示）、0227/0313 双钩冒烟、B 档外挂 save。
- **L-37 0316/0320 五腿活体批（2026-11-30，账入 §30）**：两件 status fingerprint→live+provenance 重写；五腿全 PASS（pig 可见+摔伤物理、giant GIANT_CTOR 合成腿 6x 可见 h=20=§19 锚复验、kill 置位冻尸不扫=时代保真新案+era 写侧必带顶层 save=false、tp、entitylist）。**新案判决：entityTypeM=p=纹理 getter 非名法**（pig=/mob/pig.png 实锤，旧账 simpleName 作废，键保留=断代件纹理串区分度优于混淆单字母）。事故两笔入戒：provenance 超 256 串闸致 loadAll 静默跳件（B5 闸抓获即修）；run.ps1 首行 BOM×4 噪声串染致解析炸（剥回单 BOM，他线噪声首次波及测试工装）。run.ps1 **57/57 GREEN**。
- **L-38 0321 Session Conflict 屏蔽模块（2026-11-30，账入 §31）**：姊妹案卷定案（jar 模式 session 恒 null→心跳 b() NPE 被吞→租约 E 永冻→6000 tick 必弹+渲染停摆，窗口=0321 单版）。模块=**本地续租**：新 hookId SESSION_PING 挂 `client.d.b(d)V@0x1008` ENTRY，注入 `E=ticksRan`（ops 新面 sessionLeaseF=E/sessionTicksF=K 表驱动，仅 0321 钉）；异常一次响亮永久静默降级。五件落地+假 client.d 织入端到端无头锤（E==777）；256 串闸再犯即剪（B5 两次抓获）。run.ps1 **57/57 GREEN**。活体定谳 PASS：真 jar HOOKED+`SESSION_PING first E=1859`+原版必弹闸 tick7859 无弹跑到 12513（超闸 233s）+用户目视无冲突屏；五腿回补全 PASS（§31 追账）；0321 status→live。
- **L-39/L-40 0227/0313 活体定谳+方块面补闸（2026-11-30，账入 §32）**：L-39=e28c794（getblock NPE→require 三刀，gateLoud 无头腿 95 checks）；L-40=启动面（0227≡-1433 同物 sha 锤、远端 404 走缓存件）+双钩真 jar strict-match 全过+**WORLD_CREATED a.a.e@6eea/a.a.f@b4dad 断代字母活体实锤**+gp/tp/look 正腿+负腿五连响亮（补闸活体复验 getblock/getmeta=UNSUPPORTED）。两件 draft→live，provenance 236/218 合规。run.ps1 **57/57 GREEN（60 checks）**。仍挂：0325 性能模块（等姊妹仓案）、B 档外挂 save。
- **L-41 0227 容器 NPE 补登+0325 案收编+恢复线盘点（2026-11-30，账入 §33，纯账零代码）**：①0227 活体窗右键箱子/熔炉=NPE 即退**补登**（launcher exit=-1+TICK 8420 连续=点击触发；栈在 LWJGL 控制台仅目证）=姊妹仓容器案 §0 矩阵 0227 行**首次活体实锤**（箱子=GuiChest 构造期/熔炉=首帧 GuiContainer L45，TileEntity 链被剥=被砍功能非 agent 无槽）；0313/0316 行余腿待各自窗。②0325 案收编（模块不做，用户判决）：歧义四条待活体裁定（fps 量级/日落崩溃异常型/树下花证词矛盾/1545 洞穴不可恢复只记），0325 活体窗随附腿清单入账（实体堆积曲线+黄昏拨时+卡顿计时+TE tick 面）。③恢复线总盘点：已落地=0316+ 五腿/session 模块/0227-0313 双钩 player 面；未落地 A 档=notify 重建/playsound 异档/getlight/seed/实体命名表；未落地 B 档=0227/0313 entity 三腿/外挂 save（最后）/**y≤126 写闸（实锤 WorldOps 无闸，place/dig 接入前必补）**。run.ps1 免跑。
- **L-42 y≤126 光照冻结写闸（2026-11-30，账入 §34）**：姊妹冻结案钉窗=0313~0316（0320 双闸修复、0321+ 守势、0227 无光照无链；机理=Chunk.setBlockID 无条件入队→Block 光虚拟层永真失配无限再入队→主循环第一句 updatingLighting 永挂，触发域含放置与破坏）。落地=VersionTable 新槽 `Integer writeYMax`（null=不闸）+WorldOps `gateWriteY` 置 setBlock helper 首行**先于 require**（安全否决优先；写腿全汇单刀全覆盖；读面不闸）+0313/0316 两件钉 126（provenance 242/245 先量后写，0316 初稿 257 即剪）。无头腿：ProtoTest 95→99（表对榫+0227 无闸负腿）、EntityTest 189→198（行为双腿 y127=REJECTED 带冻结串/y126=UNSUPPORTED 带槽名）。run.ps1 **57/57 GREEN**。环境假案入戒：工具会话直调 run.ps1 两次 56 行假红（javac unchecked 注释常年不触发 Stop 抛，子进程 -File 全绿）=宿主 stderr 合并假象——**闸红先子进程复跑再定罪**。边界注：y=0 地底虚拟层镜像嫌疑案未定谳不扩闸，记姊妹案补查腿。仍挂更新：A 档 notify/playsound/getlight、B 档 0227/0313 entity 三腿、0325 活体随附腿、B 档 save（最后）。
- **L-43 0313/0316 方块面转正（2026-11-30，账入 §35，notify 自建实锤翻 §20 案）**：实 jar javap -c 双证=两件 `b(IIII)Z` 体逐字节同形且**自带通知**（chunk.setBlockID 写+p/worldAccesses 循环 a/a.b.a(III)V 渲染标记+布尔返回）；六参 `a(IIIIII)V`=纯广播不写块=§20 六腿表树名误读（教训=L-32 对偶：签名面对≠体义对，notify 结论必 -c 复核）。**§21"手工 notify 另腿"方案作废，WorldOps 零代码**=纯 JSON 转正（两件 getBlockM=a/setBlockM=b/getMetaM=d；光照由 setBlockID 自动入队免 light6 腿；y≤126 闸在位封雷）。provenance 252/250 先量后写（316 初稿 260 即剪=256 闸第四次在岗）。无头腿：ProtoTest 99→102（0313 钉值三腿+0227 null 维持）、EntityTest（0316 条件钉+余三件 null+y=126 腿翻面=过闸抵 invoke）；首跑一红=旧 getBlockM null 断言撞新钉→条件块。run.ps1 **57/57 GREEN**。0313 活体四腿全中收口：place 立现/dig 立消（自通知活锤）、y=127 REJECTED（写闸活锤）、getmeta/dig+getblock 通；新坑=**save 标志在信封层非 args**+outbox 残留须换 id。用户点名 **HUD 缺口登记**：0227~0325 六件 hud 槽零钉（在钉带=0327 起）→下批 HUD 六件审计（预期多数 hudXyzPaint=false 表态件）。0227/0320+ 方块面=另批。
- **L-44 HUD 六件审计（2026-11-30，账入 §36，全链转正翻 §35"表态件"预期）**：三态判定=六件**全链可钉**——era 链完整（GuiIngame=`c.l a(F)V` 0x0011 单参 ctor+门 `d:Z`@**1035** 六件同偏移体义实锤+链 f/n/w/d），且 `hudXyzPaint=false` 语义=原版自带坐标面免做（a1.2.3 边界线专用），Infdev 钉 false=语义错→正确形制=0327 原生形（链钉全+null=绘制）。**字母漂移实锤**：era fontRenderer=n/settings=w ≠ 0327 默认 m/u（0327 jar 对照 m=FontRenderer/u=client.o），不显式钉=静默 HUD_HOOK_DISABLED。落地=六件 JSON ops 四槽+hooks HUD_RENDER（零代码，装载器 Boolean/白名单原生）；provenance 249~256 先量后写（余量不足→压缩旧措辞腾位，历史标记全保留）。无头腿：ProtoTest 102→111、EntityTest 200→214（链钉+钩数+1+织入四字段对榫+c/m 隔离零）。run.ps1 **57/57 GREEN**。仍挂：六件 HUD 活体随附腿（下窗 P 键目视）、0227/0320+ 方块面、playsound/getlight/seed/实体命名表/entity 三腿/B 档 save（最后）。
- **L-45 era↔0327 Chunk 同构取证（2026-12-01，账入 §38，外挂 save 案门票）**：树面先行+逐件 jar `javap -c` 双证（L-32 纪律在岗）。判决=**0313~0325 五件 Chunk 与 0327 内存布局同构**（idx=x<<11|z<<7|y 七件字节码同形、NibbleArray len>>1/低高 nibble 同形、heightMap byte[256]/blocks byte[32768]、容器 Chunk[1024] 环数组 slot=x&31|(z&31)<<5；Chunk 字母六件=a.a.e.d，0227=a.a.c 裸骨架）。**era 落盘面零路径**=IChunkProvider 无 saveChunks、Chunk 无 isModified/NBT 腿、World 构造无 File→外挂 save 只能离线组装（路线成立）。0327 写侧模板锤死：GZIP(DataOutputStream)；level.dat Data{RandomSeed,SpawnX/Y/Z,Time,SizeOnDisk,LastPlayed,Player}；散件 Level{xPos,zPos,LastUpdate(J=worldTime tick),Blocks,Data,SkyLight,BlockLight,HeightMap,TileEntities} 零附加键。**新坑**：散件目录=`b36(x&63)/b36(z&63)`（掩码在目录腿）——ChunkExport.chunkFile 未掩码=|coord|≥32/负坐标读假阴性，待判修。换算账：era time=int %24000（前记 12000 修正）、era spawn float→int 维持；seed=World 无字段仅"不可直读"，**恢复腿=§22 L274 Perlin 三 double 2²² 枚举还原 48bit 流 seed**（RandomSeed 恒写按 L275 两制判决，勿写"填任意"）。
- **L-46 B 档外挂 save 实现批（2026-12-01，账入 §39，era 六件 saveexport+SaveAssemble 两件套落地）**：§38/§39 钉表基础上全链实现。①**era 六件容器面逐件 javap 双证补全**（NibbleArray 归属=0327 写侧 ldc↔getfield 对榫+era b(III)I/AIR-SOLID 光腿同形验证；0313 字母平移一位；0227 Map 键 a=x/b=z 锤）；②**VersionTable 十二新槽**（providerF/chunkArrayF/chunkMapF/chunkBlocksF/chunkDataF/chunkSkyF/chunkBlockLightF/chunkHeightF/chunkNibbleF/chunkPosXF/chunkPosZF/chunkIsAtM）+六件 JSON 转正（ops+worldTimeF/spawnXF/Y/Z 同批钉——顺带解锁 era settime/setspawn=L-22 自适应腿既有设计兑现；provenance 六串 243~256 先量后写，0227/0313 旧措辞压缩腾位）；③**resolve public 腿翻案**：era worldTime=private int，旧 `wc.getField` 只认 public=钉槽即 NoSuchField 连坐整块 resolve→全 ops 死；改 `declaredField` 声明链解析（0327 public 腿等价零变化，无头全绿背书）；④**agent 腿**=setBlock 单刀记 DIRTY_CHUNKS（TreeSet 确定性序，仅游戏线程，resolve 跨代清账）+新 op `saveexport([dirty])`（枚举环数组/Map→slot↔坐标+isAtLocation 双校验→五数组 RLE，编码与 ChunkExport 逐键同形；0227 单 blocks；dirtyMissing 驱逐交叉账）；⑤**storage 腿**=新 CLI `SaveAssemble <worldDir> <export.json> <seed>`（seed 必传=RandomSeed 勿填任意闸；level.dat+散件 §38 模板 LinkedHashMap 键序；0227 四键模板=§39 读侧兜底背书；内置迷你 JSON 解析子集）；⑥**无头腿**=StorageTest 往返（组装→ChunkExport 读回 RLE 串逐键全等+level.dat 键集+0227 四键+总长响亮拒）61→**82 checks**；两 A2TableInfdev 测试旧 worldTimeF/spawnXF null 负腿翻正为钉值腿。run.ps1 **57/57 GREEN**。**⑥活体实弹同窗续批（用户批准）**：0313 起窗 place 四腿+saveexport 全量 9.6MB/986 件/零槽冲突+dirty 腿 17KB 正确+getblocks 交叉逐点吻合；离线组装→ChunkExport 读回五数组全等。**0327 实载两崩两修新案底**：缺 Player 进界 IOOBE（§38"可缺"读侧翻案=必合成）+Pos 型 Float→**Double**（0327 迁 double 坐标，CCE 锤）；**0327 选择界面只认固定槽 World1~5**（无 Name 键，交付=拷空槽）。用户目视标记柱+火把齐全=**B 档外挂 save 端到端成立**。仍挂：坐标走查抽查腿、Classic 带回扩（纪律 15）、Indev 带回扩（高仿重区）、T 键 Chat 恢复。
- **L-47 saveimport 兑现批（2026-12-01，账入 §39⑧，§22⑤ LOAD 腿落地=era 自读自写闭环）**：用户点破"无存档时代自读自写未做"→翻对话记录对榫 §22⑤ 注入架构定稿（Proxy ICPI+磁盘读+回灌腿）→新 op `saveimport(dir)` 兑现：**读 0327 格式世界目录**（MAX_FILE=4096 实锤命令通道装不下 17KB 单件=磁盘读唯一解）→`Chunk(World,byte[],II)`+`NibbleArray(int)`+反射写 private byte[]（六件无 (byte[]) 构造器）五数组回灌→**provider 换 Proxy(ICPI)**（b(II) 缓存优先/miss 调原 LOSG 入缓存=治失忆；a(II)Z 命中或委托；余腿纯委托；(II)+返回型分派零新表槽，ICPI=providerF.getType() 免钉）→setTime/setSpawn 回灌。**两坑两修**：era 混淆类包私有（public 成员≠可访问）=ctor setAccessible 三处+Proxy 委托腿按实现类解析；saveexport 取序=**缓存优先**（首跑 diff=774 实锤环上被遮蔽旧件不可当账，改后 **diff=0**）。**活体闭环（0313 新会话）**：import 986/986 零跳过→getblocks 标记柱原样 `9:1|0:1|1:1|4:1|50:1|0:4`→再导出 986 件逐键全等→**用户目视柱+火把在位**。附带案底=268435455=-1>>>4 游戏负坐标怪癖三段自洽透传。仍挂：0227 CPG.h map 直塞腿（本批响亮 UNSUPPORTED 负腿在位）、噪声种子腿（Perlin 2²² 枚举，RandomSeed 暂只记账回显）、坐标走查抽查腿、Classic 带回扩（纪律 15）、Indev 带回扩、T 键 Chat 恢复。run.ps1 **57/57 GREEN**（取序修复后复跑）。
- **L-48a 脏件保留腿（2026-12-01，账入 §39⑨，save 线高危点收口）**：用户点破=懒生成下走过/改过的 chunk 被 LOSG 环数组覆盖即永失（dirtyMissing 只能宣告）。零新钩两刀：**装闸全扫** `retainRingDirty`（saveimport 首次装 Proxy 前扫环，已脏未缓存件五数组引用接管入 `RETAINED` TreeMap）+**miss 驱逐抓件** `retainEvicted`（ProviderHandler b(II) 委托前查即将覆盖槽旧件，脏且未缓存未保留→快照；Proxy 会话内后装脏件必经 setBlock 已入缓存，本腿=存量+防御网）。saveExport 枚举=环∪cache∪RETAINED+`retained:N`；dirtyMissing 收窄=仅装闸前历史驱逐；resolve 清账；零新表槽。活体锤：place 远端 (187,187) 脏件→import 装闸→强制生成 (315,315) 同 slot 891 驱逐→saveexport dirty=账含 (187,187)+torch50、retained:1、dirtyMissing:[]（游戏内 id=0=再生失忆预期，地形归 48b）。run.ps1 **57/57 GREEN**。仍挂：48b 噪声种子腿（§22⑤ 收口项，SeedBench 已验单枚~6ms）、48c GUI 劫持（§24，LoadLevel 五槽须 0327 语义 World1~5+"- empty -"）、0227 map 直塞、坐标走查、Classic/Indev 带回扩、T 键 Chat。
- **L-48b 噪声种子腿兑现批（2026-12-02，账入 §39⑪，§22⑤ save 线收口第二腿）**：新类 `NoiseSeed`（结构发现零新表槽=BFS 深度≤2 名序+环防护+Perlin 判据"3 double+(Random)V"；capture=三 double→2²² 枚举→replaySeed 数组+origin 指纹；replay=`new Perlin(new Random(seed))` 原位替换数组元素=三 double+洗牌全等；形状/计数/指纹不符响亮）。saveexport 非 mapMode 加 `streams`+`streamOrigin`（capture 裸 LOSG，Proxy 会话解回 delegate；0227 跳过）；SaveAssemble 写 `Data.MCA{Origin,Mode=captured,Streams}`（无键=不写=旧件零变化）；saveimport 读 MCA→装闸前 replay→回显 `streams:N`。**⑩ 数学两勘**：MULINV=0xDFE05BCB1365（非 …1620）；末步 XOR=MULT 非 ADD（initialScramble 异或乘数）；nextDouble 位形 26/27 分校正。无头：NoiseSeedTest 339 断言（恒等/64 种子往返/伪树闭环/幂等/回边/三负腿）+StorageTest MCA 正负腿=run.ps1 **58/58 GREEN**。活体双会话（0313）：真 jar 一击命中 `net.minecraft.a.a.c.a.a` streams=53；控制腿 pre-import≠T_A ✓；post-import=**4095/4096 逐位等**，唯一差异 1 格花=id 37 装饰链（CPG.b(II) 偏移 353）在 setSeed(x*13871+z)（456）**之前**消费无种子 `CPG.a=new Random()`=era 无世界种子架构**原理性边界**（坐标制腿树位/矿石全等）。判决=Perlin 地形逐位复现兑现；装饰 pre-setSeed 腿=**L-48d 候选**（CPG.a seed 字段直读还原，保 save 点后新生成连续）。台架勘：outbox id 复用=假绿（loaded=1018 残留暴露）→时间戳 id；游戏须 run_in_background 起；就绪判 TICK≥200。仍挂：48c GUI 劫持（§24 五槽 World1~5+"- empty -"）、L-48d 装饰随机腿、0227 map 直塞、坐标走查、Classic/Indev 带回扩、T 键 Chat。
- **L-48c GUI 劫持兑现批（2026-12-02，账入 §40，§24 v3 定稿兑现=save 线用户操作收口）**：GUI 第四通道两刀：**GUI_SCREEN**=c.e.e_()V（updateScreen）ENTRY→GuiHijack.onScreenTick 首帧喂五槽（假数据腿改游戏线程；占用=WorldN、空="-"借基类 setLevels enabled 腿→喂后覆写文本="- empty -"=用户判决 0327 语义；button[5] FileDialog 腿喂后压隐）；**GUI_ACTION**=c.e.a(c.r)V（actionPerformed）**REPLACE**（新注入模式=方法体全弃，GuiNameLevel 死腿/k 门/EDT 链一并拆）→onAction 槽 0-4 分接 save/load、Cancel 回父屏。save 槽=saveExport→MiniJson→SaveAssemble 直写 saves/WorldN（Origin 冲突永不覆盖=改题预警屏留开；进度屏 client.a "Saving level"/"Writing.." 0313 字节码判腿 a=title/b=自绘）；load 槽=saveImport 换 provider（他代/原生件照读+预警）。结构发现零新表槽（屏类字母在 hookSpecs，余全实例形状；visible=槽0 假/Cancel 真判别——首版误信"[5] initGui 已隐"活体响亮拒=真身 javap 翻案实锤）。五件 JSON 钉双钩（0316 updateScreen=d_；0325 jar 不在盘=挂账不钉）；build/run 纳入 storage 源（agent jar 含 SaveAssemble）。liveSeed=World 的 Random 字段 seed ^ MULT（JDK8 AtomicLong 载体通吃）。无头=GuiHijackFeedTest 21 断言（探测/喂屏/拒写/关屏/提交/liveSeed 正反腿）+GuiHijackInjectTest 9 断言（REPLACE 织入+verifier 过+原体弃证）=run.ps1 **60/60 GREEN**。活体（0313）：REPLACED 织入+GUI_FEED slots=11111 ours=00000 零 DISABLED 零异常。仍挂：GUI 目视验收（用户窗）、0325 GUI 双钩、L-48d 装饰随机腿、0227 map 直塞、坐标走查、Classic/Indev 带回扩、T 键 Chat。
- **L-48e 调研批（2026-12-02，账入 §41，只调研不落地=用户指令）**：两落地缺口判决前置调研。**⑤标题面点五槽**（现=capturedWorld null→GUI_LOAD_ERROR 静默失败）：标题面=`c.d` GuiMainMenu（new c.e(this)，parent 非 null=Cancel 回标题天然正确；c.d/c.b 为 c.e 唯二构造方全 jar 扫描实锤）；**`client.d.a(IIII)` 五件码实锤=空世界 stub**（四参全弃→a(null)→gc→new `a.a.c.a`=空类 NullSource 零网络→new World()→setLevel；era 史实 0313~0321 Generate new level=进空界，0325 无 jar 待验）→**载体进界腿低风险**：点槽=同步建载体→LOAD_WORLD 钩即更 capturedWorld→saveImport(WorldN) 注入=零闪烁真进界；改动 GuiHijack ~40 行+假类/测试腿。**④Delete World**（0327 有 era 屏无）：era 槽无选择态（点击=立即动作）→推荐**三击状态机**（Delete→ARM 改题"click slot"→点槽 N CONFIRM→再点执行；Cancel/换屏出态）+按钮构造参序从既有按钮 e/f 字段实读复用（免码形取证）+布局 d/6+192+零新钩（REPLACE onAction 全权路由）+**保护腿需 WorldOps +`lastImportDir`**（现不记来源）+手写递归删+删后重喂；改动 ~120 行中风险（状态机×feed 幂等交叠、误删 UX）。**判决点**：⑤先落？④三击 accept/reject？0325 形制补验=共同前置。
- **L-48f 竞态压制批（2026-12-02，账入 §42，活体 "not discriminable" 根因源码实锤+每帧压制落地）**：用户点破劫持面在 listmaps.jsp **之前**→直读姊妹仓 legacyfix-attic 源码定谳：launcher 在游戏 JVM 内 `URL.setURLStreamHandlerFactory`（GameArgs L276-278，除 `lf.proxy.disable`），`LevelListHandler.prepare()` 同步读 `levels/levels.txt` 零延迟回包→c.e "网络线程"几 ms 内 setLevels（可早于首帧）=首帧喂一次必输的结构性原因；每屏仅一次请求→**每帧压制 ≤1 帧收敛**；Online 分支（level-server.txt）真网络窗更宽同样覆盖；levels.txt 与 saves/WorldN 两个世界=覆盖冲突必然非偶发；原生 Delete=`"---"` POST 旁证（LevelSaveHandler L51-53）→MCA Delete 执行腿须自删 saves 目录。修复=GuiHijack feed 拆 tick/probeAndApply/apply（每帧重喂纯反射零 IO+probe 1s 节流 lastProbeMs+visible 判别失败不再整屏 DISABLED，退化 [5] 改文 "(off)"+GUI_VISIBLE_UNDISCRIMINABLE 日志）。④确认屏判决（用户澄清）=**零新对象**（同屏状态机 title 改文+onAction id=5 分支，复用 [5]）。FeedTest +竞态退化+晚到包压制两腿（假类 public setLevelsFake 包装）=run.ps1 **60/60 GREEN**+jar javap 实锤。仍挂：活体复测（Save 空槽出目录+五槽不被回包覆盖，用户窗）。
- **L-48g sidecar 语义时代分层判决（2026-12-02，账入 §43，纯账零代码）**：用户判决——legacyfix-attic levels 语义给 Classic 够用（MCA Classic/Indev 不劫持）；**Indev/Infdev 五档原版全废**（Notch 只给 Indev 留 "Save file..." mclevel FileDialog 逃生门）。推论①=§42 每帧压制盖回包**零原版语义损失**（假复活已死 UI），压制升格语义判决；推论②=**劫持范围收口 Infdev 早期段（0313~0325）独需**，**「Classic/Indev 带回扩」挂账（L-46/L-47/L-48a/b/c 余账）判决关闭不做**。
- **L-48h 库存+旋转腿（暂缓，2026-12-03 用户令）**：Inventory 补全调研闭环——路线 B（原版玩家 NBT 整段捕获重放）**在 era 段死亡**（0313 Entity/EntityPlayer 全链零 NBT 方法，javap+可读树双证；`a.b`=IInventory 非 NBT；断代史 0223 有→0313 真空→0327 回魂，账入 §48）。路线 A'=纯反射 MCA 扩展（库存面 tiny 全钉：`inventory.b`→`a[]`36+`b[]`4+`c`；ItemStack a=Count/c=id/d=Damage+`k(int,int)` 构造；旋转 m/n F 顺带结 L-48g 挂账）。**用户判决=暂缓待更多探讨调研**。同批入账：**Alpha 格式盘面盘点+契约三层论**（①行为面=忠诚约束修改不约束添加[HUD 调试已加/T 键 Chat 已排期]；②格式面=MCA 自定义从不忠诚[键形对齐=跨代统一红利]；③劫持面=era 死腿改挂零成本[mclevel 逃生门仅 Indev 活]）。
- **L-48h 调研腿已跑（2026-12-03，账入 §49）**：era 六版×5 面矩阵实锤——Entity NBT 方法六版全无（用户断言属实,Indev→Infdev 切换即消亡）；实体可枚举断代=0316（0227/0313 entityMap 空壳无 add 腿）；TileEntity 持久化六版全无（0325 半）；存盘腿六版零（LevelLoader=死壳）。**收敛=库存/旋转/坐标腿六版统一零复原（纯反射）；实体枚举唯一断代面（0316+ 直反射,0227/0313 需旁表且钩点=构造器待判）；TE 面 era 内不可统一**。World 字母修正：0316=`a.a.e`。T 键 Chat=用户将供 SinglePlayerCommand mod 件做 diff 调研（预约）。**仍暂缓待开工令**。
- **L-48i SPC T 键 Chat 命令通道初步调研批（2026-12-03，案卷 docs/research/spc-chat-channel.md，§49 预约销案）**：versions 基地 19 件 `-singleplayercommand` 全量 vs 原版实 diff（纯静态）。**四断言判决**：a1.2.6 起官方替换式=证实（措辞修正=最小注入：+1 类 PlayerHelper/改 2 类/删 META-INF 签名，非整件替换）；之前=非官方 downgrade 移植=证实（编译指纹铁证：官方段改动类 SourceFile=可读名 vs downgrade=混淆名 d.java/l.java=反编译树重编译产物）；downgrade 仅少数指令能用=存疑偏证实（解析器 19 条全量逐字节同 a1.2.6、无静态断链，断腿=运行期语义：0223 无 EntityList/昼夜/音乐资源后端）；模板=a1.2.6=证实（强）（方法集/命令表/help 串逐字一致+ph 挂接同形，但=同源工程逐版重编译非改二进制）。**T 键链路钉**=进程内命令总线：原版 a1.2.6 单人无 chat（sendChatMessage 空桩+isMultiplayerWorld 门双证）→SPC 删门+替换 sendChatMessage→`ph.processCommand`；GuiChat Enter(28) 提交腿原版未动。**指令面**：19 条（tele/time/spawn/item…，别名 t/t/i/p/s/l/diff/h；无 give/gamemode，give=/item）。**代际突变两钉**：b1.2_02=插件化起点（SPCLocal*/WorldEdit 内嵌 jar）；b1.7.3=注解插件代（@SPCCommand+PluginManager 反射+CheckVersion 自检，只改 1 类因 b1.4+ 单人 chat 已在）。**0227 变体族**：1419/1433 同产物；-fix/-fix-hiddengui=用户自写叠加 mod（hiddengui=最小化原版 F1 功能，GuiIngame 砍渲染腿+透明皮肤为其实现手段），非 SPC 谱系不作调研对象，第三方先例结论作废；pyramid=levelgen 注入（用户确认亦为自写叠加件，变体族三件全数移出 SPC 谱系）。**对第五输入面含义**：MCA 自建形制参照=a1.2.6-spc 改 2 类最小注入链路；era 段成本参照=downgrade 适配层 9~21 类（含 GuiIngame addChatMessage 注入+GuiChat 自带+NBT 回填）。**历史腿根因追问批（同案卷 §H）**：三层判决——①原版 era 全系通病=GuiIngame null-draw（ChatLine.message 被 ProGuard 剥离，90B 壳）+无生产者=Mojang 原生缺陷；②SPC base 件显示已修好（写/渲染腿闭合 javap -c 实锤,静态应可见），真缺陷=tick 改名 updateTick 零调用方→永不淡出（0625/a1.0.1_01 起未断）；③fix/hiddengui 与 SPC 无关不立案（用户判决，改动事实留案卷脚注）。**H2 活体矛盾复核批（用户实测"1433-spc base 任意消息零行"）**：根因=环2 设计性吞并——processCommand=纯命令控制台（无斜杠/未知指令链尾静默 return，常量池零回显串），余五环（提交/分发/写入/渲染门/实例）静态全通（chat 循环在 GameSettings.d:Z 门外恒画、updateCounter 初值 0 恒过 `<200` 门）；tick 断线复认=1433 c/l tick 整删+调用点摘除→永不淡出非看不见；1419 同判。**复测判别=`/pos`**：出字不消失=与静态吻合；亦零行=运行期异常被 run() try/catch 吞，需活体插桩。**§I 实现启示批（2026-12-03，用户判决=MCA echo+命令两者都保留，与 SPC 纯命令控制台不同）**：七条启示入案卷——①薄前端接既有命令总线（不抄 SPC 平行分发链）；②默认回显=用户态活性探针（H2 教训：静默吞致误判断链）；③状态入自有 ChatBus 类+GuiIngame 仅 a(F)V 尾 append（避开 SPC 整类重编译两事故）；④淡出走墙钟零 tick 耦合；⑤真成本=键盘泵新钩+VersionTable 四新槽（泵法/GuiIngame 字母/fontRenderer n/GuiScreen 形状）；⑥包私有约束复用 L-47 Proxy/setAccessible 腿；⑦SPC 三键简单输入件已证够用+上下键召回为 MCA 增量。仍挂：era downgrade 运行期断腿范围活体验证（可选）、MCA 自建 T 键 chat 开工设计（另批）。纯调研零代码，run.ps1 免跑。
- **L-48k era 外挂 SAVE 统一批实现（2026-12-03，账入 §50，取证=@3c064fa 报告三腿全回）**：用户三判决兑现——①Player 落点=Data.Player（0415 形，写侧 synthPlayer 13 键+playerX/Y/Z→Pos、playerMot*→Motion、playerYaw/Pitch→Rotation、playerHealth→Health 覆盖；读侧 numTriple/numPair Number 双容优先腿，MCA.PlayerPos 降回退腿）；②0227~0313 chunk **只留 0415 键位**（Entities/TileEntities 空 List 占位，两件形制恒写；实体登记/值腿整体移交工程二=specs 本地挂账）；③mob NEW_CTOR 补钉随批（两件 JSON hooks 各 +7 七元组：GIANT+六叶，desc=该件 World 字母；isSevenCtorKey 白名单两处扩展；widthF/heightF="v"/"w" 新槽；spawn 手置表 pig/sheep/spider wh+giant W=200 修 §25"合成体 h=20"缺口，门控=hasHookId）。saveExport 加 entities 数组（0316+ entitylist 通路复用，ENTITY_ID_BY_CLASS 反查，跳过玩家/未知类计数）+玩家姿态四键；SaveAssemble floorDiv 分桶+丢弃 stdout 报数+0415 compound 键形（living 增量 Health 四键/tnt 无）。**MiniJson provenance ≤256 撞车实录**（首跑两件整件作废→压缩改写，详账移 §50）。测试：StorageTest +实体/覆盖腿（108 断言）+0227 四键→六键翻案、A2TableInfdevProtoTest hookSpecs 5→12+wh 槽。run.ps1 **60/60 GREEN**。**活体验收批（2026-12-03，账入 §50 活体段）**：0316 全链绿（spawn 三件活+giant h=200 活锤、export entities 数组、组装件 Entities=List(3) 11 键、saveimport 回灌 health=15 优先读锤、GUI 存读回路用户目视过）；0313 判决②边界绿（spawn=UNSUPPORTED spawnEntityM 三重死=预告形、export 无 entities 键、组装件 full 形 10 键+Entities/TileEntities=List(0) 占位、Data.Player 13 键覆盖、标记柱原位；**GUI 存读回路补测绿**——存槽 World4 读回 health=14≠默认 20=Data.Player 优先读腿活锤、pitch 逐字同、槽件 1013 散件 full 形占位键在）。七叶 CTOR=静态背书，复活机制活锤由 0316 代证）。同批修**删槽缺陷**（§51：0316 World 无 File 字段=doDelete 恒拒；guiLoadedDir 旁路记账三腿修复，活体复验 GUI_DELETE_OK）。仍挂：工程二（0227~0313 实体登记/值腿+六叶 spawn 手置接通）、0325 GUI 双钩、L-48d 装饰随机腿、坐标走查、T 键 Chat 开工设计。