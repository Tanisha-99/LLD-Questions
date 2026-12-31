package productFactory;

public class ItemShelf {
    private final int code;
    private Item item;
    private int quantity;

    public ItemShelf(int code) {
        this.code = code;
        this.quantity = 0;
    }

    public boolean isEmpty() {
        return item == null || quantity == 0;
    }

    public Boolean getIsSoldOut() {
        return quantity == 0;
    }

    public int getCode() {
        return code;
    }

    public Item getItem() {
        return item;
    }

    public void addItem(Item item, int quantity) {
        if(item == null || quantity <= 0) {
            throw new IllegalArgumentException("Invalid item or quantity");
        }

        if(!isEmpty() && item.getItemType() != this.item.getItemType()) {
            throw new IllegalArgumentException("A different item already exists on this shelf");
        }

        this.item = item;
        this.quantity += quantity;
    }

    public Item dispenseItem() {
        if(isEmpty()) {
            throw new IllegalStateException(
                    "Shelf is empty"
            );
        }

        Item dispensedItem = item;
        quantity--;

        if(quantity == 0) {
            item = null;
        }

        return dispensedItem;
    }

    // Used when a dispensing failure requires rollback.
    public void restoreItem(Item item) {
        if(item == null) {
            throw new IllegalArgumentException("Invalid item");
        }

        if (this.item != null &&
                this.item.getItemType() != item.getItemType()) {
            throw new IllegalStateException(
                    "Cannot restore a different product"
            );
        }

        this.item = item;
        this.quantity++;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity() {
        this.quantity = quantity;
    }
}
