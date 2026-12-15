package machineStatePackage;

import utitlityPackage.Coin;
import utitlityPackage.OperationResult;

public abstract class AbstractVendingMachineState
        implements VendingMachineState {

    @Override
    public OperationResult insertCoin(
            VendingMachineContext context, Coin coin) {

        return OperationResult.failure(
                "Cannot insert coin in current state"
        );
    }

    @Override
    public OperationResult selectItem(
            VendingMachineContext context, int shelfCode) {

        return OperationResult.failure(
                "Cannot select item in current state"
        );
    }

    @Override
    public OperationResult dispenseItem(
            VendingMachineContext context) {

        return OperationResult.failure(
                "Cannot dispense item in current state"
        );
    }

    @Override
    public OperationResult cancelTransaction(
            VendingMachineContext context) {

        return OperationResult.failure(
                "Cannot cancel transaction in current state"
        );
    }
}
