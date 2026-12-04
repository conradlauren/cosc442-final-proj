package edu.towson.cosc442.halls7800.item;

import java.util.ArrayList;
import java.util.List;

//Lauren
//Provides read-only inventory queries using item copies rather than exposing the owned pack.
public final class InventoryView {

    private final List<Item> items;
    private final int capacity;

    //Lauren
    //Copies the pack contents so the view cannot retain the mutable Inventory object.
    public InventoryView(Inventory inventory) {
        this(inventory.items(), inventory.capacity());
    }

    public InventoryView(List<Item> items, int capacity) {
        this.items = items.stream().map(Item::copy).toList();
        this.capacity = capacity;
    }

    public Item get(int index) {
        return index >= 0 && index < items.size() ? items.get(index).copy() : null;
    }

    public <T extends Item> List<T> ofType(Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Item item : items) {
            if (!type.isInstance(item)) {
                continue;
            }
            result.add(type.cast(item.copy()));
        }
        return List.copyOf(result);
    }

    public List<Item> items() {
        List<Item> result = new ArrayList<>();
        for (Item item : items) {
            result.add(item.copy());
        }
        return List.copyOf(result);
    }

    public boolean canAdd(Item item) {
        if (item.isStackable()) {
            for (Item existing : items) {
                if (existing.canStackWith(item)) {
                    return true;
                }
            }
        }
        return items.size() < capacity;
    }

    public int size() {
        return items.size();
    }

    public int capacity() {
        return capacity;
    }

    public boolean isFull() {
        return items.size() >= capacity;
    }
}
