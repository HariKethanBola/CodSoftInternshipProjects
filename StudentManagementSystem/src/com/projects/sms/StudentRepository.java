package com.projects.sms;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class StudentRepository {
    private final Path file;
    private final Map<Long, Student> data = new LinkedHashMap<>();
    private long nextId = 1;

    public StudentRepository(String filename) {
        this.file = Paths.get(filename);
        load();
    }

    public synchronized Student add(Student s) {
        s = new Student(nextId++, s.getName(), s.getRollNumber(), s.getGrade(), s.getEmail(), s.getPhone());
        data.put(s.getId(), s);
        save();
        return s;
    }

    public synchronized Optional<Student> get(long id) {
        return Optional.ofNullable(data.get(id));
    }

    public synchronized List<Student> searchByName(String query) {
        String q = query.toLowerCase(Locale.ROOT);
        return data.values().stream()
                .filter(s -> s.getName().toLowerCase(Locale.ROOT).contains(q))
                .collect(Collectors.toList());
    }

    public synchronized List<Student> all() {
        return new ArrayList<>(data.values());
    }

    public synchronized boolean update(long id, java.util.function.Consumer<Student> updater) {
        Student s = data.get(id);
        if (s == null) return false;
        updater.accept(s);
        save();
        return true;
    }

    public synchronized boolean remove(long id) {
        if (data.remove(id) != null) {
            save();
            return true;
        }
        return false;
    }

    private void load() {
        if (!Files.exists(file)) return;
        try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String header = br.readLine(); // skip header
            String line;
            long maxId = 0;
            while ((line = br.readLine()) != null) {
                String[] parts = parseCsvLine(line);
                if (parts.length < 6) continue;
                long id = Long.parseLong(parts[0]);
                Student s = new Student(id, parts[1], parts[2], parts[3], parts[4], parts[5]);
                data.put(id, s);
                if (id > maxId) maxId = id;
            }
            nextId = maxId + 1;
        } catch (IOException e) {
            System.err.println("Failed to load data: " + e.getMessage());
        }
    }

    private void save() {
        try {
            Files.createDirectories(file.getParent() != null ? file.getParent() : Paths.get("."));
            try (BufferedWriter bw = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                bw.write("id,name,rollNumber,grade,email,phone\n");
                for (Student s : data.values()) {
                    bw.write(String.format("%d,%s,%s,%s,%s,%s%n",
                            s.getId(), esc(s.getName()), esc(s.getRollNumber()), esc(s.getGrade()), esc(s.getEmail()), esc(s.getPhone())));
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to save data: " + e.getMessage());
        }
    }

    private static String esc(String s) {
        if (s == null) return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private static String[] parseCsvLine(String line) {
        List<String> out = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"'); i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == ',') {
                    out.add(sb.toString()); sb.setLength(0);
                } else if (c == '"') {
                    inQuotes = true;
                } else {
                    sb.append(c);
                }
            }
        }
        out.add(sb.toString());
        return out.toArray(new String[0]);
    }
}
