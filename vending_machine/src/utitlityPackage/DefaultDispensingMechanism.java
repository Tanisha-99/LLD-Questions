package utitlityPackage;

import productFactory.Item;

public class DefaultDispensingMechanism
        implements DispensingMechanism {

    @Override
    public boolean dispense(Item item) {
        System.out.println(
                "Physical machine dispensing: " +
                        item.getItemType()
        );

        return true;
    }
}
