package machineStatePackage;

import utitlityPackage.Coin;
import utitlityPackage.OperationResult;

public class IdleState extends AbstractVendingMachineState{

    @Override
    public OperationResult insertCoin(
            VendingMachineContext context, Coin coin) {

        context.getTransaction().addCoin(coin);

        context.setState(new HasMoneyState());

        return OperationResult.success(
                "Coin inserted: " + coin.getValue()
        );
    }
}
