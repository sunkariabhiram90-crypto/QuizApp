package com.quizapp.repo;

import com.quizapp.model.Question;
import java.io.*;
import java.util.*;

public class QuestionRepository {
    private final File file;

    public QuestionRepository(String pathToCsv) {
        this.file = new File(pathToCsv);
        if (!file.exists()) {
            try {
                File parent = file.getParentFile();
                if (parent != null) parent.mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException("Cannot create question file: " + e.getMessage(), e);
            }
        }
    }

    public List<Question> loadAll() {
        List<Question> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                Question q = Question.fromCSVLine(line);
                if (q != null) list.add(q);
            }
        } catch (IOException e) {
            System.err.println("Error reading question file: " + e.getMessage());
        }
        return list;
    }

    public void append(Question q) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.write(q.toCSVLine());
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error writing question file: " + e.getMessage());
        }
    }

    public Set<String> listCategories() {
        List<Question> all = loadAll();
        Set<String> cats = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Question q : all) cats.add(q.getCategory());
        return cats;
    }

    public Set<String> listDifficulties() {
        List<Question> all = loadAll();
        Set<String> ds = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Question q : all) ds.add(q.getDifficulty());
        return ds;
    }
}
