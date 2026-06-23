public class User {
    private String username;
    private Portfolio portfolio;

    public User(String username, double startingCash) {
        this.username = username;
        this.portfolio = new Portfolio(startingCash);
    }

    public String getUsername() { return username; }
    public Portfolio getPortfolio() { return portfolio; }
    public void setPortfolio(Portfolio portfolio) { this.portfolio = portfolio; }
}
