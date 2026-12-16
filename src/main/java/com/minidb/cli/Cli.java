package com.minidb.cli;

import com.minidb.storage.InMemoryKVStore;
import com.minidb.storage.KVStore;
import com.minidb.storage.model.KVEntry;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class Cli {

    public static void main(String[] args) throws IOException {
        try (KVStore store = new InMemoryKVStore();
             BufferedReader in = new BufferedReader(
                     new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            System.out.println("minidb ready. Type HELP for commands.");
            while (true) {
                System.out.print("minidb> ");
                String line = in.readLine();
                if (line == null) {
                    break;
                }
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                String[] parts = trimmed.split("\\s+", 3);
                String command = parts[0].toUpperCase(Locale.ROOT);

                try {
                    switch (command) {
                        case "PUT" -> handlePut(store, parts);
                        case "GET" -> handleGet(store, parts);
                        case "DELETE" -> handleDelete(store, parts);
                        case "SCAN" -> handleScan(store, parts);
                        case "SIZE" -> handleSize(store, parts);
                        case "HELP" -> printHelp();
                        case "EXIT" -> {
                            if (parts.length != 1) {
                                System.out.println("Usage: EXIT");
                            } else {
                                return;
                            }
                        }
                        default -> System.out.println("Unknown command: " + parts[0] + ". Type HELP for commands.");
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println(e.getMessage());
                }
            }
        }
    }

    private static void handlePut(KVStore store, String[] parts) {
        if (parts.length < 3) {
            System.out.println("Usage: PUT <key> <value>");
            return;
        }
        store.put(bytes(parts[1]), bytes(parts[2]));
        System.out.println("OK");
    }

    private static void handleGet(KVStore store, String[] parts) {
        if (parts.length != 2) {
            System.out.println("Usage: GET <key>");
            return;
        }
        Optional<byte[]> value = store.get(bytes(parts[1]));
        System.out.println(value.map(Cli::text).orElse("(not found)"));
    }

    private static void handleDelete(KVStore store, String[] parts) {
        if (parts.length != 2) {
            System.out.println("Usage: DELETE <key>");
            return;
        }
        boolean removed = store.delete(bytes(parts[1]));
        System.out.println(removed ? "OK" : "(not found)");
    }

    private static void handleScan(KVStore store, String[] parts) {
        if (parts.length != 3) {
            System.out.println("Usage: SCAN <start> <end>");
            return;
        }
        byte[] start = "*".equals(parts[1]) ? null : bytes(parts[1]);
        byte[] end = "*".equals(parts[2]) ? null : bytes(parts[2]);
        List<KVEntry> entries = store.scan(start, end);
        for (KVEntry entry : entries) {
            System.out.println(text(entry.key()) + " -> " + text(entry.value()));
        }
    }

    private static void handleSize(KVStore store, String[] parts) {
        if (parts.length != 1) {
            System.out.println("Usage: SIZE");
            return;
        }
        System.out.println(store.size());
    }

    private static void printHelp() {
        System.out.println("Commands:");
        System.out.println("  PUT <key> <value>   Store a key-value pair");
        System.out.println("  GET <key>           Fetch value for key");
        System.out.println("  DELETE <key>        Delete key");
        System.out.println("  SCAN <start> <end>  Scan range (use * for unbounded)");
        System.out.println("  SIZE                Print number of keys");
        System.out.println("  HELP                List commands");
        System.out.println("  EXIT                Close store and quit");
    }

    private static byte[] bytes(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }

    private static String text(byte[] raw) {
        return new String(raw, StandardCharsets.UTF_8);
    }
}