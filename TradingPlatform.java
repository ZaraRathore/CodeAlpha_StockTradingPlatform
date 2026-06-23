import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class TradingPlatform {

    private Map<String, Stock> market;
    private User currentUser;
    private Scanner scanner;

    private static final String PORTFOLIO_DIR = "data";

    public TradingPlatform() {
        this.market = new LinkedHashMap<>();
        this.scanner = new Scanner(System.in);
        seedMarket();
    }

    private void seedMarket() {
        addStock(new Stock("AAPL", "Apple Inc.", 195.50));
        addStock(new Stock("GOOGL", "Alphabet Inc.", 142.30));
        addStock(new Stock("MSFT", "Microsoft Corp.", 415.20));
        addStock(new Stock("AMZN", "Amazon.com Inc.", 178.90));
        addStock(new Stock("TSLA", "Tesla Inc.", 248.75));
        addStock(new Stock("NVDA", "NVIDIA Corp.", 124.60));
    }

    private void addStock(Stock stock) {
        market.put(stock.getSymbol(), stock);
    }

    public static void main(String[] args) {
        TradingPlatform platform = new TradingPlatform();
        platform.run();
    }

    public void run() {
        System.out.println("=====x=============#==============x======");
        System.out.println(" Welcome to the Stock Trading Simulator");
        System.out.println("=====x=============#==============x======");

        login();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    displayMarket();
                    break;
                case "2":
                    buyStock();
                    break;
                case "3":
                    sellStock();
                    break;
                case "4":
                    viewPortfolio();
                    break;
                case "5":
                    viewTransactionHistory();
                    break;
                case "6":
                    viewPerformanceHistory();
                    break;
                case "7":
                    simulateMarketTick();
                    break;
                case "8":
                    saveData();
                    break;
                case "9":
                    saveData();
                    running = false;
                    System.out.println("Goodbye, " + currentUser.getUsername() + "!");
                    break;
                    case "10":
                    manageWatchlist();
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
        scanner.close();
    }

    private void login() {
        System.out.print("Enter your username: ");
        String username = scanner.nextLine().trim();
        if (username.isEmpty())
            username = "guest";

        ensureDataDirectory();
        String portfolioPath = PORTFOLIO_DIR + "/" + username + "_portfolio.txt";
        String marketPath = PORTFOLIO_DIR + "/market.txt";

        Portfolio loadedPortfolio = FileManager.loadPortfolio(portfolioPath);
        currentUser = new User(username, 10000.0);

        if (loadedPortfolio != null) {
            currentUser.setPortfolio(loadedPortfolio);
            System.out.println("Welcome back, " + username + "! Portfolio loaded.");
        } else {
            System.out.println("New account created for " + username + " with $10,000.00 starting cash.");
        }

        Map<String, Stock> loadedMarket = FileManager.loadMarket(marketPath);
        if (loadedMarket != null && !loadedMarket.isEmpty()) {
            market = loadedMarket;
            System.out.println("Market data loaded from previous session.");
        }
    }

    private void ensureDataDirectory() {
        java.io.File dir = new java.io.File(PORTFOLIO_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("---------------- MENU ----------------");
        System.out.println("1. View Market Data");
        System.out.println("2. Buy Stock");
        System.out.println("3. Sell Stock");
        System.out.println("4. View Portfolio");
        System.out.println("5. View Transaction History");
        System.out.println("6. View Performance Over Time");
        System.out.println("7. Simulate Market Tick (advance prices)");
        System.out.println("8. Save Data");
        System.out.println("9. Save & Exit");
        System.out.println("10. View/Manage Watchlist");
        System.out.print("Choose an option: ");
    }

    private void displayMarket() {
        System.out.println();
        System.out.println("================ MARKET ================");
        System.out.printf("%-6s %-20s %10s%n", "SYM", "NAME", "PRICE");
        for (Stock stock : market.values()) {
            System.out.println(stock);
        }
    }

    private void buyStock() {
        displayMarket();
        System.out.print("\nEnter symbol to buy: ");
        String symbol = scanner.nextLine().trim().toUpperCase();

        Stock stock = market.get(symbol);
        if (stock == null) {
            System.out.println("Stock not found: " + symbol);
            return;
        }

        System.out.print("Enter quantity to buy: ");
        int quantity = readInt();
        if (quantity <= 0) {
            System.out.println("Invalid quantity.");
            return;
        }

        boolean success = currentUser.getPortfolio().buy(stock, quantity);
        if (success) {
            System.out.printf("Bought %d shares of %s at $%.2f each.%n",
                    quantity, symbol, stock.getPrice());
        }
    }

    private void sellStock() {
        Map<String, Integer> holdings = currentUser.getPortfolio().getHoldings();
        if (holdings.isEmpty()) {
            System.out.println("You don't own any stocks to sell.");
            return;
        }

        System.out.println("\nYour current holdings:");
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue() + " shares");
        }

        System.out.print("\nEnter symbol to sell: ");
        String symbol = scanner.nextLine().trim().toUpperCase();

        Stock stock = market.get(symbol);
        if (stock == null) {
            System.out.println("Stock not found: " + symbol);
            return;
        }

        System.out.print("Enter quantity to sell: ");
        int quantity = readInt();
        if (quantity <= 0) {
            System.out.println("Invalid quantity.");
            return;
        }

        boolean success = currentUser.getPortfolio().sell(stock, quantity);
        if (success) {
            System.out.printf("Sold %d shares of %s at $%.2f each.%n",
                    quantity, symbol, stock.getPrice());
        }
    }

    private void viewPortfolio() {
        Portfolio portfolio = currentUser.getPortfolio();
        System.out.println();
        System.out.println("============= PORTFOLIO: " + currentUser.getUsername() + " =============");
        System.out.printf("Cash balance:       $%,.2f%n", portfolio.getCash());

        System.out.println("\nHoldings:");
        if (portfolio.getHoldings().isEmpty()) {
            System.out.println("  (none)");
        } else {
            System.out.printf("  %-6s %8s %12s %12s %12s%n",
                    "SYM", "QTY", "AVG COST", "PRICE", "VALUE");
            for (Map.Entry<String, Integer> entry : portfolio.getHoldings().entrySet()) {
                String symbol = entry.getKey();
                int qty = entry.getValue();
                Stock stock = market.get(symbol);
                double price = stock != null ? stock.getPrice() : 0.0;
                double avgCost = portfolio.getAvgCost().getOrDefault(symbol, 0.0);
                double value = price * qty;
                System.out.printf("  %-6s %8d %12.2f %12.2f %12.2f%n",
                        symbol, qty, avgCost, price, value);
            }
        }

        double totalValue = portfolio.getTotalValue(market);
        double plAmount = portfolio.getProfitLossAmount(market);
        double plPercent = portfolio.getProfitLossPercent(market);
        String sign = plAmount >= 0 ? "+" : "";

        System.out.println();
        System.out.printf("Holdings value:     $%,.2f%n", portfolio.getHoldingsValue(market));
        System.out.printf("Total portfolio:    $%,.2f%n", totalValue);
        System.out.printf("Profit/Loss:        %s$%,.2f (%s%.2f%%)%n",
                sign, plAmount, sign, plPercent);
    }

    private void viewTransactionHistory() {
        System.out.println();
        System.out.println("=========== TRANSACTION HISTORY ===========");
        List<Transaction> transactions = currentUser.getPortfolio().getTransactions();
        if (transactions.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        for (Transaction t : transactions) {
            System.out.println(t);
        }
    }

    private void viewPerformanceHistory() {
        System.out.println();
        System.out.println("=========== PERFORMANCE OVER TIME ===========");
        List<String> history = currentUser.getPortfolio().getValueHistory();
        if (history.isEmpty()) {
            System.out.println("No snapshots recorded yet. Use 'Simulate Market Tick' to record one.");
            return;
        }
        for (String snapshot : history) {
            String[] parts = snapshot.split("\\|");
            System.out.printf("%-25s $%,.2f%n", parts[0], Double.parseDouble(parts[1]));
        }
    }

    private void simulateMarketTick() {
        for (Stock stock : market.values()) {
            stock.updatePrice();
        }
        String label = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        currentUser.getPortfolio().recordSnapshot(label, market);
        System.out.println("Market prices updated and portfolio snapshot recorded.");
        displayMarket();
    }

    private void saveData() {
        ensureDataDirectory();
        String portfolioPath = PORTFOLIO_DIR + "/" + currentUser.getUsername() + "_portfolio.txt";
        String marketPath = PORTFOLIO_DIR + "/market.txt";
        FileManager.savePortfolio(portfolioPath, currentUser.getPortfolio());
        FileManager.saveMarket(marketPath, market);
    }

    private int readInt() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
        private void manageWatchlist() {
        System.out.println();
        System.out.println("=========== WATCHLIST ===========");
        List<String> watchlist = currentUser.getPortfolio().getWatchlist();

        if (watchlist.isEmpty()) {
            System.out.println("Your watchlist is empty.");
        } else {
            for (String symbol : watchlist) {
                Stock stock = market.get(symbol);
                if (stock != null) {
                    System.out.println(stock);
                } else {
                    System.out.println(symbol + " (not in market)");
                }
            }
        }

        System.out.println("\n1. Add a stock to watchlist");
        System.out.println("2. Remove a stock from watchlist");
        System.out.println("3. Back to main menu");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine().trim();
        if (choice.equals("1")) {
            System.out.print("Enter symbol to add: ");
            String symbol = scanner.nextLine().trim().toUpperCase();
            boolean added = currentUser.getPortfolio().addToWatchlist(symbol);
            if (added) {
                System.out.println(symbol + " added to watchlist.");
            } else {
                System.out.println(symbol + " is already on your watchlist.");
            }
        } else if (choice.equals("2")) {
            System.out.print("Enter symbol to remove: ");
            String symbol = scanner.nextLine().trim().toUpperCase();
            boolean removed = currentUser.getPortfolio().removeFromWatchlist(symbol);
            if (removed) {
                System.out.println(symbol + " removed from watchlist.");
            } else {
                System.out.println(symbol + " was not on your watchlist.");
            }
        }
    }
    
}
