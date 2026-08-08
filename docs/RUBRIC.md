# Rubric audit — 2026-08-04

This is an internal readiness audit, not a claim about judges' eventual scores.

| Published criterion | Points | Current evidence | Self-score |
|---|---:|---|---:|
| Project documentation | 20 | README plus Hackster-ready tutorial include purpose, BOM, setup, architecture, reproduction, privacy, Java feature map, live-data screenshot, and a 100-second demo | 20/20 |
| Use of Modern Java 26 | 30 | Compiled with JDK 26.0.2 / `--release 26`; records, sealed hierarchy, guarded record patterns, exhaustive switch, virtual threads, text blocks, sequenced collections | 27/30 |
| Functionality and stability | 10 | Clean build and ten deterministic assertions; live loopback integration verified; explicit offline fallback; zero external runtime dependencies; health endpoint | 10/10 |
| Impact and relevance | 20 | Solves a real home decision-support problem using Bradley's existing local equipment and data | 18/20 |
| User experience and design | 20 | Responsive, polished, accessible-color dashboard; live/fallback provenance is explicit; polished 1080p walkthrough | 18/20 |
| Technical depth | 20 | Source adapter, immutable model, exhaustive rules, privacy boundary, failure handling, tests | 18/20 |

Current internal score: **111/120**. This is a conservative readiness audit, not a prediction or guarantee of a judge's score.

## Remaining readiness work

- Use `evidence/dashboard-live.png` as the current cover or create a tighter crop in Hackster.
- Put the source and `BUILD_LOG.md` in a public GitHub (or equivalent) repository; the official rules require a repository plus explicit Java 26 evidence.
- Confirm Bradley's eligibility and legal representations, then perform the final submission action.
