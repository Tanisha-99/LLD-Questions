package managers;

import productFactory.Item;
import productFactory.ItemShelf;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class Inventory {
   Map<Integer, ItemShelf> shelves;
   private int nextShelfCode;

    public Inventory(int shelfCount) {
        if(shelfCount <= 0) {
            throw new IllegalArgumentException("invalid shelf count");
        }

        this.shelves = new HashMap<Integer, ItemShelf>();
        this.nextShelfCode = 101;
        initialiseEmptyInventory(shelfCount);
    }

    private void initialiseEmptyInventory(int itemCount) {
        for(int i = 0; i < itemCount; i++) {
            addItemShelf();
        }
    }

    public ItemShelf addItemShelf() {
        ItemShelf itemShelf = new ItemShelf(nextShelfCode);
        shelves.put(nextShelfCode, itemShelf);
        nextShelfCode++;
        return itemShelf;
    }

    public ItemShelf getItemShelf(int itemCode) {
        ItemShelf itemShelf = shelves.get(itemCode);

        if (itemShelf == null) {
            throw new IllegalArgumentException(
                    "Invalid shelf code: " + itemCode
            );
        }

        return itemShelf;
    }


    //this could have been done in shelves manager
    public void addItem(int code, Item item, int quantity) {
        getItemShelf(code).addItem(item, quantity);
    }

    public Item dispenseItem(int code) {
        return getItemShelf(code).dispenseItem();
    }

    public boolean hasItems() {
        for(ItemShelf itemShelf : shelves.values()){
            if(!itemShelf.isEmpty()) return true;
        }
        return false;
    }

    public Map<Integer, String> getInventorySnapshot() {
        Map<Integer, String> snapshot = new TreeMap<>();

        for (ItemShelf shelf : shelves.values()) {
            Item item = shelf.getItem();

            String description = item == null
                    ? "EMPTY"
                    : item.getItemType() + " x " +
                    shelf.getQuantity();

            snapshot.put(shelf.getCode(), description);
        }

        return Collections.unmodifiableMap(snapshot);
    }
}
