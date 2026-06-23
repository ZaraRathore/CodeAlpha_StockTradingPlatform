# CodeAlpha_StockTradingPlatform

This is my Task 2 submission for CodeAlpha internship - a console based 
stock trading simulator built in Java.

## What it does

- Simulates a basic stock market with prices that change randomly
- Lets you buy and sell stocks
- Tracks your portfolio (cash + holdings) and shows profit/loss
- Keeps a history of all your transactions
- Saves your data to a file so it's there next time you run it

## Files

- Stock.java - represents one stock (price, symbol, name)
- Transaction.java - records a single buy/sell
- Portfolio.java - tracks cash, holdings, and profit/loss
- User.java - a user account
- FileManager.java - saves/loads data from files
- TradingPlatform.java - main menu and program logic

## How to run

Compile all files first:

    javac *.java

Then run it:

    java TradingPlatform

Enter a username when prompted, then use the menu to buy/sell stocks, 
check your portfolio, and view your transaction history.
