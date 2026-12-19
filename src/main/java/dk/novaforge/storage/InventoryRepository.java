package dk.novaforge.storage;

import dk.novaforge.model.*;
import dk.novaforge.service.Inventory;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class InventoryRepository {
    private final Path file;

    public InventoryRepository(String fileName) {
        this.file = Path.of(fileName);
    }

    // Formatet er semikolonsepareret. Tekstfelter Base64-kodes, så semikolon ikke ødelægger filen.
    public void save(Inventory inventory) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("SLOTS;" + inventory.getAvailableSlots());
        for (Item item : inventory.getItems()) {
            String name = encode(item.getName());
            String description = encode(item.getDescription());
            lines.add(String.join(";",
                    item.getTypeCode(), item.getId(), name, description,
                    Double.toString(item.getUnitWeight()), Integer.toString(item.getQuantity()),
                    item.getExtraData()));
        }
        Path parent = file.getParent();
        if (parent != null) Files.createDirectories(parent);
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    public void loadInto(Inventory inventory) throws IOException {
        if (!Files.exists(file)) return;
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty()) return;
        int slots = Integer.parseInt(lines.get(0).split(";")[1]);
        List<Item> loaded = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            String[] p = lines.get(i).split(";", -1);
            String type = p[0];
            String id = p[1];
            String name = decode(p[2]);
            String description = decode(p[3]);
            double weight = Double.parseDouble(p[4]);
            int quantity = Integer.parseInt(p[5]);

            switch (type) {
                case "WEAPON" -> loaded.add(new Weapon(id, name, description, weight,
                        HandUse.valueOf(p[6]), Integer.parseInt(p[7])));
                case "TOOL" -> loaded.add(new Tool(id, name, description, weight, HandUse.valueOf(p[6])));
                case "ARMOR" -> loaded.add(new Armor(id, name, description, weight,
                        Category.valueOf(p[7]), Integer.parseInt(p[6])));
                case "CONSUMABLE" -> loaded.add(new Consumable(id, name, description, weight,
                        quantity, Integer.parseInt(p[6])));
                default -> throw new IOException("Ukendt genstandstype i filen: " + type);
            }
        }
        try {
            inventory.replaceAll(loaded, slots);
        } catch (RuntimeException ex) {
            throw new IOException("De gemte inventory-data er ugyldige: " + ex.getMessage(), ex);
        }
    }

    private String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
