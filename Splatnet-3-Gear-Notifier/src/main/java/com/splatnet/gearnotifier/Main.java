package com.splatnet.gearnotifier;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Scanner;

public class Main {

    // Reads a setting from an environment variable, or uses a default.
    public static String getSetting(String name, String fallback) {
        String value = System.getenv(name);
        if (value == null || value.equals("")) {
            return fallback;
        }
        return value;
    }

    // Asks the user for the parts of a rule (type, then gear, then ability) and saves it.
    public static void addRuleMenu(Scanner scanner, PreferenceStore store) throws IOException {
        if (store.isFull()) {
            System.out.println("You already have " + PreferenceStore.MAX_RULES
                    + " rules, which is the maximum. Remove one first.");
            return;
        }

        // Step 1: type (required)
        System.out.println("Add a rule. Step 1: gear type");
        System.out.println("1. Head   2. Clothing   3. Shoes");
        System.out.print("Type: ");
        String typeChoice = scanner.nextLine().trim();
        String type = "";
        if (typeChoice.equals("1")) {
            type = "head";
        } else if (typeChoice.equals("2")) {
            type = "clothing";
        } else if (typeChoice.equals("3")) {
            type = "shoes";
        } else {
            System.out.println("Please choose 1, 2, or 3. Nothing added.");
            return;
        }

        // Step 2: any gear of that type, or one specific piece
        System.out.println("Step 2: which " + type + " gear?");
        System.out.println("1. Any " + type + " gear   2. A specific piece");
        System.out.print("Choice: ");
        String gearChoice = scanner.nextLine().trim();
        String gear = "";
        if (gearChoice.equals("2")) {
            System.out.print("Gear name or id: ");
            gear = scanner.nextLine().trim();
            if (gear.equals("")) {
                System.out.println("No gear entered. Nothing added.");
                return;
            }
        } else if (!gearChoice.equals("1")) {
            System.out.println("Please choose 1 or 2. Nothing added.");
            return;
        }

        // Step 3: ability (required)
        System.out.println("Step 3: main ability");
        System.out.print("Ability, like Stealth Jump: ");
        String ability = scanner.nextLine().trim();
        if (ability.equals("")) {
            System.out.println("A rule needs an ability. Nothing added.");
            return;
        }

        Rule rule = new Rule(type, gear, ability);
        if (store.addRule(rule)) {
            System.out.println("Added: " + rule);
            System.out.println("(" + store.getRules().size() + "/" + PreferenceStore.MAX_RULES + " rules)");
        } else {
            System.out.println("You already have that rule.");
        }
    }

    // Shows the numbered list of rules.
    public static void showRules(PreferenceStore store) {
        ArrayList<Rule> rules = store.getRules();
        if (rules.size() == 0) {
            System.out.println("You have no rules yet.");
        }
        for (int i = 0; i < rules.size(); i++) {
            System.out.println((i + 1) + ". " + rules.get(i));
        }
        System.out.println("(" + rules.size() + "/" + PreferenceStore.MAX_RULES + " rules)");
    }

    // Shows the rules, asks for a number, and removes that rule.
    public static void removeRuleMenu(Scanner scanner, PreferenceStore store) throws IOException {
        if (store.getRules().size() == 0) {
            System.out.println("You have no rules to remove.");
            return;
        }
        showRules(store);
        System.out.print("Number of the rule to remove: ");
        try {
            int number = Integer.parseInt(scanner.nextLine().trim());
            if (store.removeRule(number)) {
                System.out.println("Removed.");
            } else {
                System.out.println("There is no rule with that number.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a number.");
        }
    }

    public static void main(String[] args) {
        String shopUrl = getSetting("SHOP_URL", "https://splatoon3.ink/data/gear.json");
        String userAgent = getSetting("USER_AGENT", "Splatnet-3-Gear-Notifier/0.1");
        String smtpUser = getSetting("SMTP_USER", "");

        // The shop gear changes every 4 hours at 00:00, 04:00, 08:00, ... UTC.
        // We check a couple of minutes after each change.
        int offsetMinutes = Integer.parseInt(getSetting("CHECK_OFFSET_MINUTES", "2"));
        long fourHours = 4 * 60 * 60 * 1000L;       // in milliseconds
        long offset = offsetMinutes * 60 * 1000L;   // in milliseconds

        EmailNotifier notifier = new EmailNotifier(
                getSetting("SMTP_HOST", "smtp.gmail.com"),
                Integer.parseInt(getSetting("SMTP_PORT", "587")),
                smtpUser,
                getSetting("SMTP_PASS", ""),
                getSetting("MAIL_FROM", smtpUser),
                getSetting("MAIL_TO", smtpUser));

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        try {
            PreferenceStore store = new PreferenceStore("data");
            GearChecker checker = new GearChecker(shopUrl, userAgent, store, notifier);

            while (running) {
                System.out.println();
                System.out.println("=== Splatnet 3 Gear Notifier ===");
                System.out.println("1. Show shop gear");
                System.out.println("2. Add notification rule");
                System.out.println("3. Remove notification rule");
                System.out.println("4. Show my rules");
                System.out.println("5. Check shop now");
                System.out.println("6. Check automatically every 4 hours (" + offsetMinutes + " min after each shop update)");
                System.out.println("7. Quit");
                System.out.print("Choice: ");
                String choice = scanner.nextLine().trim();

                if (choice.equals("1")) {
                    ArrayList<GearItem> shop = ShopReader.read(shopUrl, userAgent);
                    for (GearItem item : shop) {
                        if (GearChecker.findMatchingRule(item, store.getRules()) != null) {
                            System.out.println("[*] " + item);
                        } else {
                            System.out.println("[ ] " + item);
                        }
                    }
                    System.out.println("[*] = matches one of your rules");
                    System.out.println("(Shop data from https://splatoon3.ink)");
                } else if (choice.equals("2")) {
                    addRuleMenu(scanner, store);
                } else if (choice.equals("3")) {
                    removeRuleMenu(scanner, store);
                } else if (choice.equals("4")) {
                    showRules(store);
                } else if (choice.equals("5")) {
                    checker.check();
                } else if (choice.equals("6")) {
                    System.out.println("Running. Press Ctrl+C to stop.");
                    while (true) {
                        // Time is counted in milliseconds since 1970-01-01 00:00 UTC.
                        // That moment is a multiple of 4 hours, so dividing by fourHours
                        // lines up with the 00:00, 04:00, 08:00 ... UTC shop updates.
                        long now = System.currentTimeMillis();
                        long next = (now - offset) / fourHours * fourHours + fourHours + offset;
                        System.out.println("Next check at " + new Date(next));

                        // Wait until then (plus 1 second so we never wake up early)
                        Thread.sleep(next - now + 1000);

                        try {
                            checker.check();
                        } catch (Exception e) {
                            System.out.println("Check failed: " + e.getMessage());
                        }
                    }
                } else if (choice.equals("7")) {
                    running = false;
                } else {
                    System.out.println("Please enter a number from 1 to 7.");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        scanner.close();
    }
}
