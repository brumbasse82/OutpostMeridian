package dk.novaforge.model;

import java.util.Objects;

public abstract class Item {
    private final String id;
    private final String name;
    private final String description;
    private final double unitWeight;
    private final Category category;
    private int quantity;
    private final int maxStack;

    protected Item(String id, String name, String description, double unitWeight,
                   Category category, int quantity, int maxStack) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID må ikke være tomt.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Navn må ikke være tomt.");
        if (unitWeight < 0) throw new IllegalArgumentException("Vægt kan ikke være negativ.");
        if (quantity < 1 || maxStack < 1 || quantity > maxStack)
            throw new IllegalArgumentException("Ugyldigt antal eller stack-størrelse.");

        this.id = id;
        this.name = name;
        this.description = Objects.requireNonNullElse(description, "");
        this.unitWeight = unitWeight;
        this.category = Objects.requireNonNull(category);
        this.quantity = quantity;
        this.maxStack = maxStack;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getUnitWeight() { return unitWeight; }
    public Category getCategory() { return category; }
    public int getQuantity() { return quantity; }
    public int getMaxStack() { return maxStack; }
    public double getTotalWeight() { return unitWeight * quantity; }

    public void setQuantity(int quantity) {
        if (quantity < 1 || quantity > maxStack)
            throw new IllegalArgumentException("Antallet skal være mellem 1 og " + maxStack + ".");
        this.quantity = quantity;
    }

    public abstract String getTypeCode();
    public abstract String getExtraData();

    @Override
    public String toString() {
        return name + " (" + category + "), " + quantity + " stk., "
                + String.format("%.2f kg", getTotalWeight());
    }
}
