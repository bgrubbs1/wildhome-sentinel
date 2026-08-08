# WildHome Sentinel

Public source repository: <https://github.com/bgrubbs1/wildhome-sentinel>

WildHome Sentinel is a zero-dependency Java 26 dashboard that turns messy household signals—weather, home-lab health, storage pressure, and future sensors—into a short, explainable action list.

## Why it belongs “in the wild”

Homes are unpredictable systems. A storm changes yard plans; heat changes safe work hours; a full server changes whether a backup can finish. These signals normally live in separate apps. WildHome Sentinel applies deterministic, inspectable rules locally, so the resident gets one calm answer: what needs attention now?

## Modern Java used intentionally

- Records model immutable signals and findings.
- A sealed `Finding` hierarchy makes every outcome exhaustive.
- Pattern-aware switch rules express the decision engine directly.
- Virtual threads give each HTTP request lightweight isolation.
- Text blocks generate a polished, dependency-free interface.
- Sequenced collection methods (`getFirst` and `getLast`) keep tests readable.
- `var`, streams, and immutable collection factories reduce ceremony.

## Run it

Prerequisite: Java 26. On this build machine the official JDK is at `C:\Bee\tools\jdk-26`.

```powershell
.\build.ps1
.\run.ps1
```

Open <http://127.0.0.1:8086>. By default, WildHome reads three non-sensitive health values from a locally running Grubbs Operations Center at `127.0.0.1:8770`: healthy node count, RAM use, and disk use. It never publishes machine names, addresses, tasks, or inventory. If the local source is unavailable, the interface explicitly switches to a reproducible demonstration set instead of silently pretending data is live. Set `WILDHOME_SOURCE` to another loopback-compatible endpoint when needed.

## Bill of materials

| Item | Quantity | Cost |
|---|---:|---:|
| Windows, macOS, or Linux computer | 1 | Existing |
| Java Development Kit 26 | 1 | Free |
| Web browser | 1 | Free |

No cloud service, account, API key, or extra hardware is required.

## Reproduce the build

1. Install JDK 26.
2. Clone or download this folder.
3. Change `$Jdk` in `build.ps1` if Java is installed elsewhere.
4. Run `build.ps1`; it compiles with `--release 26` and executes ten assertions.
5. Run `run.ps1` and open the local URL.
6. Change `demoSignals()`, set `WILDHOME_SOURCE`, or pass another `List<Signal>` to `assess()` to connect local data.

## Privacy and stability

The server binds to loopback only. No telemetry leaves the computer. Rules are deterministic, and every recommendation includes a plain-language reason. The project has no runtime dependencies beyond the JDK.

## License

Original project code and documentation. MIT License; see `LICENSE`.
