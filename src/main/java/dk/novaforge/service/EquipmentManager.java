package dk.novaforge.service;

import dk.novaforge.model.*;
import java.util.Optional;

public class EquipmentManager {
    private Item primaryHand;
    private Item offHand;
    private Item twoHands;

    public void equip(Item item, Inventory inventory) {
        if (inventory.findById(item.getId()).isEmpty())
            throw new IllegalArgumentException("Genstanden skal være i inventory først.");
        if (!(item instanceof HandEquippable handItem))
            throw new IllegalArgumentException("Denne genstand kan ikke udstyres i hænderne.");

        switch (handItem.getHandUse()) {
            case PRIMARY -> {
                if (twoHands != null) throw new IllegalStateException("Tohåndsudstyr bruger begge hænder.");
                primaryHand = item;
            }
            case OFF_HAND -> {
                if (twoHands != null) throw new IllegalStateException("Tohåndsudstyr bruger begge hænder.");
                offHand = item;
            }
            case TWO_HANDED -> {
                primaryHand = null;
                offHand = null;
                twoHands = item;
            }
        }
    }

    public void unequipAll() {
        primaryHand = null;
        offHand = null;
        twoHands = null;
    }

    public Optional<Item> getPrimaryHand() { return Optional.ofNullable(primaryHand); }
    public Optional<Item> getOffHand() { return Optional.ofNullable(offHand); }
    public Optional<Item> getTwoHands() { return Optional.ofNullable(twoHands); }
}
