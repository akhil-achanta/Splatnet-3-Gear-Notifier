package com.splatnet.gearnotifier;

/* An object from this class will represent one piece of gear in the shop. 
 * It's just an object to hold data.
*/
public class GearItem {
    private String id;
    private String name;
    private String brand;
    private String type;
    private String ability;
    private int price;
    private String section; // "Daily Drop" or "Limited"

    public GearItem(String id, String name, String brand, String type,
                    String ability, int price, String section) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.type = type;
        this.ability = ability;
        this.price = price;
        this.section = section;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public String getType() {
        return type;
    }

    public String getAbility() {
        return ability;
    }

    public int getPrice() {
        return price;
    }

    public String getSection() {
        return section;
    }

    /**
     * Unique key for "have we already emailed about this?".
     * The same gear can show up again later with a different ability,
     * so the key includes the ability.
     * I don't think the same gear can show up twice but just in case
     */
    
    public String getKey() {
        return id + "|" + ability;
    }

    public String toString() {
        return name + " (" + brand + ", " + type + ") | " + ability + " | "
                + price + " coins | " + section + " | id: " + id;
    }
}
