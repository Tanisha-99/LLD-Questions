package machineStatePackage;

import productFactory.Item;
import productFactory.ItemShelf;
import utitlityPackage.Coin;
import utitlityPackage.OperationResult;

public class HasMoneyState extends AbstractVendingMachineState{

    @Override
    public OperationResult insertCoin(
            VendingMachineContext context, Coin coin) {

        context.getTransaction().addCoin(coin);

        return OperationResult.success(
                "Coin inserted. Balance: " +
                        context.getTransaction().getTotalAmount()
        );
    }

    @Override
    public OperationResult selectItem(
            VendingMachineContext context, int shelfCode) {

        ItemShelf shelf;

        try {
            shelf = context.getInventory()
                    .getItemShelf(shelfCode);
        } catch (IllegalArgumentException e) {
            return OperationResult.failure(
                    "Invalid shelf code"
            );
        }

        if (shelf.isEmpty()) {
            return OperationResult.failure(
                    "Selected item is out of stock"
            );
        }

        Item item = shelf.getItem();

        int balance = context.getTransaction()
                .getTotalAmount();

        if (balance < item.getPrice()) {
            return OperationResult.failure(
                    "Insufficient balance. Required: " +
                            item.getPrice() + ", available: " + balance
            );
        }

        int change = balance - item.getPrice();

        // Check whether exact change can be returned.
        if (context.calculateChange(change) == null) {
            return OperationResult.failure(
                    "Machine does not have sufficient change"
            );
        }

        context.getTransaction().selectShelf(shelfCode);

        context.setState(new ItemSelectedState());

        return OperationResult.success(
                "Selected: " + item.getItemType()
        );
    }

    @Override
    public OperationResult cancelTransaction(
            VendingMachineContext context) {

        return context.refund();
    }
}
