# WildHome Sentinel: Taming the Signals in a Real Home

## Short description

A local-first Java 26 dashboard that turns home-lab health and household conditions into a calm, explainable action list.

## The problem

A modern home generates plenty of status but very little clarity. Weather changes outdoor plans, storage pressure threatens backups, and a failed home-lab node can quietly break automations. These facts usually live in separate dashboards. WildHome Sentinel reduces that unruly stream to one question: **what, if anything, should I do now?**

This project runs on an ordinary computer, requires no cloud account, and keeps private household data on the machine.

## What I built

WildHome Sentinel is a zero-dependency Java 26 HTTP application with three layers:

1. A source adapter reads a deliberately small set of non-sensitive metrics from a loopback-only Operations Center endpoint.
2. A deterministic Java decision engine converts immutable `Signal` records into an exhaustive sealed hierarchy of `Finding` outcomes.
3. A responsive web interface explains each outcome and visibly distinguishes live data from the built-in reproducible fallback.

The adapter only retains healthy-node count, RAM percentage, and disk percentage. It does not copy hostnames, IP addresses, inventory, tasks, or personal records.

## Why Java 26 matters here

Java's modern features are structural, not decorative:

- `record` types make incoming signals and snapshots immutable data contracts.
- A `sealed interface` restricts findings to known result types.
- Guarded record patterns in an exhaustive `switch` make the rule engine readable and compiler-checked.
- Virtual threads isolate HTTP requests without a heavyweight thread pool.
- Text blocks keep the dependency-free interface maintainable.
- Sequenced collection methods make the assertion harness direct and readable.
- The build compiles with the official JDK 26.0.2 and `--release 26`.

## Build it yourself

### Bill of materials

- One Windows, macOS, or Linux computer already owned
- JDK 26, free
- Any modern browser, free

No additional hardware, API key, cloud service, or paid dependency is required.

### Steps

1. Install JDK 26.
2. Download the project files.
3. Update the `$Jdk` path in `build.ps1` if necessary.
4. Run `powershell -ExecutionPolicy Bypass -File .\build.ps1`.
5. Confirm `PASS: 10 assertions`.
6. Run `powershell -ExecutionPolicy Bypass -File .\run.ps1`.
7. Open `http://127.0.0.1:8086`.

If no compatible source exists at `127.0.0.1:8770`, the page says that the local source is unavailable and presents the reproducible demonstration scenario. It never labels generated values as live.

## Demonstrated result

The included `evidence/dashboard-live.png` was captured from the running Java 26 application while it read the local Operations Center. At capture time, all five nodes were healthy, RAM use was below the watch threshold, and disk use was below the action threshold; the dashboard therefore—and correctly—reported zero priority actions.

The `/health` boundary returned `{"status":"ok","java":26}`. The assertion harness verified ten behaviors, including parsing the three live metrics, high-rain classification, normal-node classification, explicit unavailable-source fallback, and dashboard rendering.

The included `evidence/wildhome-sentinel-demo.mp4` is a 100-second, 1920×1080 H.264 walkthrough. It explains the household problem, architecture, actual live-data result, Java 26 features, tests, and explicit offline behavior. It contains no third-party music, logos, stock footage, or unverifiable claims.

## Stability and privacy choices

- The server binds only to `127.0.0.1`.
- Source requests have short connection and response timeouts.
- Non-200 responses, malformed data, and unavailable sources trigger an explicit fallback.
- Recommendations are deterministic and carry plain-language reasons.
- There are no runtime libraries beyond the JDK, eliminating dependency drift.

## Next extensions

The same `List<Signal>` seam can accept indoor air quality, garden moisture, power usage, or calendar constraints. Those extensions can remain local and do not require changing the decision model or interface.

## Resource files

Public Java 26 source and build evidence: <https://github.com/bgrubbs1/wildhome-sentinel>

Direct demo file: <https://github.com/bgrubbs1/wildhome-sentinel/blob/main/evidence/wildhome-sentinel-demo.mp4>

## Final Bradley checklist

1. Open the public repository and confirm Bradley is comfortable publishing the source, screenshots, and demo.
2. Create or edit the Hackster project using this document as the story/instructions.
3. Use `evidence/dashboard-live.png` as the cover image.
4. Attach or link the 100-second demo and repository.
5. Confirm the identity, employment, eligibility, IP, privacy/publicity, export, and tax-related representations personally.
6. Click Hackster's final **Review and submit project** action before August 16 at 11:59 PM Pacific.

- Complete source: `src/main/java/wildhome/WildHome.java`
- Assertion harness: `src/test/java/wildhome/WildHomeTest.java`
- Reproducible build/run scripts: `build.ps1`, `run.ps1`
- Explicit Java 26 evidence: `BUILD_LOG.md`
- Live evidence: `evidence/dashboard-live.png`
- Required demo: `evidence/wildhome-sentinel-demo.mp4`
- License: `LICENSE`
