package dk.novaforge.model;

public class Weapon extends Item implements HandEquippable {
    private final HandUse handUse;
    private final int damage;

    public Weapon(String id, String name, String description, double weight,
                  HandUse handUse, int damage) {
        super(id, name, description, weight, Category.WEAPON, 1, 1);
        this.handUse = handUse;
        this.damage = damage;
    }

    @Override public HandUse getHandUse() { return handUse; }
    public int getDamage() { return damage; }
    @Override public String getTypeCode() { return "WEAPON"; }
    @Override public String getExtraData() { return handUse.name() + ";" + damage; }
}
