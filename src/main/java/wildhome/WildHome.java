package wildhome;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;
import java.util.concurrent.Executors;

/** A zero-dependency Java 26 home decision-support dashboard. */
public final class WildHome {
  public record Signal(String source, String label, double value, Unit unit, Instant observedAt) {}
  public record Snapshot(String label, List<Signal> signals) {}
  public enum Unit { PERCENT, CELSIUS, COUNT, MINUTES }
  public enum Severity { INFO, WATCH, ACT }
  public sealed interface Finding permits Normal, Concern {
    String title(); String detail(); Severity severity();
  }
  public record Normal(String title, String detail) implements Finding {
    public Severity severity() { return Severity.INFO; }
  }
  public record Concern(String title, String detail, Severity severity) implements Finding {}

  public static List<Finding> assess(List<Signal> signals) {
    return signals.stream().<Finding>map(s -> switch (s) {
      case Signal(var source, var label, var value, var unit, var observed)
          when unit == Unit.PERCENT && label.contains("Rain") && value >= 60 ->
          new Concern("Rain window", "Move outdoor work and protect exposed equipment.", Severity.ACT);
      case Signal(var source, var label, var value, var unit, var observed)
          when unit == Unit.CELSIUS && value >= 32 ->
          new Concern("Heat load", "Shift yard work earlier and check cooling airflow.", Severity.WATCH);
      case Signal(var source, var label, var value, var unit, var observed)
          when unit == Unit.PERCENT && label.contains("Storage") && value >= 85 ->
          new Concern("Storage pressure", "Archive completed builds before the next large job.", Severity.ACT);
      case Signal(var source, var label, var value, var unit, var observed)
          when unit == Unit.PERCENT && label.contains("RAM") && value >= 85 ->
          new Concern("Memory pressure", "Pause nonessential workloads before starting another build.", Severity.WATCH);
      case Signal(var source, var label, var value, var unit, var observed)
          when unit == Unit.COUNT && value == 0 ->
          new Concern("No healthy nodes", "Check power and network before relying on automations.", Severity.ACT);
      case Signal(var source, var label, var value, var unit, var observed) ->
          new Normal(label + " normal", "No action required from this signal.");
    }).toList();
  }

  static List<Signal> demoSignals() {
    var now = Instant.now();
    return List.of(
        new Signal("weather", "Rain probability", 72, Unit.PERCENT, now),
        new Signal("weather", "Outdoor temperature", 33, Unit.CELSIUS, now),
        new Signal("home-lab", "Storage used", 88, Unit.PERCENT, now),
        new Signal("home-lab", "Healthy nodes", 5, Unit.COUNT, now));
  }

  public static List<Signal> parseOperationsCenter(String json, Instant observedAt) {
    return List.of(
        new Signal("operations-center", "Healthy nodes", number(json, "online_count"), Unit.COUNT, observedAt),
        new Signal("operations-center", "RAM used", number(json, "ram_percent"), Unit.PERCENT, observedAt),
        new Signal("operations-center", "Storage used", number(json, "disk_percent"), Unit.PERCENT, observedAt));
  }

  private static double number(String json, String field) {
    var matcher = Pattern.compile("\\\"" + Pattern.quote(field) + "\\\"\\s*:\\s*(-?[0-9]+(?:\\.[0-9]+)?)")
        .matcher(json);
    if (!matcher.find()) throw new IllegalArgumentException("Missing numeric field: " + field);
    return Double.parseDouble(matcher.group(1));
  }

  static Snapshot loadSnapshot(URI uri) {
    try (var client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build()) {
      var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(3)).GET().build();
      var response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
      if (response.statusCode() != 200) throw new IOException("HTTP " + response.statusCode());
      return new Snapshot("LIVE HOME DATA", parseOperationsCenter(response.body(), Instant.now()));
    } catch (Exception unavailable) {
      return new Snapshot("REPRODUCIBLE DEMO · LOCAL SOURCE UNAVAILABLE", demoSignals());
    }
  }

  static String page(List<Finding> findings) {
    return page(findings, "REPRODUCIBLE DEMO");
  }

  static String page(List<Finding> findings, String sourceLabel) {
    long actions = findings.stream().filter(f -> f.severity() == Severity.ACT).count();
    var cards = findings.stream().map(f -> """
      <article class="card %s"><div class="badge">%s</div><h3>%s</h3><p>%s</p></article>
      """.formatted(f.severity().name().toLowerCase(), f.severity(), escape(f.title()), escape(f.detail())))
      .reduce("", String::concat);
    return """
      <!doctype html><html lang="en"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width">
      <title>WildHome Sentinel</title><style>
      :root{color-scheme:dark;--bg:#06100d;--panel:#0b1b16;--line:#1c4235;--mint:#5cf2a1;--amber:#ffc857;--red:#ff6b6b;--text:#edf8f3;--muted:#8eafa2}
      *{box-sizing:border-box}body{margin:0;font-family:Inter,Segoe UI,sans-serif;background:radial-gradient(circle at 75%% -10%%,#174b38 0,transparent 35%%),var(--bg);color:var(--text)}
      main{max-width:1180px;margin:auto;padding:44px 28px}.eyebrow{color:var(--mint);letter-spacing:.18em;font-weight:800;font-size:12px}.hero{display:grid;grid-template-columns:1.5fr 1fr;gap:24px;align-items:end;border-bottom:1px solid var(--line);padding-bottom:30px}
      h1{font-size:clamp(42px,7vw,82px);line-height:.94;margin:14px 0}.lede{color:var(--muted);font-size:18px;max-width:680px}.score{background:linear-gradient(145deg,#123426,#0a1d16);border:1px solid var(--line);padding:24px;border-radius:18px}.score strong{display:block;font-size:58px;color:var(--amber)}
      .grid{display:grid;grid-template-columns:repeat(2,1fr);gap:16px;margin-top:28px}.card{background:linear-gradient(150deg,var(--panel),#07130f);border:1px solid var(--line);border-left:4px solid var(--mint);padding:22px;border-radius:14px;min-height:165px}.card.watch{border-left-color:var(--amber)}.card.act{border-left-color:var(--red)}
      .badge{font-size:11px;letter-spacing:.14em;color:var(--muted);font-weight:800}h3{font-size:24px;margin:14px 0 8px}p{color:var(--muted);line-height:1.55}.foot{display:flex;justify-content:space-between;margin-top:30px;color:var(--muted);font-size:12px}.live{color:var(--mint)}
      @media(max-width:720px){.hero,.grid{grid-template-columns:1fr}.foot{display:block}}
      </style></head><body><main><section class="hero"><div><div class="eyebrow">JAVA 26 · LOCAL FIRST · HOME DECISION SUPPORT</div><h1>WildHome<br>Sentinel</h1><p class="lede">Turns the unruly mix of weather, home-lab health, and household work into a short, explainable action list—without a cloud account or third-party dependency.</p></div><aside class="score"><span>Priority actions</span><strong>%d</strong><small>from %d current signals</small></aside></section><section class="grid">%s</section><div class="foot"><span class="live">● %s · assessed %s</span><span>Java %s · virtual-thread server</span></div></main></body></html>
      """.formatted(actions, findings.size(), cards, escape(sourceLabel), Instant.now(), Runtime.version().feature());
  }

  static String escape(String value) {
    return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }

  static void send(HttpExchange exchange, int status, String contentType, String body) throws IOException {
    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
    exchange.getResponseHeaders().set("Cache-Control", "no-store");
    exchange.sendResponseHeaders(status, bytes.length);
    try (var out = exchange.getResponseBody()) { out.write(bytes); }
  }

  public static void main(String[] args) throws Exception {
    int port = args.length == 0 ? 8086 : Integer.parseInt(args[0]);
    var server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
    server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
    var operationsCenter = URI.create(System.getenv().getOrDefault("WILDHOME_SOURCE", "http://127.0.0.1:8770/api/state"));
    server.createContext("/", ex -> {
      var snapshot = loadSnapshot(operationsCenter);
      send(ex, 200, "text/html", page(assess(snapshot.signals()), snapshot.label()));
    });
    server.createContext("/health", ex -> send(ex, 200, "application/json", "{\"status\":\"ok\",\"java\":" + Runtime.version().feature() + "}"));
    server.start();
    System.out.printf("WildHome Sentinel on http://127.0.0.1:%d (Java %s)%n", port, Runtime.version());
  }
}
