package com.example.quoteapi;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QuoteController {

    public record Quote(int id, String text, String author) {}

    public record NewQuote(String text, String author) {}

    // In-memory storage (data is lost on restart and is NOT shared between pods!)
    private final List<Quote> quotes = new CopyOnWriteArrayList<>();
    private final AtomicInteger ids = new AtomicInteger(0);

    public QuoteController() {
        add("Make it work, make it right, make it fast.", "Kent Beck");
        add("Simplicity is a prerequisite for reliability.", "Edsger W. Dijkstra");
        add("You build it, you run it.", "Werner Vogels");
    }

    private Quote add(String text, String author) {
        Quote quote = new Quote(ids.incrementAndGet(), text, author);
        quotes.add(quote);
        return quote;
    }

    @GetMapping("/")
    public Map<String, Object> info() {
        return Map.<String, Object>of(
                "service", "java-quote-api",
                "version", System.getenv().getOrDefault("APP_VERSION", "1.0.0"),
                "endpoints", List.of(
                        "GET /health",
                        "GET /quotes",
                        "GET /quotes/random",
                        "POST /quotes   {\"text\": \"...\", \"author\": \"...\"}"));
    }

    // Used by Kubernetes liveness/readiness probes
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @GetMapping("/quotes")
    public List<Quote> all() {
        return quotes;
    }

    @GetMapping("/quotes/random")
    public Quote random() {
        return quotes.get(ThreadLocalRandom.current().nextInt(quotes.size()));
    }

    @PostMapping("/quotes")
    public ResponseEntity<?> create(@RequestBody NewQuote body) {
        if (body == null || body.text() == null || body.text().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "text is required"));
        }
        String author = (body.author() == null || body.author().isBlank()) ? "Unknown" : body.author();
        return ResponseEntity.status(HttpStatus.CREATED).body(add(body.text(), author));
    }
}
