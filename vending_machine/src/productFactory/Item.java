package productFactory;

public class Item {
    private final ItemType itemType;
    private final int price;

    public Item(ItemType itemType, int price) {
        if(itemType == null || price <= 0) {
            throw new IllegalArgumentException("Invalid item details");
        }

        this.itemType = itemType;
        this.price = price;
    }

    public ItemType getItemType() {
        return itemType;
    }

    public int getPrice() {
        return price;
    }
}
