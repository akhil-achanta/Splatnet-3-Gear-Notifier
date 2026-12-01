package com.splatnet.gearnotifier;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

/**
 * Saves two things as JSON files:
 *  - rules.json: the notification rules (up to MAX_RULES)
 *  - 100 should be plenty and I kind of want a cap on it
 *  - notified.json: gear I already sent an email for
 */
public class PreferenceStore {
    public static final int MAX_RULES = 100;

    private String rulesFile;
    private String notifiedFile;
    private ArrayList<Rule> rules;
    private ArrayList<String> notified;

    public PreferenceStore(String dataFolder) throws IOException {
        new File(dataFolder).mkdirs();
        rulesFile = dataFolder + "/rules.json";
        notifiedFile = dataFolder + "/notified.json";
        rules = loadRules();
        notified = loadList(notifiedFile);
    }

    public ArrayList<Rule> getRules() {
        return rules;
    }

    public ArrayList<String> getNotified() {
        return notified;
    }

    public boolean isFull() {
        return rules.size() >= MAX_RULES;
    }

    // Returns false if the list is full or the rule is already there.
    public boolean addRule(Rule rule) throws IOException {
        if (isFull()) {
            return false;
        }
        for (Rule r : rules) {
            if (r.sameAs(rule)) {
                return false;
            }
        }
        rules.add(rule);
        saveRules();
        return true;
    }

    // Removes rule number 1, 2, 3... as shown in the list. Returns false if there is no such number.
    public boolean removeRule(int number) throws IOException {
        if (number < 1 || number > rules.size()) {
            return false;
        }
        rules.remove(number - 1);
        saveRules();
        return true;
    }

    public void setNotified(ArrayList<String> keys) throws IOException {
        notified = keys;
        saveList(notifiedFile, notified);
    }

    // Reads a JSON array of rules from rules.json.
    private ArrayList<Rule> loadRules() throws IOException {
        ArrayList<Rule> list = new ArrayList<Rule>();
        File file = new File(rulesFile);
        if (!file.exists()) {
            return list;
        }
        Gson gson = new Gson();
        FileReader reader = new FileReader(file);
        Rule[] items = gson.fromJson(reader, Rule[].class);
        reader.close();
        if (items != null) {
            for (int i = 0; i < items.length; i++) {
                list.add(items[i]);
            }
        }
        return list;
    }

    private void saveRules() throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        FileWriter writer = new FileWriter(rulesFile);
        gson.toJson(rules, writer);
        writer.close();
    }

    // Reads a JSON array of strings like ["a", "b"] from a file.
    private ArrayList<String> loadList(String path) throws IOException {
        ArrayList<String> list = new ArrayList<String>();
        File file = new File(path);
        if (!file.exists()) {
            return list;
        }
        Gson gson = new Gson();
        FileReader reader = new FileReader(file);
        String[] items = gson.fromJson(reader, String[].class);
        reader.close();
        if (items != null) {
            for (int i = 0; i < items.length; i++) {
                list.add(items[i]);
            }
        }
        return list;
    }

    // Writes the list as a JSON array of strings.
    private void saveList(String path, ArrayList<String> list) throws IOException {
        Gson gson = new Gson();
        FileWriter writer = new FileWriter(path);
        gson.toJson(list, writer);
        writer.close();
    }
}
