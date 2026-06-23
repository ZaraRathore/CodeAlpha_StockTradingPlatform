import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Portfolio {
    private double cash;
    private double initialValue;
    private Map<String, Integer> holdings;      
    private Map<String, Double> avgCost;        
    private List<Transaction> transactions;
    private List<String> valueHistory;          
    private List<String> watchlist;
    
    public Portfolio(double startingCash) {
        this.cash = round(startingCash);
        this.initialValue = this.cash;
        this.holdings = new LinkedHashMap<>();
        this.avgCost = new LinkedHashMap<>();
        this.transactions = new ArrayList<>();
        this.valueHistory = new ArrayList<>();
        this.watchlist = new ArrayList<>();
    }

    public boolean buy(Stock stock, int quantity) {
        if (quantity <= 0) {
            System.out.println("Quantity must be positive.");
            return false;
        }

        double cost = round(stock.getPrice() * quantity);
        if (cost > cash) {
            System.out.printf("Insufficient funds. Need $%,.2f, have $%,.2f.%n", cost, cash);
            return false;
        }

        String symbol = stock.getSymbol();
        int currentQty = holdings.getOrDefault(symbol, 0);
        double currentAvg = avgCost.getOrDefault(symbol, 0.0);
        int newQty = currentQty + quantity;
        double newAvg = ((currentAvg * currentQty) + (stock.getPrice() * quantity)) / newQty;

        holdings.put(symbol, newQty);
        avgCost.put(symbol, round(newAvg));
        cash = round(cash - cost);

        transactions.add(new Transaction(symbol, "BUY", quantity, stock.getPrice()));
        return true;
    }

    public boolean sell(Stock stock, int quantity) {
        if (quantity <= 0) {
            System.out.println("Quantity must be positive.");
            return false;
        }

        String symbol = stock.getSymbol();
        int owned = holdings.getOrDefault(symbol, 0);
        if (quantity > owned) {
            System.out.printf("You only own %d shares of %s.%n", owned, symbol);
            return false;
        }

        double proceeds = round(stock.getPrice() * quantity);
        int remaining = owned - quantity;
        if (remaining == 0) {
            holdings.remove(symbol);
            avgCost.remove(symbol);
        } else {
            holdings.put(symbol, remaining);
        }

        cash = round(cash + proceeds);
        transactions.add(new Transaction(symbol, "SELL", quantity, stock.getPrice()));
        return true;
    }

    public double getHoldingsValue(Map<String, Stock> market) {
        double total = 0.0;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock stock = market.get(entry.getKey());
            if (stock != null) {
                total += stock.getPrice() * entry.getValue();
            }
        }
        return round(total);
    }

    public double getTotalValue(Map<String, Stock> market) {
        return round(cash + getHoldingsValue(market));
    }

    public double getProfitLossAmount(Map<String, Stock> market) {
        return round(getTotalValue(market) - initialValue);
    }

    public double getProfitLossPercent(Map<String, Stock> market) {
        if (initialValue == 0) return 0.0;
        return round((getProfitLossAmount(market) / initialValue) * 100);
    }

    public void recordSnapshot(String label, Map<String, Stock> market) {
        double value = getTotalValue(market);
        valueHistory.add(label + "|" + value);
    }
    public boolean addToWatchlist(String symbol) {
    symbol = symbol.toUpperCase();
    if (watchlist.contains(symbol)) {
        return false;
    }
    watchlist.add(symbol);
    return true;
}

public boolean removeFromWatchlist(String symbol) {
    return watchlist.remove(symbol.toUpperCase());
}

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public double getCash() { return cash; }
    public double getInitialValue() { return initialValue; }
    public Map<String, Integer> getHoldings() { return holdings; }
    public Map<String, Double> getAvgCost() { return avgCost; }
    public List<Transaction> getTransactions() { return transactions; }
    public List<String> getValueHistory() { return valueHistory; }
    public List<String> getWatchlist() { return watchlist; }
    

    public void setCash(double cash) { this.cash = round(cash); }
    public void setInitialValue(double initialValue) { this.initialValue = round(initialValue); }
}
