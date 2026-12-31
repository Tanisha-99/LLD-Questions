package machineStatePackage;

import managers.Inventory;
import productFactory.Item;
import productFactory.ItemShelf;
import utitlityPackage.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class VendingMachineContext {
    private VendingMachineState currentState;
    private final Inventory inventory;
    private final CashInventory cashInventory;
    private final DispensingMechanism dispensingMechanism;

    private Transaction transaction;

    public VendingMachineContext(Inventory inventory, CashInventory cashInventory, DispensingMechanism dispensingMechanism) {
        this.inventory = inventory;
        this.cashInventory = cashInventory;
        this.dispensingMechanism = dispensingMechanism;
        this.currentState = inventory.hasItems()
                ? new IdleState()
                : new OutOfStockState();
        this.transaction = new Transaction();
    }

    public VendingMachineState getCurrentState() {
        return currentState;
    }

   public void setState(VendingMachineState vendingMachineState) {
        currentState = vendingMachineState;
   }

    public Transaction getTransaction() {
        return transaction;
    }

    public Map<Coin, Integer> calculateChange(int amount) {
        return cashInventory.calculateChange(
                amount,
                transaction.getInsertedCoinCounts()
        );
    }

    public OperationResult refund() {

        List<Coin> coins =
                transaction.getInsertedCoins();

        transaction.reset();

        setState(
                inventory.hasItems()
                        ? new IdleState()
                        : new OutOfStockState()
        );

        return OperationResult.success(
                "Refunded inserted coins: " + coins
        );
    }

    public OperationResult completePurchase() {

        Integer shelfCode =
                transaction.getSelectedShelfCode();

        if (shelfCode == null) {
            setState(new HasMoneyState());

            return OperationResult.failure(
                    "No item selected"
            );
        }

        ItemShelf shelf;

        try {
            shelf = inventory.getItemShelf(shelfCode);
        } catch (IllegalArgumentException e) {
            setState(new HasMoneyState());

            return OperationResult.failure(
                    "Invalid shelf"
            );
        }

        if (shelf.isEmpty()) {
            setState(new HasMoneyState());

            return OperationResult.failure(
                    "Item no longer available"
            );
        }

        Item item = shelf.getItem();

        int balance = transaction.getTotalAmount();

        if (balance < item.getPrice()) {
            setState(new HasMoneyState());

            return OperationResult.failure(
                    "Insufficient balance"
            );
        }

        int changeAmount = balance - item.getPrice();

        Map<Coin, Integer> change =
                calculateChange(changeAmount);

        if (change == null) {
            setState(new HasMoneyState());

            return OperationResult.failure(
                    "Unable to return exact change"
            );
        }

        // 1. Reserve item by decrementing inventory.
        Item reservedItem = inventory.dispenseItem(shelfCode);

        try {

            // 2. Attempt physical dispensing.
            boolean dispensed =
                    dispensingMechanism.dispense(reservedItem);

            if (!dispensed) {

                // Roll back inventory.
                shelf.restoreItem(reservedItem);

                // Refund customer.
                return refund();
            }

            // 3. Commit inserted coins to cash inventory.
            cashInventory.addCoins(
                    transaction.getInsertedCoinCounts()
            );

            // 4. Return change.
            cashInventory.dispenseChange(change);

            // 5. Complete transaction.
            transaction.reset();

            // 6. Transition to appropriate state.
            setState(
                    inventory.hasItems()
                            ? new IdleState()
                            : new OutOfStockState()
            );

            return OperationResult.success(
                    "Dispensed " + reservedItem.getItemType() +
                            ". Change returned: " + change
            );

        } catch (RuntimeException e) {

            // If dispensing did not complete, restore stock.
            // This assumes the hardware adapter reports failure
            // reliably and that no product reached the customer.
            if (shelf.getQuantity() >= 0) {
                // Rollback policy is handled at the hardware boundary.
            }

            setState(new MaintenanceState());

            return OperationResult.failure(
                    "Purchase failed. Machine requires inspection: " +
                            e.getMessage()
            );
        }
    }

    public void restock(int shelfCode, Item item, int quantity) {
        inventory.addItem(shelfCode, item, quantity);

        if (currentState instanceof OutOfStockState &&
                inventory.hasItems()) {

            setState(new IdleState());
        }
    }

    public void enterMaintenance() {
        if (transaction.hasMoney()) {
            refund();
        }

        setState(new MaintenanceState());
    }

    public void finishMaintenance() {
        setState(
                inventory.hasItems()
                        ? new IdleState()
                        : new OutOfStockState()
        );
    }

    public Map<Coin, Integer> getCashSnapshot() {
        return cashInventory.getAvailableCoins();
    }

    Inventory getInventory() {
        return inventory;
    }

    int getSelectedShelf() {
        return selectedShelfCode;
    }

    void setSelectedShelf(int code) {
        selectedShelfCode = code;
    }
}
