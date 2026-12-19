package dk.novaforge.service;

import dk.novaforge.model.*;
import java.util.*;

public class Inventory {
    public static final double MAX_WEIGHT = 60.0;
    public static final int MAX_SLOTS = 160;
    public static final int START_SLOTS = 40;

    private final List<Item> items = new ArrayList<>();
    private int availableSlots = START_SLOTS;

    public List<Item> getItems() { return Collections.unmodifiableList(items); }
    public int getAvailableSlots() { return availableSlots; }

    public double getTotalWeight() {
        return items.stream().mapToDouble(Item::getTotalWeight).sum();
    }

    public int getUsedSlots() {
        return items.stream().mapToInt(item ->
                (int) Math.ceil((double) item.getQuantity() / item.getMaxStack())).sum();
    }

    public void unlockSlots(int amount) {
        if (amount <= 0) throw new IllegalArgumentException("Antallet af slots skal være positivt.");
        if (availableSlots + amount > MAX_SLOTS)
            throw new IllegalArgumentException("Du kan højst have " + MAX_SLOTS + " slots.");
        availableSlots += amount;
    }

    public void addItem(Item item) {
        Objects.requireNonNull(item, "Genstanden må ikke være null.");
        if (getTotalWeight() + item.getTotalWeight() > MAX_WEIGHT)
            throw new IllegalStateException("Genstanden overskrider bærevægten på 60 kg.");

        if (item instanceof Consumable incoming) {
            addConsumable(incoming);
            return;
        }
        if (getUsedSlots() + 1 > availableSlots)
            throw new IllegalStateException("Der er ikke flere ledige inventory-slots.");
        if (findById(item.getId()).isPresent())
            throw new IllegalArgumentException("Et item med dette ID findes allerede.");
        items.add(item);
    }

    private void addConsumable(Consumable incoming) {
        int remaining = incoming.getQuantity();

        for (int i = 0; i < items.size() && remaining > 0; i++) {
            Item current = items.get(i);
            if (current instanceof Consumable stack
                    && stack.getName().equalsIgnoreCase(incoming.getName())
                    && stack.getUnitWeight() == incoming.getUnitWeight()
                    && stack.getQuantity() < stack.getMaxStack()) {
                int space = stack.getMaxStack() - stack.getQuantity();
                int moved = Math.min(space, remaining);
                stack.setQuantity(stack.getQuantity() + moved);
                remaining -= moved;
            }
        }

        while (remaining > 0) {
            if (getUsedSlots() + 1 > availableSlots)
                throw new IllegalStateException("Der er ikke plads til hele stakken.");
            int amount = Math.min(remaining, incoming.getMaxStack());
            items.add(incoming.withQuantity(UUID.randomUUID().toString().substring(0, 8), amount));
            remaining -= amount;
        }
    }

    public boolean removeItem(String id) {
        return items.removeIf(item -> item.getId().equalsIgnoreCase(id));
    }

    public Optional<Item> findById(String id) {
        return items.stream().filter(item -> item.getId().equalsIgnoreCase(id)).findFirst();
    }

    public List<Item> searchByName(String text) {
        String query = text.toLowerCase();
        return items.stream().filter(item -> item.getName().toLowerCase().contains(query)).toList();
    }

    public List<Item> sortedByName() {
        return items.stream().sorted(Comparator.comparing(Item::getName, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    public List<Item> sortedByWeight() {
        return items.stream().sorted(Comparator.comparingDouble(Item::getTotalWeight)).toList();
    }

    public List<Item> sortedByCategory() {
        return items.stream().sorted(Comparator.comparing(item -> item.getCategory().name())).toList();
    }

    public void replaceAll(List<Item> loadedItems, int loadedSlots) {
        if (loadedSlots < START_SLOTS || loadedSlots > MAX_SLOTS)
            throw new IllegalArgumentException("Ugyldigt antal slots i gemte data.");
        items.clear();
        availableSlots = loadedSlots;
        for (Item item : loadedItems) addItem(item);
    }
}
