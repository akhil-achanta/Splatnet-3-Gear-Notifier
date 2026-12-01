package com.splatnet.gearnotifier;

import java.util.ArrayList;

/** Does one full check: get the shop, find gear that matches a rule, email anything new.
*/
public class GearChecker {
    private String shopUrl;
    private String userAgent;
    private PreferenceStore store;
    private EmailNotifier notifier;

    public GearChecker(String shopUrl, String userAgent, PreferenceStore store, EmailNotifier notifier) {
        this.shopUrl = shopUrl;
        this.userAgent = userAgent;
        this.store = store;
        this.notifier = notifier;
    }

    /** Returns the first rule that matches the item, or null if none match. */
    public static Rule findMatchingRule(GearItem item, ArrayList<Rule> rules) {
        for (Rule rule : rules) {
            if (rule.matches(item)) {
                return rule;
            }
        }
        return null;
    }

    public void check() throws Exception {
        ArrayList<GearItem> shop = ShopReader.read(shopUrl, userAgent);
        ArrayList<Rule> rules = store.getRules();
        ArrayList<String> notified = store.getNotified();

        // Gear that matches a rule and that we have not emailed about yet.
        // freshRules.get(i) is the rule that matched fresh.get(i).
        ArrayList<GearItem> fresh = new ArrayList<GearItem>();
        ArrayList<Rule> freshRules = new ArrayList<Rule>();
        for (GearItem item : shop) {
            Rule rule = findMatchingRule(item, rules);
            if (rule != null && !notified.contains(item.getKey())) {
                fresh.add(item);
                freshRules.add(rule);
            }
        }

        if (fresh.size() > 0) {
            notifier.send(fresh, freshRules);
            for (GearItem item : fresh) {
                notified.add(item.getKey());
            }
            System.out.println("Emailed about " + fresh.size() + " item(s).");
        } else {
            System.out.println("Checked " + shop.size() + " shop item(s): nothing new.");
        }

        // Forget gear that left the shop so it can notify again if it returns
        ArrayList<String> stillInShop = new ArrayList<String>();
        for (String key : notified) {
            for (GearItem item : shop) {
                if (item.getKey().equals(key)) {
                    stillInShop.add(key);
                    break;
                }
            }
        }
        store.setNotified(stillInShop);
    }
}
