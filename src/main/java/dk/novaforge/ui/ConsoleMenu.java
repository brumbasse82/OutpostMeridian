package dk.novaforge.ui;

import dk.novaforge.model.*;
import dk.novaforge.service.*;
import dk.novaforge.storage.InventoryRepository;
import java.io.IOException;
import java.util.*;

public class ConsoleMenu {
    private final Scanner scanner = new Scanner(System.in);
    private final Inventory inventory = new Inventory();
    private final EquipmentManager equipment = new EquipmentManager();
    private final InventoryRepository repository = new InventoryRepository("data/inventory.txt");

    public void start() {
        try {
            repository.loadInto(inventory);
            System.out.println("Gemte data er indlæst.");
        } catch (IOException | RuntimeException ex) {
            System.out.println("Kunne ikke indlæse data: " + ex.getMessage());
        }

        boolean running = true;
        while (running) {
            showStatus();
            System.out.println("\n1. Vis genstande  2. Tilføj en eksempelgenstand  3. Fjern genstand");
            System.out.println("4. Søg  5. Sortér  6. Udvid lagerplads  7. Udstyr våben/værktøj");
            System.out.println("8. Vis udstyr  9. Gem  0. Afslut");
            System.out.print("Vælg: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1" -> showItems(inventory.getItems());
                    case "2" -> addSampleItem();
                    case "3" -> removeItem();
                    case "4" -> search();
                    case "5" -> sort();
                    case "6" -> unlockSlots();
                    case "7" -> equip();
                    case "8" -> showEquipment();
                    case "9" -> save();
                    case "0" -> { save(); running = false; }
                    default -> System.out.println("Ugyldigt valg. Vælg et tal fra menuen.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("Handlingen kunne ikke udføres: " + ex.getMessage());
            }
        }
        System.out.println("Programmet er afsluttet.");
    }

    private void showStatus() {
        System.out.printf("%nVægt: %.2f / %.2f kg | Pladser: %d / %d%n",
                inventory.getTotalWeight(), Inventory.MAX_WEIGHT,
                inventory.getUsedSlots(), inventory.getAvailableSlots());
    }

    private void showItems(List<Item> items) {
        if (items.isEmpty()) {
            System.out.println("Lageret er tomt.");
            return;
        }
        items.forEach(item -> System.out.println(item + " | ID: " + item.getId()));
    }

    private void addSampleItem() {
        System.out.println("Vælg: 1) Energiceller 2) Medicinsk pakke 3) Laser-værktøj 4) Plasma-riffel");
        String type = scanner.nextLine().trim();
        String id = UUID.randomUUID().toString().substring(0, 8);
        switch (type) {
            case "1" -> inventory.addItem(new Consumable(id, "Energicelle", "Standard energicelle",
                    0.25, 5, 10));
            case "2" -> inventory.addItem(new Consumable(id, "Medicinsk pakke", "Førstehjælp",
                    0.5, 2, 5));
            case "3" -> inventory.addItem(new Tool(id, "Laser-værktøj", "Multifunktionelt værktøj",
                    2.5, HandUse.PRIMARY));
            case "4" -> inventory.addItem(new Weapon(id, "Plasma-riffel", "Standard ekspeditionsvåben",
                    4.5, HandUse.TWO_HANDED, 35));
            default -> System.out.println("Ukendt type.");
        }
    }

    private void removeItem() {
        System.out.print("Indtast ID: ");
        if (!inventory.removeItem(scanner.nextLine().trim()))
            System.out.println("Ingen genstand med det ID blev fundet.");
        else System.out.println("Genstanden er fjernet.");
    }

    private void search() {
        System.out.print("Søgetekst: ");
        showItems(inventory.searchByName(scanner.nextLine().trim()));
    }

    private void sort() {
        System.out.println("1) Navn 2) Vægt 3) Kategori");
        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1" -> showItems(inventory.sortedByName());
            case "2" -> showItems(inventory.sortedByWeight());
            case "3" -> showItems(inventory.sortedByCategory());
            default -> System.out.println("Ugyldigt sorteringsvalg.");
        }
    }

    private void unlockSlots() {
        System.out.print("Hvor mange pladser vil du tilføje? ");
        int amount = Integer.parseInt(scanner.nextLine().trim());
        inventory.unlockSlots(amount);
        System.out.println("Lagerpladsen er udvidet.");
    }

    private void equip() {
        System.out.print("Indtast ID på værktøj/våben: ");
        String id = scanner.nextLine().trim();
        Item item = inventory.findById(id).orElseThrow(() ->
                new IllegalArgumentException("Genstanden findes ikke."));
        equipment.equip(item, inventory);
        System.out.println("Genstanden er udstyret.");
    }

    private void showEquipment() {
        System.out.println("Primær hånd: " + equipment.getPrimaryHand().map(Item::getName).orElse("Tom"));
        System.out.println("Sekundær hånd: " + equipment.getOffHand().map(Item::getName).orElse("Tom"));
        System.out.println("Tohånds: " + equipment.getTwoHands().map(Item::getName).orElse("Tom"));
    }

    private void save() {
        try {
            repository.save(inventory);
            System.out.println("Lageret er gemt.");
        } catch (IOException ex) {
            System.out.println("Kunne ikke gemme data: " + ex.getMessage());
        }
    }
}
