import managers.VendingMachine;
import productFactory.Item;
import productFactory.ItemType;
import utitlityPackage.Coin;
import utitlityPackage.DefaultDispensingMechanism;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {

        VendingMachine machine = new VendingMachine(
                5,
                new DefaultDispensingMechanism()
        );

        // Load products
        machine.restock(
                101, new Item(ItemType.COKE, 120), 5
        );

        machine.restock(
                102, new Item(ItemType.PEPSI, 100), 4
        );

        machine.restock(
                103, new Item(ItemType.SODA, 80), 6
        );

        // Load coins for change
        machine.loadCoins(Coin.FIFTY, 5);
        machine.loadCoins(Coin.TWENTY, 10);
        machine.loadCoins(Coin.TEN, 10);
        machine.loadCoins(Coin.FIVE, 10);
        machine.loadCoins(Coin.TWO, 10);
        machine.loadCoins(Coin.ONE, 10);

        machine.showInventory();

        // Test 1: Successful purchase
        System.out.println("\n--- Test 1 ---");

        System.out.println(machine.insertCoin(Coin.HUNDRED));
        System.out.println(machine.insertCoin(Coin.FIFTY));
        System.out.println(machine.selectItem(101));

        System.out.println("State: " +
                machine.getCurrentStateName());

        System.out.println(machine.dispense());

        System.out.println("State: " +
                machine.getCurrentStateName());

        // Test 2: Refund
        System.out.println("\n--- Test 2 ---");

        machine.insertCoin(Coin.FIFTY);
        machine.insertCoin(Coin.FIFTY);

        System.out.println(machine.selectItem(103));

        System.out.println(machine.refund());

        // Test 3: Insufficient balance
        System.out.println("\n--- Test 3 ---");

        machine.insertCoin(Coin.TEN);

        System.out.println(machine.selectItem(102));

        System.out.println(machine.refund());

        // Test 4: Invalid shelf
        System.out.println("\n--- Test 4 ---");

        machine.insertCoin(Coin.HUNDRED);

        System.out.println(machine.selectItem(999));

        System.out.println(machine.refund());

        // Test 5: Out of stock behavior
        System.out.println("\n--- Test 5 ---");

        machine.showInventory();
        machine.showCashInventory();
    }
}

    /*
    should handle different types of products
    efficiently manage product inventory
    handle customer selection
    process payments
    dispense product


    Interaction 1:
    1. The system manages products within the vending machine
    2. Users can browse, select and purchase items.
    3. prevents dispensing out of stock items
    4. supports coin based payments
    5. Transition through different states

    Interaction 2:
    1. What types of products should the machine handle
    2. how should coin based payments be handled
    3. are there specific states to be managed



   Entities:
   1. Product
   2. Product type - enum
   3. Product Shelf
   4. Vending Machine
   5. Coin - acceptable denominations
   6. Transaction
   7. Coin dispenser

   Design patterns:
   1. Factory design pattern for product creation
   2. Strategy design pattern for payment processing - cash / UPI/ credit card
   3. state pattern for machine state transitions - ready -> item selected -> payment pending -> dispensing -> maintainance
   4. Observer pattern for refill alert to system
     */