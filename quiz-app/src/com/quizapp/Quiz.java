package com.quizapp;

import com.quizapp.model.Question;
import com.quizapp.auth.UserRepository;

import java.io.*;
import java.util.*;

public class Quiz {
    private final List<Question> questions;
    private final long timeLimitSeconds;
    private final boolean shuffleQuestions;
    private final long shuffleSeed;

    public Quiz(List<Question> baseQuestions, long timeLimitSeconds, boolean shuffleQuestions, long shuffleSeed) {
        this.questions = new ArrayList<>(baseQuestions);
        this.timeLimitSeconds = timeLimitSeconds;
        this.shuffleQuestions = shuffleQuestions;
        this.shuffleSeed = shuffleSeed;
        if (shuffleQuestions) Collections.shuffle(this.questions, new Random(shuffleSeed));
    }

    public static class Result {
        public int correct = 0;
        public int attempted = 0;
        public long elapsedSeconds = 0;
        public List<String> reviewLines = new ArrayList<>();
    }

    public static Set<Integer> parseChoiceSet(String input, int maxOption) {
        Set<Integer> set = new HashSet<>();
        if (input == null) return set;
        input = input.trim();
        if (input.isEmpty()) return set;
        String[] parts = input.split("[,\\s]+");
        for (String p : parts) {
            try {
                int v = Integer.parseInt(p.trim());
                if (v >= 1 && v <= maxOption) set.add(v - 1);
            } catch (Exception e) {}
        }
        return set;
    }

    public Result run(Scanner in) {
        Result res = new Result();
        long start = System.currentTimeMillis();
        long timeLimitMs = timeLimitSeconds * 1000;
        for (int qi = 0; qi < questions.size(); qi++) {
            long now = System.currentTimeMillis();
            if (timeLimitSeconds > 0 && (now - start) >= timeLimitMs) {
                System.out.println("\nTime's up! Quiz ended.");
                break;
            }
            Question q = questions.get(qi);
            q.shuffleOptions(start + qi);
            System.out.println("\nQuestion " + (qi + 1) + " (" + q.getCategory() + " | " + q.getDifficulty() + "):");
            System.out.println(q.getText());
            List<String> opts = q.getOptions();
            for (int i=0;i<opts.size();i++) System.out.println((i+1) + ". " + opts.get(i));

            if (q.getType() == Question.Type.MULTI) {
                System.out.print("Enter one or more option numbers separated by commas (e.g. 1,3), or 0 to skip: ");
                String line = in.nextLine();
                Set<Integer> chosen = parseChoiceSet(line, opts.size());
                res.attempted++;
                if (chosen.isEmpty()) res.reviewLines.add("Q: " + q.getText() + " => Skipped. Correct: " + prettyAnswers(q));
                else {
                    Set<Integer> correct = new HashSet<>(q.getAnswerIndices());
                    if (chosen.equals(correct)) { res.correct++; res.reviewLines.add("Q: " + q.getText() + " => Correct (" + prettyAnswers(q) + ")"); }
                    else res.reviewLines.add("Q: " + q.getText() + " => Wrong (You: " + prettySet(chosen, opts) + ") Correct: " + prettyAnswers(q) + " | Explanation: " + q.getExplanation());
                }
            } else {
                int userChoice = -1;
                while (true) {
                    System.out.print("Your answer (enter option number, or 0 to skip): ");
                    String line = in.nextLine();
                    try {
                        userChoice = Integer.parseInt(line.trim());
                        if (userChoice >= 0 && userChoice <= opts.size()) break;
                    } catch (Exception e) {}
                    System.out.println("Invalid input. Try again.");
                }
                res.attempted++;
                if (userChoice == 0) res.reviewLines.add("Q: " + q.getText() + " => Skipped. Correct: " + prettyAnswers(q));
                else {
                    int sel = userChoice - 1;
                    List<Integer> correctList = q.getAnswerIndices();
                    int correctIndex = correctList.size() > 0 ? correctList.get(0) : -1;
                    if (sel == correctIndex) { res.correct++; res.reviewLines.add("Q: " + q.getText() + " => Correct (" + opts.get(correctIndex) + ")"); }
                    else { String corr = (correctIndex >= 0 && correctIndex < opts.size()) ? opts.get(correctIndex) : "N/A"; res.reviewLines.add("Q: " + q.getText() + " => Wrong (You: " + opts.get(sel) + ") Correct: " + corr + " | Explanation: " + q.getExplanation()); }
                }
            }

            now = System.currentTimeMillis();
            if (timeLimitSeconds > 0 && (now - start) >= timeLimitMs) { System.out.println("\nTime's up! Quiz ended."); break; }
        }
        long end = System.currentTimeMillis();
        res.elapsedSeconds = (end - start) / 1000;
        return res;
    }

    private static String prettySet(Set<Integer> set, List<String> opts) {
        StringBuilder sb = new StringBuilder();
        List<Integer> list = new ArrayList<>(set);
        Collections.sort(list);
        for (int i=0;i<list.size();i++) { if (i>0) sb.append(", "); int idx = list.get(i); if (idx >= 0 && idx < opts.size()) sb.append(opts.get(idx)); else sb.append("?"); }
        return sb.toString();
    }

    private static String prettyAnswers(Question q) {
        List<String> opts = q.getOptions();
        List<Integer> ai = q.getAnswerIndices();
        StringBuilder sb = new StringBuilder();
        for (int i=0;i<ai.size();i++) { if (i>0) sb.append(", "); int idx = ai.get(i); if (idx >= 0 && idx < opts.size()) sb.append(opts.get(idx)); else sb.append("?"); }
        return sb.toString();
    }

    public static void saveHighscore(String highscoresCsvPath, String name, int score, int total, long seconds) {
        File f = new File(highscoresCsvPath);
        try {
            File parent = f.getParentFile();
            if (parent != null) parent.mkdirs();
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, true))) {
                bw.write(String.format("%s|%d|%d|%d", name.replace("|"," "), score, total, seconds));
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Failed to save highscore: " + e.getMessage());
        }
    }

    public static void printHighscores(String path, UserRepository userRepo) {
        File f = new File(path);
        if (!f.exists()) { System.out.println("No highscores yet."); return; }
        System.out.println("\nHighscores:");
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line; int i=1;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    String username = parts[0];
                    String score = parts[1];
                    String total = parts[2];
                    String seconds = parts[3];
                    String loc = userRepo != null ? userRepo.getLocation(username) : "";
                    if (loc == null || loc.trim().isEmpty()) System.out.printf("%d) %s - %s/%s in %ss%n", i++, username, score, total, seconds);
                    else System.out.printf("%d) %s (%s) - %s/%s in %ss%n", i++, username, loc, score, total, seconds);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading highscores: " + e.getMessage());
        }
    }
}
