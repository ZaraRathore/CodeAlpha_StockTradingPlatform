import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Stock {
    private String symbol;
    private String name;
    private double price;
    private double previousClose;
    private List<Double> priceHistory;

    private static final Random rng = new Random();

    public Stock(String symbol, String name, double price) {
        this.symbol = symbol.toUpperCase();
        this.name = name;
        this.price = round(price);
        this.previousClose = this.price;
        this.priceHistory = new ArrayList<>();
        this.priceHistory.add(this.price);
    }

    public double updatePrice(double volatility) {
        previousClose = price;
        double changePercent = (rng.nextDouble() * 2 - 1) * volatility; 
        double newPrice = price * (1 + changePercent);
        price = round(Math.max(newPrice, 0.01)); 
        priceHistory.add(price);
        return price;
    }

    public double updatePrice() {
        return updatePrice(0.03);
    }

    public double getChangeAmount() {
        return round(price - previousClose);
    }

    public double getChangePercent() {
        if (previousClose == 0) return 0.0;
        return round((getChangeAmount() / previousClose) * 100);
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public double getPreviousClose() { return previousClose; }
    public List<Double> getPriceHistory() { return priceHistory; }

    public void setPrice(double price) { this.price = round(price); }
    public void setPreviousClose(double previousClose) { this.previousClose = round(previousClose); }

    public String toFileLine() {
        StringBuilder historyStr = new StringBuilder();
        for (int i = 0; i < priceHistory.size(); i++) {
            if (i > 0) historyStr.append(",");
            historyStr.append(priceHistory.get(i));
        }
        return symbol + "|" + name + "|" + price + "|" + previousClose + "|" + historyStr;
    }

    public static Stock fromFileLine(String line) {
        String[] parts = line.split("\\|");
        Stock stock = new Stock(parts[0], parts[1], Double.parseDouble(parts[2]));
        stock.setPreviousClose(Double.parseDouble(parts[3]));
        if (parts.length > 4 && !parts[4].isEmpty()) {
            stock.priceHistory.clear();
            for (String p : parts[4].split(",")) {
                stock.priceHistory.add(Double.parseDouble(p));
            }
        }
        return stock;
    }


    public String toString() {
        double change = getChangeAmount();
        String arrow = change > 0 ? "^" : (change < 0 ? "v" : "-");
        return String.format("%-6s %-20s $%9.2f  %s %+.2f (%+.2f%%)",
                symbol, name, price, arrow, change, getChangePercent());
    }
}
