import java.io.*;
import java.util.*;

// Represents an individual stock in the market
class Stock {
    private String ticker;
    private String name;
    private double price;

    public Stock(String ticker, String name, double price) {
        this.ticker = ticker;
        this.name = name;
        this.price = price;
    }

    public String getTicker() {
        return ticker;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String toString() {
        return name + " (" + ticker + "): $" + String.format("%.2f", price);
    }
}

// Represents the user with a balance and stock portfolio
class User {
    private String username;
    private double balance;
    private Map<String, Integer> portfolio;

    public User(String username, double balance) {
        this.username = username;
        this.balance = balance;
        this.portfolio = new HashMap<>();
    }

    public String getUsername() {
        return username;
    }

    public double getBalance() {
        return balance;
    }

    public Map<String, Integer> getPortfolio() {
        return portfolio;
    }

    public boolean buyStock(Stock stock, int quantity) {
        double cost = stock.getPrice() * quantity;
        if (balance >= cost) {
            balance -= cost;
            portfolio.put(stock.getTicker(), portfolio.getOrDefault(stock.getTicker(), 0) + quantity);
            return true;
        }
        return false;
    }

    public boolean sellStock(Stock stock, int quantity) {
        int owned = portfolio.getOrDefault(stock.getTicker(), 0);
        if (owned >= quantity) {
            balance += stock.getPrice() * quantity;
            portfolio.put(stock.getTicker(), owned - quantity);
            return true;
        }
        return false;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("User: ").append(username).append("\nBalance: $").append(String.format("%.2f", balance)).append("\nPortfolio:\n");
        for (Map.Entry<String, Integer> entry : portfolio.entrySet()) {
            sb.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }
        return sb.toString();
    }
}

// Represents the stock market with dynamic prices
class Market {
    private Map<String, Stock> stocks;

    public Market() {
        stocks = new HashMap<>();
        stocks.put("AAPL", new Stock("AAPL", "Apple", 150.00));
        stocks.put("GOOG", new Stock("GOOG", "Google", 2800.00));
        stocks.put("AMZN", new Stock("AMZN", "Amazon", 3500.00));
        stocks.put("TSLA", new Stock("TSLA", "Tesla", 800.00));
    }

    public Stock getStock(String ticker) {
        return stocks.get(ticker);
    }

    public void displayMarket() {
        System.out.println("Available Stocks:");
        for (Stock stock : stocks.values()) {
            System.out.println(stock);
        }
    }

    public void updatePrices() {
        for (Stock stock : stocks.values()) {
            double oldPrice = stock.getPrice();
            double changePercent = (Math.random() - 0.5) * 0.1; // ±5%
            stock.setPrice(oldPrice * (1 + changePercent));
        }
        System.out.println("Market prices updated.");
    }
}

// Handles file saving/loading of portfolio data
class PortfolioPersistence {

    public static void save(User user) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(user.getUsername() + "_portfolio.txt"))) {
            writer.write("Balance:" + user.getBalance() + "\n");
            for (Map.Entry<String, Integer> entry : user.getPortfolio().entrySet()) {
                writer.write(entry.getKey() + ":" + entry.getValue() + "\n");
            }
            System.out.println("Portfolio saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving portfolio: " + e.getMessage());
        }
    }

    public static User load(String username) {
        File file = new File(username + "_portfolio.txt");
        if (!file.exists()) {
            System.out.println("No saved portfolio found. Creating new account.");
            return new User(username, 10000.00); // default starting balance
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            double balance = 0;
            Map<String, Integer> portfolio = new HashMap<>();

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("Balance:")) {
                    balance = Double.parseDouble(line.split(":")[1]);
                } else {
                    String[] parts = line.split(":");
                    if (parts.length == 2) {
                        portfolio.put(parts[0], Integer.parseInt(parts[1]));
                    }
                }
            }

            User user = new User(username, balance);
            user.getPortfolio().putAll(portfolio);
            System.out.println("Portfolio loaded.");
            return user;
        } catch (IOException e) {
            System.out.println("Error loading portfolio: " + e.getMessage());
            return new User(username, 10000.00);
        }
    }
}

// ✅ Main application class — save this as: StockTradingPlatform.java
public class StockTradingPlatform {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter username: ");
        String username = scanner.nextLine();

        User user = PortfolioPersistence.load(username);
        Market market = new Market();

        while (true) {
            System.out.println("\n--- Stock Trading Platform ---");
            System.out.println(user);
            market.displayMarket();

            System.out.println("\nMenu:");
            System.out.println("1. Buy Stock");
            System.out.println("2. Sell Stock");
            System.out.println("3. Update Prices");
            System.out.println("4. Save Portfolio");
            System.out.println("5. Exit");

            System.out.print("Choose option: ");
            int option = scanner.nextInt();

            switch (option) {
                case 1 -> {
                    System.out.print("Enter stock ticker: ");
                    String buyTicker = scanner.next();
                    System.out.print("Enter quantity to buy: ");
                    int qty = scanner.nextInt();
                    Stock stock = market.getStock(buyTicker);
                    if (stock != null && user.buyStock(stock, qty)) {
                        System.out.println("Bought " + qty + " shares of " + stock.getName());
                    } else {
                        System.out.println("Purchase failed. Check balance or ticker.");
                    }
                }
                case 2 -> {
                    System.out.print("Enter stock ticker: ");
                    String sellTicker = scanner.next();
                    System.out.print("Enter quantity to sell: ");
                    int qty = scanner.nextInt();
                    Stock stock = market.getStock(sellTicker);
                    if (stock != null && user.sellStock(stock, qty)) {
                        System.out.println("Sold " + qty + " shares of " + stock.getName());
                    } else {
                        System.out.println("Sale failed. Check ownership or ticker.");
                    }
                }
                case 3 -> market.updatePrices();
                case 4 -> PortfolioPersistence.save(user);
                case 5 -> {
                    System.out.println("Exiting... Goodbye!");
                    scanner.close();
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }
}
