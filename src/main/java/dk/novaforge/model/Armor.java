package dk.novaforge.model;

public class Armor extends Item {
    private final int protection;

    public Armor(String id, String name, String description, double weight,
                 Category category, int protection) {
        super(id, name, description, weight, category, 1, 1);
        if (category != Category.HELMET && category != Category.SUIT)
            throw new IllegalArgumentException("Rustning skal være hjelm eller dragt.");
        this.protection = protection;
    }

    public int getProtection() { return protection; }
    @Override public String getTypeCode() { return "ARMOR"; }
    @Override public String getExtraData() { return protection + ";" + getCategory().name(); }
}
