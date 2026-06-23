import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    private String symbol;
    private String action;
    private int quantity;
    private double price;
    private double total;
    private String timestamp;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Transaction(String symbol, String action, int quantity, double price) {
        this(symbol, action, quantity, price, LocalDateTime.now().format(FORMATTER));
    }

    public Transaction(String symbol, String action, int quantity, double price, String timestamp) {
        this.symbol = symbol.toUpperCase();
        this.action = action.toUpperCase();
        this.quantity = quantity;
        this.price = Math.round(price * 100.0) / 100.0;
        this.total = Math.round(quantity * this.price * 100.0) / 100.0;
        this.timestamp = timestamp;

    }

    public String getSymbol() {
        return symbol;
    }

    public String getAction() {
        return action;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public double getTotal() {
        return total;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public String toFileLine() {
        return symbol + "|" + action + "|" + quantity + "|" + price + "|" + timestamp;
    }

    public static Transaction fromFileLine(String line) {
        String[] parts = line.split("\\|");
        return new Transaction(parts[0], parts[1], Integer.parseInt(parts[2]),
                Double.parseDouble(parts[3]), parts[4]);
    }

    public String toString()
     {
        return String.format("[%s] %-4s %4d %-6s @ $%9.2f  = $%,.2f",
                timestamp, action, quantity, symbol, price, total);

    }
}
