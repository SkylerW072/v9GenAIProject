package snailsoup;

import java.util.EnumMap;
import java.util.Map;

/**
 * Simple inventory tracked by ItemType. All counts start at zero.
 */
public class Inventory {
    private final Map<ItemType, Integer> map = new EnumMap<>(ItemType.class);

    public Inventory() {
        for (ItemType t : ItemType.values()) map.put(t, 0);
    }

    public int get(ItemType t) { return map.getOrDefault(t, 0); }

    public void set(ItemType t, int v) { map.put(t, Math.max(0, v)); }

    public void add(ItemType t, int delta) { map.put(t, Math.max(0, map.getOrDefault(t, 0) + delta)); }

    public void increment(ItemType t) { add(t, 1); }
}
