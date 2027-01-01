import config.ChargeConfig;
import entities.Order;
import entities.Stock;
import entities.User;
import entities.Wallet;
import enums.StockType;
import exceptions.IdempotencyConflictException;
import services.ChargeService;
import services.IdempotencyService;
import services.OrderMatchService;
import services.PortfolioService;
import services.StockService;
import services.TradeService;
import services.UserService;
import services.WalletService;
import strategy.CardPaymentStrategy;
import strategy.UpiPaymentStrategy;

final UserService userService = new UserService();
final StockService stockService = new StockService();
final WalletService walletService = new WalletService(userService, new IdempotencyService());
final PortfolioService portfolioService = new PortfolioService(userService);
final ChargeService chargeService = new ChargeService(new ChargeConfig(
        Map.of(StockType.EQUITY_DELIVERY, amount("0.005"),
                StockType.EQUITY_INTRADAY, amount("0.0005"),
                StockType.FNO, amount("0.0003")),
        Map.of(StockType.EQUITY_DELIVERY, amount("0.001"),
                StockType.EQUITY_INTRADAY, amount("0.00025"),
                StockType.FNO, amount("0.000625")),
        amount("0.18"),
        amount("5")));
final TradeService tradeService = new TradeService(
        stockService, walletService, portfolioService, chargeService, new OrderMatchService());

void main() {
    Stock tcs = new Stock("TCS", "Tata Consultancy Services", StockType.EQUITY_DELIVERY);
    stockService.addStock(tcs);

    User alice = userService.registerUser();
    User bob = userService.registerUser();
    User carol = userService.registerUser();

    IO.println("--- Deposits ---");
    walletService.deposit(alice.getId(), amount("10000"), new UpiPaymentStrategy("alice@upi"), "dep-1");
    walletService.deposit(alice.getId(), amount("10000"), new UpiPaymentStrategy("alice@upi"), "dep-1");
    printWallet("Alice, same deposit sent twice", alice);
    try {
        walletService.deposit(alice.getId(), amount("500"), new CardPaymentStrategy("tok-1"), "dep-1");
    } catch (IdempotencyConflictException e) {
        IO.println("Same key, different request: " + e.getMessage());
    }

    // Sellers need shares before the first trade can happen.
    portfolioService.addShares(bob.getId(), tcs, 10, amount("80"));
    portfolioService.addShares(carol.getId(), tcs, 10, amount("80"));

    IO.println("\n--- Partial match: older sell first, executed at the resting order's price ---");
    Order bobSell = tradeService.sell(bob.getId(), "TCS", amount("100"), 10);
    Order carolSell = tradeService.sell(carol.getId(), "TCS", amount("100"), 10);
    Order aliceBuy = tradeService.buy(alice.getId(), "TCS", amount("105"), 15);
    IO.println("Alice: " + aliceBuy);
    IO.println("Bob:   " + bobSell);
    IO.println("Carol: " + carolSell);
    tradeService.getTrades(aliceBuy.getId()).forEach(trade -> IO.println("  " + trade));
    printWallet("Alice", alice);
    printWallet("Bob", bob);
    IO.println("Alice's portfolio: " + portfolioService.getPortfolio(alice.getId()).getHoldings());

    IO.println("\n--- Cancel the unmatched rest ---");
    tradeService.cancelOrder(carol.getId(), carolSell.getId());
    IO.println("Carol: " + carolSell);

    IO.println("\n--- An open buy order reserves money, the rest can still be withdrawn ---");
    Order openBuy = tradeService.buy(alice.getId(), "TCS", amount("90"), 10);
    printWallet("Alice", alice);
    walletService.withdraw(alice.getId(), amount("1000"), "wd-1");
    printWallet("Alice after withdrawal", alice);
    tradeService.cancelOrder(alice.getId(), openBuy.getId());
    printWallet("Alice after cancel", alice);

    IO.println("\n--- Rejected orders ---");
    IO.println("Too expensive: " + tradeService.buy(alice.getId(), "TCS", amount("100"), 1000));
    IO.println("Not owned:     " + tradeService.sell(alice.getId(), "TCS", amount("100"), 1000));
}

BigDecimal amount(String value) {
    return new BigDecimal(value);
}

void printWallet(String label, User user) {
    Wallet wallet = user.getWallet();
    IO.println(label + ": balance=" + wallet.getBalance() + " reserved=" + wallet.getReserved()
            + " available=" + wallet.getAvailableBalance());
}

/*

Requirements

- user has a wallet
- wallet supports credit, debit, withdraw and deposit operations
- wallet is auto created when a user is registered
- user can buy and sell stocks
- user can cancel orders till they are not matched.
- user can see their portfolio

buy and sell logic

- buy price atleast equal to sell price
- partial matching possible
- in case of conflict older order get executed
- on sell STT is deducted, GST charges are deducted, a flat transaction fee and brokerage depending on the type of stock
- on buy all charges except STT
- all transactions through the wallet


- all wallet operation idempotent using idempotency key
- if multiple thread come at the same time with same idempotency key so we reserve the key
  - same request
    - if first request is in progress, rest wait for it to complete
    - if first request failed, another can try while others wait

  - different request: fail

- when buy order is placed reserve the amount and then try matching instead of blocking the entire wallet else withdrawals and other buy orders will also be blocked
- balance should never go to negative


matching logic

- maintain a max heap for buys and min heap of sells per stock
- condition for a match is buyPrice >= sellPrice if so it is executed at sell Price
- partial matching is allowed
- Order is removed from heap only when completely matched.
- for concurrency we maintain a stock level ReentrantLock lock

Entities

- User : id(random generated), wallet
- Wallet: id((random generated), balance
- StockType (enum): EQUITY_DELIVERY, EQUITY_INTRADAY, F&O
- stock: symbol, name, type
- OrderType (enum): BUY, SELL
- OrderStatus (enum): open, partiallyFilled, filled, cancelled, rejected
- Order: id((random generated) , userId, stock, orderType, price, quantity, remainingQuantity, orderStatus, createdAt
- Trade: id((random generated), buyOrderId, sellOrderId, executionPrice, quantity, charge
- TransactionType (enum): CREDIT, DEBIT
- Transaction: id((random generated), userId, tradeId,amount, transactionType, createdAt
- TrasactionStatus (enum): SUCEESS, IN_PROGRESS, FAILED
- Charge: breakdown of charges: total amount, brokerage, STT, transaction fee, GST, final amount
- Portfolio: id(random generated), userId, Map<stockSymbol, holding>
- Holding: stock, quantity, reservedQuantity, avgBuyPrice
- IdempotencyKey: user, key
- IdempotencyRecord: transactionRequest, CompetableFuture<TransactionStatus> result
- StockService: stock related operations like add etc
- IdempotencyService: manages key reservation and rejectiion
- WalletService: manages all wallet operations
- ChargeService: calculates the charges and final price, returns Charge
- OrderMatchService: matches order
- PortfolioService: maintains the portfolio and operations
- TradeService: orchestrator


Patterns:

- strategy pattern for adding amount in wallet - UPI, card etc

 */
