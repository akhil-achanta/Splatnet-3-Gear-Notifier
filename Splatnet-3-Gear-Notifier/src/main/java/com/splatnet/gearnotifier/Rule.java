package com.splatnet.gearnotifier;

/**
 * One notification rule: a gear type, a gear piece (or any), and an ability.
 *  - type is always filled in: "head", "clothing", or "shoes"
 *  - gear is a gear name or id, or "" to mean any gear of that type
 *  - ability is always filled in: the gear's main ability (there's no point to this otherwise)
 *
 * Examples:
 *   type "shoes", gear "",             ability "Stealth Jump"  -> any shoes with Stealth Jump
 *   type "head",  gear "Annaki Beret", ability "Quick Respawn" -> that headgear with qr
 */
public class Rule {
    private String type;     // "head", "clothing", or "shoes"
    private String gear;     // gear name or id, "" = any gear of that type
    private String ability;  // main ability name

    public Rule(String type, String gear, String ability) {
        this.type = clean(type);
        this.gear = clean(gear);
        this.ability = clean(ability);
    }

    //These "clean"s are probably not necessary but just in case I guess
    public String getType() {
        return clean(type);
    }

    public String getGear() {
        return clean(gear);
    }

    public String getAbility() {
        return clean(ability);
    }

    // True if the shop item matches the type, the gear (if one is set), and the ability.
    public boolean matches(GearItem item) {
        if (!getGear().equals("") //skips this if slot is blank since that means any gear
                && !getGear().equalsIgnoreCase(item.getName())
                && !getGear().equalsIgnoreCase(item.getId())) {
            return false;
        }
        // The shop calls types HeadGear, ClothingGear, and ShoesGear
        if (!getType().equals("") && !item.getType().equalsIgnoreCase(getType() + "Gear")) {
            return false;
        }
        if (!getAbility().equals("") && !getAbility().equalsIgnoreCase(item.getAbility())) {
            return false;
        }
        return true;
    }

    // True if the other rule has the same three fields (ignoring upper/lower case).
    public boolean sameAs(Rule other) {
        return getType().equalsIgnoreCase(other.getType())
                && getGear().equalsIgnoreCase(other.getGear())
                && getAbility().equalsIgnoreCase(other.getAbility());
    }

    public String toString() {
        //if gear is empty than output it as "any"
        String gearText;
        if (getGear().equals("")) {
            gearText = "any";
        } else {
            gearText = getGear();
        }


        return "type: " + getType() + " | gear: " + gearText + " | ability: " + getAbility();
    }

    // Turns null into "" and removes extra spaces.
    private static String clean(String text) {
        if (text == null) {
            return "";
        }
        return text.trim();
    }
}
