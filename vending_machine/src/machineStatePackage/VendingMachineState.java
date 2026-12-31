package machineStatePackage;

import utitlityPackage.Coin;
import utitlityPackage.OperationResult;

public interface VendingMachineState {

    OperationResult insertCoin(VendingMachineContext vendingMachineContext, Coin coin);

    OperationResult selectItem(VendingMachineContext vendingMachineContext, int shelfCode);

    OperationResult dispenseItem(VendingMachineContext vendingMachineContext);

    OperationResult cancelTransaction(VendingMachineContext vendingMachineContext);
}
