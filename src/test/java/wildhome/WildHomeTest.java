package wildhome;

import java.time.Instant;
import java.net.URI;
import java.util.List;

public final class WildHomeTest {
  public static void main(String[] args) {
    var now = Instant.parse("2026-08-04T12:00:00Z");
    var result = WildHome.assess(List.of(
        new WildHome.Signal("test", "Rain probability", 80, WildHome.Unit.PERCENT, now),
        new WildHome.Signal("test", "Healthy nodes", 3, WildHome.Unit.COUNT, now)));
    check(result.size() == 2, "one finding per signal");
    check(result.getFirst() instanceof WildHome.Concern, "high rain is a concern");
    check(result.getFirst().severity() == WildHome.Severity.ACT, "high rain requires action");
    check(result.getLast() instanceof WildHome.Normal, "healthy nodes are normal");
    check(WildHome.page(result).contains("Priority actions"), "dashboard renders");
    var fixture = """
        {"summary":{"online_count":5},"machines":[{"metrics":{"ram_percent":70.7,"disk_percent":30.0}}]}
        """;
    var liveSignals = WildHome.parseOperationsCenter(fixture, now);
    check(liveSignals.size() == 3, "operations center yields three signals");
    check(liveSignals.getFirst().value() == 5, "online node count parsed");
    check(liveSignals.get(1).value() == 70.7, "RAM pressure parsed");
    check(liveSignals.getLast().value() == 30.0, "disk pressure parsed");
    var fallback = WildHome.loadSnapshot(URI.create("http://127.0.0.1:1/unavailable"));
    check(fallback.label().contains("UNAVAILABLE") && fallback.signals().size() == 4,
        "unavailable local source is explicitly labeled and replaced");
    System.out.println("PASS: 10 assertions");
  }
  private static void check(boolean condition, String message) {
    if (!condition) throw new AssertionError(message);
  }
}
