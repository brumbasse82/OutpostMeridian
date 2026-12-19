package dk.novaforge.model;

public class Consumable extends Item {
    public Consumable(String id, String name, String description, double unitWeight,
                      int quantity, int maxStack) {
        super(id, name, description, unitWeight, Category.CONSUMABLE, quantity, maxStack);
    }

    public Consumable withQuantity(int quantity) {
        return withQuantity(getId(), quantity);
    }

    public Consumable withQuantity(String id, int quantity) {
        return new Consumable(id, getName(), getDescription(), getUnitWeight(), quantity, getMaxStack());
    }

    @Override public String getTypeCode() { return "CONSUMABLE"; }
    @Override public String getExtraData() { return Integer.toString(getMaxStack()); }
}
