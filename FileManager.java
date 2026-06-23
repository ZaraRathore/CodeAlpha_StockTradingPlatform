import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedHashMap;
import java.util.Map;

public class FileManager {

    private static final String SECTION_CASH = "[CASH]";
    private static final String SECTION_INITIAL = "[INITIAL_VALUE]";
    private static final String SECTION_HOLDINGS = "[HOLDINGS]";
    private static final String SECTION_AVG_COST = "[AVG_COST]";
    private static final String SECTION_TRANSACTIONS = "[TRANSACTIONS]";
    private static final String SECTION_VALUE_HISTORY = "[VALUE_HISTORY]";
    private static final String SECTION_WATCHLIST = "[WATCHLIST]";

    public static void savePortfolio(String filePath, Portfolio portfolio) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println(SECTION_CASH);
            writer.println(portfolio.getCash());

            writer.println(SECTION_INITIAL);
            writer.println(portfolio.getInitialValue());

            writer.println(SECTION_HOLDINGS);
            for (Map.Entry<String, Integer> entry : portfolio.getHoldings().entrySet()) {
                writer.println(entry.getKey() + "|" + entry.getValue());
            }

            writer.println(SECTION_AVG_COST);
            for (Map.Entry<String, Double> entry : portfolio.getAvgCost().entrySet()) {
                writer.println(entry.getKey() + "|" + entry.getValue());
            }

            writer.println(SECTION_TRANSACTIONS);
            for (Transaction t : portfolio.getTransactions()) {
                writer.println(t.toFileLine());
            }

            writer.println(SECTION_VALUE_HISTORY);
            for (String snapshot : portfolio.getValueHistory()) {
                writer.println(snapshot);
            }
            writer.println(SECTION_WATCHLIST);
            for (String symbol : portfolio.getWatchlist()) {
                writer.println(symbol);
            }

            System.out.println("Portfolio saved to " + filePath);
        } catch (IOException e) {
            System.out.println("Error saving portfolio: " + e.getMessage());
        }
    }

    public static Portfolio loadPortfolio(String filePath) {
        java.io.File file = new java.io.File(filePath);
        if (!file.exists()) {
            return null;
        }

        Portfolio portfolio = new Portfolio(10000.0); 
        String currentSection = "";

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (line.startsWith("[")) {
                    currentSection = line;
                    continue;
                }

                switch (currentSection) {
                    case SECTION_CASH:
                        portfolio.setCash(Double.parseDouble(line));
                        break;
                    case SECTION_INITIAL:
                        portfolio.setInitialValue(Double.parseDouble(line));
                        break;
                    case SECTION_HOLDINGS: {
                        String[] parts = line.split("\\|");
                        portfolio.getHoldings().put(parts[0], Integer.parseInt(parts[1]));
                        break;
                    }
                    case SECTION_AVG_COST: {
                        String[] parts = line.split("\\|");
                        portfolio.getAvgCost().put(parts[0], Double.parseDouble(parts[1]));
                        break;
                    }
                    case SECTION_TRANSACTIONS:
                        portfolio.getTransactions().add(Transaction.fromFileLine(line));
                        break;
                    case SECTION_VALUE_HISTORY:
                        portfolio.getValueHistory().add(line);
                        break;
                        case SECTION_WATCHLIST:
                        portfolio.getWatchlist().add(line);
                        break;
                    default:
                        break;
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading portfolio: " + e.getMessage());
            return null;
        }

        return portfolio;
    }

    public static void saveMarket(String filePath, Map<String, Stock> market) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (Stock stock : market.values()) {
                writer.println(stock.toFileLine());
            }
            System.out.println("Market data saved to " + filePath);
        } catch (IOException e) {
            System.out.println("Error saving market: " + e.getMessage());
        }
    }

    public static Map<String, Stock> loadMarket(String filePath) {
        java.io.File file = new java.io.File(filePath);
        if (!file.exists()) {
            return null;
        }

        Map<String, Stock> market = new LinkedHashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                Stock stock = Stock.fromFileLine(line);
                market.put(stock.getSymbol(), stock);
            }
        } catch (IOException e) {
            System.out.println("Error loading market: " + e.getMessage());
            return null;
        }
        return market;
    }
}
