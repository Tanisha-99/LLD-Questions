package machineStatePackage;

import utitlityPackage.OperationResult;

public class ItemSelectedState
        extends AbstractVendingMachineState {

    @Override
    public OperationResult dispenseItem(
            VendingMachineContext context) {

        context.setState(new DispensingState());

        return context.completePurchase();
    }

    @Override
    public OperationResult cancelTransaction(
            VendingMachineContext context) {

        return context.refund();
    }
}
