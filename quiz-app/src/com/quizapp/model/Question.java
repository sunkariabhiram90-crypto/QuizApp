package com.quizapp.model;

import java.util.*;

public class Question {
    public enum Type { MCQ, TF, MULTI }

    private final String id;
    private final String category;
    private final String difficulty;
    private final Type type;
    private final String text;
    private List<String> options;
    private List<Integer> answerIndices;
    private final String explanation;

    public Question(String id, String category, String difficulty, Type type, String text, List<String> options, List<Integer> answerIndices, String explanation) {
        this.id = id; this.category = category; this.difficulty = difficulty; this.type = type; this.text = text;
        this.options = new ArrayList<>(options);
        this.answerIndices = new ArrayList<>(answerIndices);
        this.explanation = explanation == null ? "" : explanation;
    }

    public String getId() { return id; }
    public String getCategory() { return category; }
    public String getDifficulty() { return difficulty; }
    public Type getType() { return type; }
    public String getText() { return text; }
    public List<String> getOptions() { return new ArrayList<>(options); }
    public List<Integer> getAnswerIndices() { return new ArrayList<>(answerIndices); }
    public String getExplanation() { return explanation; }

    public void shuffleOptions(long seed) {
        int n = options.size();
        List<Integer> idx = new ArrayList<>();
        for (int i=0;i<n;i++) idx.add(i);
        Collections.shuffle(idx, new Random(seed));
        List<String> newOptions = new ArrayList<>();
        for (int i=0;i<idx.size();i++) newOptions.add(options.get(idx.get(i)));
        List<Integer> newAnswerIndices = new ArrayList<>();
        for (int i=0;i<idx.size();i++) if (answerIndices.contains(idx.get(i))) newAnswerIndices.add(i);
        this.options = newOptions; this.answerIndices = newAnswerIndices;
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("|", "\\|").replace(";", "\\;").replace(",", "\\,");
    }

    private static String unesc(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder();
        boolean back = false;
        for (int i=0;i<s.length();i++){
            char c = s.charAt(i);
            if (back) { sb.append(c); back=false; continue; }
            if (c == '\\') { back = true; continue; }
            sb.append(c);
        }
        return sb.toString();
    }

    public String toCSVLine() {
        StringBuilder sb = new StringBuilder();
        sb.append(esc(id)).append("|").append(esc(category)).append("|").append(esc(difficulty)).append("|").append(type.name()).append("|").append(esc(text)).append("|");
        for (int i=0;i<options.size();i++){ if (i>0) sb.append(";"); sb.append(esc(options.get(i))); }
        sb.append("|");
        for (int i=0;i<answerIndices.size();i++){ if (i>0) sb.append(","); sb.append(answerIndices.get(i)); }
        sb.append("|").append(esc(explanation));
        return sb.toString();
    }

    public static Question fromCSVLine(String line) {
        if (line == null) return null;
        line = line.trim();
        if (line.isEmpty() || line.startsWith("#")) return null;
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean esc = false;
        for (int i=0;i<line.length();i++){
            char c = line.charAt(i);
            if (!esc && c == '\\') { esc = true; continue; }
            if (!esc && c == '|') { parts.add(cur.toString()); cur.setLength(0); continue; }
            cur.append(c); esc = false;
        }
        parts.add(cur.toString());
        if (parts.size() < 8) return null;
        try {
            String id = unesc(parts.get(0));
            String category = unesc(parts.get(1));
            String difficulty = unesc(parts.get(2));
            Type type = Type.valueOf(parts.get(3));
            String text = unesc(parts.get(4));
            List<String> options = new ArrayList<>();
            String optsRaw = parts.get(5);
            StringBuilder ocur = new StringBuilder();
            esc = false;
            for (int i=0;i<optsRaw.length();i++) {
                char c = optsRaw.charAt(i);
                if (!esc && c == '\\') { esc = true; continue; }
                if (!esc && c == ';') { options.add(unesc(ocur.toString())); ocur.setLength(0); continue; }
                ocur.append(c); esc = false;
            }
            if (ocur.length() > 0) options.add(unesc(ocur.toString()));
            List<Integer> answerIndices = new ArrayList<>();
            String aiRaw = parts.get(6).trim();
            if (!aiRaw.isEmpty()) {
                StringBuilder anum = new StringBuilder();
                esc = false;
                for (int i=0;i<aiRaw.length();i++){
                    char c = aiRaw.charAt(i);
                    if (!esc && c == '\\') { esc = true; continue; }
                    if (!esc && c == ',') { try { answerIndices.add(Integer.parseInt(anum.toString().trim())); } catch (Exception ex) {} anum.setLength(0); continue; }
                    anum.append(c); esc = false;
                }
                if (anum.length() > 0) { try { answerIndices.add(Integer.parseInt(anum.toString().trim())); } catch (Exception ex) {} }
            }
            String explanation = unesc(parts.get(7));
            return new Question(id, category, difficulty, type, text, options, answerIndices, explanation);
        } catch (Exception e) {
            return null;
        }
    }
}
