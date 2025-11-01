package com.quizapp.auth;

import java.io.*;
import java.util.*;

public class UserRepository {
    private final File file;

    public UserRepository(String pathToCsv) {
        this.file = new File(pathToCsv);
        if (!file.exists()) {
            try {
                File parent = file.getParentFile();
                if (parent != null) parent.mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException("Cannot create user file: " + e.getMessage(), e);
            }
        }
    }

    public Map<String, String> loadAll() {
        Map<String, String> map = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\\|", 3);
                if (parts.length >= 3) map.put(parts[0], parts[1] + "|" + parts[2]);
                else if (parts.length == 2) map.put(parts[0], parts[1] + "|");
            }
        } catch (IOException e) {
            System.err.println("Error reading users file: " + e.getMessage());
        }
        return map;
    }

    public boolean userExists(String username) { return loadAll().containsKey(username); }

    public boolean checkCredentials(String username, String password) {
        Map<String, String> all = loadAll();
        if (!all.containsKey(username)) return false;
        String stored = all.get(username);
        String[] parts = stored.split("\\|", 2);
        if (parts.length < 1) return false;
        String saltHash = parts[0];
        String[] sh = saltHash.split("\\$", 2);
        if (sh.length != 2) return false;
        String salt = sh[0];
        String hash = sh[1];
        return PasswordUtil.verifyPassword(password.toCharArray(), salt, hash);
    }

    public boolean register(String username, String password, String location) {
        if (username == null || username.trim().isEmpty()) return false;
        if (username.contains("|") || password.contains("|") || (location != null && location.contains("|"))) return false;
        if (userExists(username)) return false;
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hashPassword(password.toCharArray(), salt);
        String stored = salt + "$" + hash;
        String loc = (location == null) ? "" : location;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.write(username + "|" + stored + "|" + loc);
            bw.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Error writing user file: " + e.getMessage());
            return false;
        }
    }

    public String getLocation(String username) {
        Map<String, String> all = loadAll();
        if (!all.containsKey(username)) return "";
        String stored = all.get(username);
        String[] parts = stored.split("\\|", 2);
        if (parts.length < 2) return "";
        return parts[1] == null ? "" : parts[1];
    }

    public boolean updateLocation(String username, String newLocation) {
        if (!userExists(username)) return false;
        Map<String, String> all = loadAll();
        String stored = all.get(username);
        String[] parts = stored.split("\\|", 2);
        String saltHash = parts.length > 0 ? parts[0] : "";
        String loc = newLocation == null ? "" : newLocation;
        all.put(username, saltHash + "|" + loc);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, false))) {
            for (Map.Entry<String, String> e : all.entrySet()) {
                bw.write(e.getKey() + "|" + e.getValue());
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Failed to update user location: " + e.getMessage());
            return false;
        }
    }
}
