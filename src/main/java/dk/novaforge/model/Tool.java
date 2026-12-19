package dk.novaforge.model;

public class Tool extends Item implements HandEquippable {
    private final HandUse handUse;

    public Tool(String id, String name, String description, double weight, HandUse handUse) {
        super(id, name, description, weight, Category.TOOL, 1, 1);
        this.handUse = handUse;
    }

    @Override public HandUse getHandUse() { return handUse; }
    @Override public String getTypeCode() { return "TOOL"; }
    @Override public String getExtraData() { return handUse.name(); }
}
