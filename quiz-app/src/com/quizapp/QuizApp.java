package com.quizapp;

import com.quizapp.model.Question;
import com.quizapp.repo.QuestionRepository;
import com.quizapp.auth.UserRepository;

import java.io.File;
import java.util.*;

public class QuizApp {
    // absolute path for your setup
    private static final String DATA_DIR = "E:\\\\Project\\\\QuizApp\\\\quiz-app\\\\data";
    private static final String QUESTIONS_CSV = DATA_DIR + File.separator + "questions.csv";
    private static final String HIGHSCORES_CSV = DATA_DIR + File.separator + "highscores.csv";
    private static final String USERS_CSV = DATA_DIR + File.separator + "users.csv";

    private final QuestionRepository repo;
    private final UserRepository userRepo;
    private final Scanner in;
    private String currentUser = null;

    public QuizApp() {
        this.repo = new QuestionRepository(QUESTIONS_CSV);
        this.userRepo = new UserRepository(USERS_CSV);
        this.in = new Scanner(System.in);
    }

    public static void main(String[] args) {
        System.out.println("Welcome to the Console Quiz App (multi-select + difficulty + auth + location)");
        QuizApp app = new QuizApp();
        app.runMainMenu();
    }

    private void runMainMenu() {
        while (true) {
            System.out.println("\nMain Menu:");
            System.out.println("1) Login / Register");
            System.out.println("2) Take Quiz (requires login)");
            System.out.println("3) Add Question");
            System.out.println("4) List Categories");
            System.out.println("5) List Difficulties");
            System.out.println("6) View Highscores");
            System.out.println("7) Logout");
            System.out.println("8) Exit");
            if (currentUser != null) System.out.println("-> Logged in as: " + currentUser + " (" + userRepo.getLocation(currentUser) + ")");
            System.out.print("Choice: ");
            String choice = in.nextLine().trim();
            switch (choice) {
                case "1": loginFlow(); break;
                case "2": if (ensureLoggedIn()) takeQuizFlow(); break;
                case "3": addQuestionFlow(); break;
                case "4": listCategories(); break;
                case "5": listDifficulties(); break;
                case "6": Quiz.printHighscores(HIGHSCORES_CSV, userRepo); break;
                case "7": logout(); break;
                case "8": System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void loginFlow() {
        while (true) {
            System.out.println("\nLogin / Register:");
            System.out.println("1) Login");
            System.out.println("2) Register");
            System.out.println("3) Play as Guest (no account)");
            System.out.println("4) Cancel");
            System.out.print("Choice: ");
            String c = in.nextLine().trim();
            if ("1".equals(c)) {
                System.out.print("Username: ");
                String u = in.nextLine().trim();
                System.out.print("Password: ");
                String p = in.nextLine();
                if (userRepo.checkCredentials(u, p)) {
                    currentUser = u;
                    System.out.println("Logged in as " + u);
                } else {
                    System.out.println("Invalid username or password.");
                }
                return;
            } else if ("2".equals(c)) {
                System.out.print("Choose username: ");
                String u = in.nextLine().trim();
                if (u.isEmpty()) { System.out.println("Invalid username."); return; }
                if (userRepo.userExists(u)) { System.out.println("User already exists."); return; }
                System.out.print("Choose password: ");
                String p = in.nextLine();
                System.out.print("Enter your location (city/country or leave blank): ");
                String loc = in.nextLine().trim();
                boolean ok = userRepo.register(u, p, loc);
                if (ok) {
                    currentUser = u;
                    System.out.println("Registered and logged in as " + u + " (" + (loc.isEmpty() ? "no location" : loc) + ")");
                } else {
                    System.out.println("Registration failed.");
                }
                return;
            } else if ("3".equals(c)) {
                String guestBase = "guest_" + System.currentTimeMillis();
                System.out.print("Enter your location (city/country or leave blank for 'guest'): ");
                String loc = in.nextLine().trim();
                if (loc.isEmpty()) loc = "guest";
                String tryUsername = guestBase;
                int attempt = 0;
                while (userRepo.userExists(tryUsername)) {
                    attempt++;
                    tryUsername = guestBase + "_" + attempt;
                }
                userRepo.register(tryUsername, "guestpass" + System.currentTimeMillis(), loc);
                currentUser = tryUsername;
                System.out.println("Playing as guest: " + tryUsername + " (" + loc + ")");
                return;
            } else {
                System.out.println("Canceled.");
                return;
            }
        }
    }

    private boolean ensureLoggedIn() {
        if (currentUser != null) return true;
        System.out.println("You must be logged in to take a quiz.");
        loginFlow();
        return currentUser != null;
    }

    private void logout() {
        if (currentUser != null) {
            System.out.println("Logged out " + currentUser);
            currentUser = null;
        } else {
            System.out.println("No user logged in.");
        }
    }

    private void listCategories() {
        List<Question> all = repo.loadAll();
        Map<String,Integer> counts = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Question q : all) counts.put(q.getCategory(), counts.getOrDefault(q.getCategory(),0)+1);
        if (counts.isEmpty()) { System.out.println("Categories: (no questions found — make sure data/questions.csv has valid entries)"); return; }
        System.out.println("Categories (name — count):");
        for (Map.Entry<String,Integer> e : counts.entrySet()) System.out.println("- " + e.getKey() + " — " + e.getValue());
    }

    private void listDifficulties() {
        List<Question> all = repo.loadAll();
        Map<String,Integer> counts = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Question q : all) counts.put(q.getDifficulty(), counts.getOrDefault(q.getDifficulty(),0)+1);
        if (counts.isEmpty()) { System.out.println("Difficulties: (no questions found — make sure data/questions.csv has valid entries)"); return; }
        System.out.println("Difficulties (difficulty — count):");
        for (Map.Entry<String,Integer> e : counts.entrySet()) System.out.println("- " + e.getKey() + " — " + e.getValue());
    }

    private void takeQuizFlow() {
        List<Question> all = repo.loadAll();
        if (all.isEmpty()) { System.out.println("No questions available. Add some first."); return; }

        Set<String> categoriesSet = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Question q : all) categoriesSet.add(q.getCategory());
        List<String> categories = new ArrayList<>(categoriesSet);
        String cat = "all";
        if (!categories.isEmpty()) {
            System.out.println("Select category by number or type 'all':");
            for (int i=0;i<categories.size();i++) System.out.printf("%d) %s%n", i+1, categories.get(i));
            System.out.print("Choice (number or 'all'): ");
            String catChoice = in.nextLine().trim();
            try { int ci = Integer.parseInt(catChoice); if (ci>=1 && ci<=categories.size()) cat = categories.get(ci-1); }
            catch (Exception ex) { if ("all".equalsIgnoreCase(catChoice) || catChoice.isEmpty()) cat = "all"; else cat = catChoice; }
        }

        Set<String> diffsSet = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Question q : all) diffsSet.add(q.getDifficulty());
        List<String> diffs = new ArrayList<>(diffsSet);
        String diff = "all";
        if (!diffs.isEmpty()) {
            System.out.println("Select difficulty by number or type 'all':");
            for (int i=0;i<diffs.size();i++) System.out.printf("%d) %s%n", i+1, diffs.get(i));
            System.out.print("Choice (number or 'all'): ");
            String diffChoice = in.nextLine().trim();
            try { int di = Integer.parseInt(diffChoice); if (di>=1 && di<=diffs.size()) diff = diffs.get(di-1); }
            catch (Exception ex) { if ("all".equalsIgnoreCase(diffChoice) || diffChoice.isEmpty()) diff = "all"; else diff = diffChoice.toLowerCase(); }
        }

        List<Question> pool = new ArrayList<>();
        for (Question q : all) {
            boolean catMatch = "all".equalsIgnoreCase(cat) || q.getCategory().equalsIgnoreCase(cat);
            boolean diffMatch = "all".equalsIgnoreCase(diff) || q.getDifficulty().equalsIgnoreCase(diff);
            if (catMatch && diffMatch) pool.add(q);
        }

        if (pool.isEmpty()) { System.out.println("No questions matched that category/difficulty."); return; }

        int maxAllowed = Math.min(10, pool.size());
        System.out.print("How many questions would you like (max " + maxAllowed + ")? ");
        int n;
        try { n = Integer.parseInt(in.nextLine().trim()); n = Math.max(1, Math.min(n, maxAllowed)); } catch (Exception e) { n = Math.min(10, pool.size()); n = Math.min(n, maxAllowed); }

        Collections.shuffle(pool, new Random(System.currentTimeMillis()));
        List<Question> chosen = new ArrayList<>(pool.subList(0, n));

        System.out.print("Set total time limit in seconds (0 for no limit): ");
        long secs = 0;
        try { secs = Long.parseLong(in.nextLine().trim()); } catch (Exception e) { secs = 0; }

        System.out.print("Shuffle question order? (y/N): ");
        boolean shuffle = "y".equalsIgnoreCase(in.nextLine().trim());

        Quiz quiz = new Quiz(chosen, secs, shuffle, System.currentTimeMillis());
        Quiz.Result res = quiz.run(in);

        System.out.println("\n--- Quiz Result ---");
        System.out.println("Attempted: " + res.attempted);
        System.out.println("Correct: " + res.correct);
        System.out.println("Time taken: " + res.elapsedSeconds + "s");
        System.out.printf("Score: %d / %d%n", res.correct, chosen.size());

        if (currentUser != null) {
            Quiz.saveHighscore(HIGHSCORES_CSV, currentUser, res.correct, chosen.size(), (int)res.elapsedSeconds);
            System.out.println("Saved score to highscores for user: " + currentUser + " (" + userRepo.getLocation(currentUser) + ")");
        } else {
            System.out.print("Enter your name to save score (or press Enter to skip): ");
            String name = in.nextLine().trim();
            if (!name.isEmpty()) { Quiz.saveHighscore(HIGHSCORES_CSV, name, res.correct, chosen.size(), (int)res.elapsedSeconds); System.out.println("Saved."); }
        }

        System.out.println("\nReview:");
        for (String line : res.reviewLines) System.out.println("- " + line);
    }

    private void addQuestionFlow() {
        System.out.println("\nAdd New Question:");
        System.out.print("ID (unique simple id): ");
        String id = in.nextLine().trim();
        System.out.print("Category: ");
        String cat = in.nextLine().trim();
        System.out.print("Difficulty (easy/medium/hard): ");
        String diff = in.nextLine().trim().toLowerCase();
        if (!(diff.equals("easy") || diff.equals("medium") || diff.equals("hard"))) diff = "easy";

        System.out.print("Type (MCQ/TF/MULTI): ");
        String t = in.nextLine().trim().toUpperCase();
        Question.Type qtype = Question.Type.MCQ;
        if ("TF".equals(t) || "TRUEFALSE".equals(t)) qtype = Question.Type.TF;
        else if ("MULTI".equals(t) || "MULTIPLE".equals(t)) qtype = Question.Type.MULTI;

        System.out.print("Question text: ");
        String text = in.nextLine().trim();

        List<String> options = new ArrayList<>();
        List<Integer> answerIndices = new ArrayList<>();
        if (qtype == Question.Type.TF) {
            options.add("true"); options.add("false");
            System.out.print("Correct answer (true/false): ");
            String a = in.nextLine().trim().toLowerCase();
            answerIndices.add("true".equals(a) ? 0 : 1);
        } else {
            System.out.println("Enter options one per line. Enter empty line to finish:");
            while (true) {
                String opt = in.nextLine();
                if (opt == null || opt.trim().isEmpty()) break;
                options.add(opt);
            }
            if (options.size() < 2) { System.out.println("Need at least two options. Aborting."); return; }

            if (qtype == Question.Type.MULTI) {
                System.out.print("Enter correct option numbers separated by commas (e.g. 1,3): ");
                String raw = in.nextLine();
                String[] parts = raw.split("[,\\s]+");
                for (String p : parts) {
                    try { int v = Integer.parseInt(p.trim()); if (v >= 1 && v <= options.size()) answerIndices.add(v - 1); } catch (Exception e) {}
                }
                if (answerIndices.isEmpty()) { System.out.println("No correct options provided. Aborting."); return; }
            } else {
                System.out.print("Enter correct option number (1-" + options.size() + "): ");
                try { int ai = Integer.parseInt(in.nextLine().trim()); answerIndices.add(Math.max(0, Math.min(options.size()-1, ai - 1))); } catch (Exception e) { answerIndices.add(0); }
            }
        }

        System.out.print("Explanation (optional): ");
        String exp = in.nextLine().trim();

        Question q = new Question(id, cat, diff, qtype, text, options, answerIndices, exp);
        repo.append(q);
        System.out.println("Question added.");
    }
}
