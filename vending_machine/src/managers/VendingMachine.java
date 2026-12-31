package managers;

import machineStatePackage.VendingMachineContext;
import productFactory.Item;
import utitlityPackage.CashInventory;
import utitlityPackage.Coin;
import utitlityPackage.DispensingMechanism;
import utitlityPackage.OperationResult;

public class VendingMachine {

    private final Inventory inventory;
    private final CashInventory cashInventory;
    private final VendingMachineContext context;

    public VendingMachine(
            int shelfCount,
            DispensingMechanism dispensingMechanism) {

        inventory = new Inventory(shelfCount);
        cashInventory = new CashInventory();

        context = new VendingMachineContext(
                inventory,
                cashInventory,
                dispensingMechanism
        );
    }

    public synchronized OperationResult insertCoin(Coin coin) {
        return context.getCurrentState()
                .insertCoin(context, coin);
    }

    public synchronized OperationResult selectItem(int shelfCode) {
        return context.getCurrentState()
                .selectItem(context, shelfCode);
    }

    public synchronized OperationResult dispense() {
        return context.getCurrentState()
                .dispenseItem(context);
    }

    public synchronized OperationResult refund() {
        return context.getCurrentState()
                .cancelTransaction(context);
    }

    // Administrative operations

    public synchronized void restock(
            int shelfCode, Item item, int quantity) {

        context.restock(shelfCode, item, quantity);
    }

    public synchronized void loadCoins(
            Coin coin, int quantity) {

        cashInventory.loadCoins(coin, quantity);
    }

    public synchronized void enterMaintenance() {
        context.enterMaintenance();
    }

    public synchronized void finishMaintenance() {
        context.finishMaintenance();
    }

    public synchronized void showInventory() {
        System.out.println("\n--- Inventory ---");

        inventory.getInventorySnapshot()
                .forEach((code, description) ->
                        System.out.println(
                                "Shelf " + code + ": " + description
                        )
                );
    }

    public synchronized void showCashInventory() {
        System.out.println("\n--- Cash Inventory ---");

        cashInventory.getAvailableCoins()
                .forEach((coin, count) ->
                        System.out.println(
                                coin + " : " + count
                        )
                );
    }

    public synchronized String getCurrentStateName() {
        return context.getCurrentState()
                .getClass().getSimpleName();
    }
}