import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// ===================== STOCK CLASS =====================
class Stock {
    private String symbol, name;
    private double price, change;
    public Stock(String symbol, String name, double price, double change) {
        this.symbol = symbol; this.name = name; this.price = price; this.change = change;
    }
    public String getSymbol() { return symbol; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public double getChange() { return change; }
    public void setPrice(double price) { this.price = price; }
    public void setChange(double change) { this.change = change; }
}

// ===================== TRANSACTION CLASS =====================
class Transaction {
    private String type, symbol, dateTime;
    private int quantity;
    private double price;
    public Transaction(String type, String symbol, int quantity, double price) {
        this.type = type; this.symbol = symbol; this.quantity = quantity; this.price = price;
        this.dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
    }
    public String getType() { return type; }
    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public String getDateTime() { return dateTime; }
    public double getTotal() { return quantity * price; }
}

// ===================== PORTFOLIO CLASS =====================
class Portfolio {
    private String userName;
    private double balance;
    private Map<String, Integer> holdings = new HashMap<>();
    private Map<String, Double> avgBuyPrice = new HashMap<>();
    private java.util.List<Transaction> transactions = new ArrayList<>();

    public Portfolio(String userName, double balance) {
        this.userName = userName; this.balance = balance;
    }
    public double getBalance() { return balance; }
    public Map<String, Integer> getHoldings() { return holdings; }
    public Map<String, Double> getAvgBuyPrice() { return avgBuyPrice; }
    public java.util.List<Transaction> getTransactions() {
        return transactions;
    }

    public boolean buyStock(Stock s, int qty) {
        double cost = s.getPrice() * qty;
        if (cost > balance) return false;
        balance -= cost;
        int prev = holdings.getOrDefault(s.getSymbol(), 0);
        double prevAvg = avgBuyPrice.getOrDefault(s.getSymbol(), 0.0);
        holdings.put(s.getSymbol(), prev + qty);
        avgBuyPrice.put(s.getSymbol(), ((prevAvg * prev) + (s.getPrice() * qty)) / (prev + qty));
        transactions.add(new Transaction("BUY", s.getSymbol(), qty, s.getPrice()));
        saveToFile(); return true;
    }

    public boolean sellStock(Stock s, int qty) {
        int owned = holdings.getOrDefault(s.getSymbol(), 0);
        if (owned < qty) return false;
        balance += s.getPrice() * qty;
        if (owned - qty == 0) { holdings.remove(s.getSymbol()); avgBuyPrice.remove(s.getSymbol()); }
        else holdings.put(s.getSymbol(), owned - qty);
        transactions.add(new Transaction("SELL", s.getSymbol(), qty, s.getPrice()));
        saveToFile(); return true;
    }

    public double getTotalInvested() {
        double total = 0;
        for (Map.Entry<String, Integer> e : holdings.entrySet())
            total += avgBuyPrice.getOrDefault(e.getKey(), 0.0) * e.getValue();
        return total;
    }

    public double getCurrentValue(Map<String, Stock> stockMap) {
        double total = 0;
        for (Map.Entry<String, Integer> e : holdings.entrySet()) {
            Stock s = stockMap.get(e.getKey());
            if (s != null) total += s.getPrice() * e.getValue();
        }
        return total;
    }

    public void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("portfolio.txt"))) {
            pw.println("USER:" + userName);
            pw.println("BALANCE:" + balance);
            for (Map.Entry<String, Integer> e : holdings.entrySet())
                pw.println("HOLD:" + e.getKey() + ":" + e.getValue() + ":" + avgBuyPrice.get(e.getKey()));
            for (Transaction t : transactions)
                pw.println("TXN:" + t.getType() + ":" + t.getSymbol() + ":" + t.getQuantity() + ":" + t.getPrice() + ":" + t.getDateTime());
        } catch (IOException e) { e.printStackTrace(); }
    }
}

// ===================== MAIN GUI CLASS =====================
public class StockTrading {
    static Map<String, Stock> stockMap = new LinkedHashMap<>();
    static Portfolio portfolio = new Portfolio("Trader", 100000.0);
    static DefaultTableModel marketModel, portfolioModel, txnModel;
    static JLabel balanceLabel, investedLabel, currentLabel, plLabel;
    static Random rand = new Random();

    public static void main(String[] args) {
        stockMap.put("TCS",       new Stock("TCS",       "Tata Consultancy",   3850.0,  1.2));
        stockMap.put("INFY",      new Stock("INFY",      "Infosys",            1520.0,  0.8));
        stockMap.put("RELIANCE",  new Stock("RELIANCE",  "Reliance Ind.",      2940.0, -0.5));
        stockMap.put("HDFC",      new Stock("HDFC",      "HDFC Bank",          1680.0,  1.5));
        stockMap.put("WIPRO",     new Stock("WIPRO",     "Wipro Ltd.",          480.0, -0.3));
        stockMap.put("TATAMOTORS",new Stock("TATAMOTORS","Tata Motors",         920.0,  2.1));
        stockMap.put("ZOMATO",    new Stock("ZOMATO",    "Zomato Ltd.",         210.0,  3.4));
        stockMap.put("ADANI",     new Stock("ADANI",     "Adani Enterprises",  2450.0, -1.2));

        JFrame frame = new JFrame("📈 Stock Trading Platform");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 700);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(new Color(10, 15, 28));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(10, 15, 28));
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 8, 20));
        JLabel titleLbl = new JLabel("📈 Stock Trading Platform");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(new Color(56, 189, 248));
        balanceLabel = new JLabel("💰 Balance: ₹1,00,000.00");
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        balanceLabel.setForeground(new Color(34, 197, 94));
        header.add(titleLbl, BorderLayout.WEST);
        header.add(balanceLabel, BorderLayout.EAST);
        frame.add(header, BorderLayout.NORTH);

        // TABS
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("🏦 Market",       buildMarketPanel());
        tabs.addTab("💼 Portfolio",    buildPortfolioPanel());
        tabs.addTab("📋 Transactions", buildTxnPanel());
        frame.add(tabs, BorderLayout.CENTER);

        // AUTO PRICE UPDATE every 3 sec
        new javax.swing.Timer(3000, e -> {
            updatePrices();
            refreshMarketTable();
            refreshPortfolioPanel();
        }).start();

        frame.setVisible(true);
    }

    static JPanel buildMarketPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(15, 23, 42));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        marketModel = new DefaultTableModel(new String[]{"Symbol", "Company", "Price (₹)", "Change %"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        refreshMarketTable();
        JTable marketTable = new JTable(marketModel);
        styleTable(marketTable);
        marketTable.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                try {
                    double d = Double.parseDouble(val.toString().replace("%", ""));
                    lbl.setForeground(d >= 0 ? new Color(34, 197, 94) : new Color(239, 68, 68));
                } catch (Exception ex) {}
                return lbl;
            }
        });
        panel.add(new JScrollPane(marketTable), BorderLayout.CENTER);

        // TRADE PANEL
        JPanel tradePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        tradePanel.setBackground(new Color(30, 41, 59));
        tradePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(56, 189, 248)), "Trade", 0, 0,
                new Font("Segoe UI", Font.BOLD, 12), new Color(56, 189, 248)));

        JLabel symLbl = new JLabel("Symbol:"); symLbl.setForeground(new Color(148, 163, 184));
        JComboBox<String> symBox = new JComboBox<>(stockMap.keySet().toArray(new String[0]));
        styleCombo(symBox);
        JLabel qtyLbl = new JLabel("Qty:"); qtyLbl.setForeground(new Color(148, 163, 184));
        JTextField qtyField = new JTextField("10", 5); styleField(qtyField);
        JButton buyBtn = new JButton("BUY"); styleButton(buyBtn, new Color(34, 197, 94), Color.WHITE);
        JButton sellBtn = new JButton("SELL"); styleButton(sellBtn, new Color(239, 68, 68), Color.WHITE);
        JLabel msgLbl = new JLabel(""); msgLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));

        buyBtn.addActionListener(e -> {
            try {
                int qty = Integer.parseInt(qtyField.getText().trim());
                Stock s = stockMap.get((String) symBox.getSelectedItem());
                if (portfolio.buyStock(s, qty)) {
                    msgLbl.setForeground(new Color(34, 197, 94));
                    msgLbl.setText("✅ Bought " + qty + " of " + s.getSymbol());
                    updateBalanceLabel(); refreshPortfolioPanel();
                    addTxnRow(portfolio.getTransactions().get(portfolio.getTransactions().size() - 1));
                } else { msgLbl.setForeground(new Color(239, 68, 68)); msgLbl.setText("❌ Insufficient balance!"); }
            } catch (NumberFormatException ex) { msgLbl.setForeground(new Color(239, 68, 68)); msgLbl.setText("❌ Valid qty enter பண்ணு!"); }
        });

        sellBtn.addActionListener(e -> {
            try {
                int qty = Integer.parseInt(qtyField.getText().trim());
                Stock s = stockMap.get((String) symBox.getSelectedItem());
                if (portfolio.sellStock(s, qty)) {
                    msgLbl.setForeground(new Color(34, 197, 94));
                    msgLbl.setText("✅ Sold " + qty + " of " + s.getSymbol());
                    updateBalanceLabel(); refreshPortfolioPanel();
                    addTxnRow(portfolio.getTransactions().get(portfolio.getTransactions().size() - 1));
                } else { msgLbl.setForeground(new Color(239, 68, 68)); msgLbl.setText("❌ Not enough shares!"); }
            } catch (NumberFormatException ex) { msgLbl.setForeground(new Color(239, 68, 68)); msgLbl.setText("❌ Valid qty enter பண்ணு!"); }
        });

        tradePanel.add(symLbl); tradePanel.add(symBox);
        tradePanel.add(qtyLbl); tradePanel.add(qtyField);
        tradePanel.add(buyBtn); tradePanel.add(sellBtn);
        tradePanel.add(msgLbl);
        panel.add(tradePanel, BorderLayout.SOUTH);
        return panel;
    }

    static JPanel buildPortfolioPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(15, 23, 42));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setBackground(new Color(15, 23, 42));
        investedLabel = new JLabel("📊 Invested: ₹0.00", SwingConstants.CENTER);
        currentLabel  = new JLabel("📈 Current: ₹0.00",  SwingConstants.CENTER);
        plLabel       = new JLabel("💹 P/L: ₹0.00",       SwingConstants.CENTER);
        for (JLabel lbl : new JLabel[]{investedLabel, currentLabel, plLabel}) {
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lbl.setForeground(new Color(56, 189, 248));
            lbl.setOpaque(true);
            lbl.setBackground(new Color(30, 41, 59));
            lbl.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            statsPanel.add(lbl);
        }
        panel.add(statsPanel, BorderLayout.NORTH);

        portfolioModel = new DefaultTableModel(
                new String[]{"Symbol", "Company", "Qty", "Avg Buy ₹", "Current ₹", "Invested ₹", "Value ₹", "P/L ₹", "P/L %"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable portfolioTable = new JTable(portfolioModel);
        styleTable(portfolioTable);
        portfolioTable.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                try {
                    double d = Double.parseDouble(val.toString());
                    lbl.setForeground(d >= 0 ? new Color(34, 197, 94) : new Color(239, 68, 68));
                } catch (Exception ex) {}
                return lbl;
            }
        });
        panel.add(new JScrollPane(portfolioTable), BorderLayout.CENTER);
        return panel;
    }

    static JPanel buildTxnPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(15, 23, 42));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        txnModel = new DefaultTableModel(
                new String[]{"Type", "Symbol", "Qty", "Price ₹", "Total ₹", "Date/Time"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable txnTable = new JTable(txnModel);
        styleTable(txnTable);
        txnTable.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setForeground("BUY".equals(val) ? new Color(34, 197, 94) : new Color(239, 68, 68));
                return lbl;
            }
        });
        panel.add(new JScrollPane(txnTable), BorderLayout.CENTER);
        return panel;
    }

    static void refreshMarketTable() {
        if (marketModel == null) return;
        marketModel.setRowCount(0);
        for (Stock s : stockMap.values())
            marketModel.addRow(new Object[]{s.getSymbol(), s.getName(),
                    String.format("%.2f", s.getPrice()), String.format("%.2f%%", s.getChange())});
    }

    static void refreshPortfolioPanel() {
        if (portfolioModel == null) return;
        portfolioModel.setRowCount(0);
        for (Map.Entry<String, Integer> e : portfolio.getHoldings().entrySet()) {
            Stock s = stockMap.get(e.getKey());
            if (s == null) continue;
            int qty = e.getValue();
            double avgBuy = portfolio.getAvgBuyPrice().get(e.getKey());
            double invested = avgBuy * qty, value = s.getPrice() * qty, pl = value - invested;
            portfolioModel.addRow(new Object[]{s.getSymbol(), s.getName(), qty,
                    String.format("%.2f", avgBuy), String.format("%.2f", s.getPrice()),
                    String.format("%.2f", invested), String.format("%.2f", value),
                    String.format("%.2f", pl), String.format("%.2f%%", (pl / invested) * 100)});
        }
        double invested = portfolio.getTotalInvested(), current = portfolio.getCurrentValue(stockMap), pl = current - invested;
        if (investedLabel != null) investedLabel.setText(String.format("📊 Invested: ₹%.2f", invested));
        if (currentLabel  != null) currentLabel.setText(String.format("📈 Current Value: ₹%.2f", current));
        if (plLabel != null) { plLabel.setText(String.format("💹 P/L: ₹%.2f", pl)); plLabel.setForeground(pl >= 0 ? new Color(34, 197, 94) : new Color(239, 68, 68)); }
    }

    static void addTxnRow(Transaction t) {
        if (txnModel != null)
            txnModel.insertRow(0, new Object[]{t.getType(), t.getSymbol(), t.getQuantity(),
                    String.format("%.2f", t.getPrice()), String.format("%.2f", t.getTotal()), t.getDateTime()});
    }

    static void updatePrices() {
        for (Stock s : stockMap.values()) {
            double change = (rand.nextDouble() - 0.48) * 2;
            s.setPrice(Math.max(10, Math.round(s.getPrice() * (1 + change / 100) * 100.0) / 100.0));
            s.setChange(Math.round(change * 100.0) / 100.0);
        }
    }

    static void updateBalanceLabel() {
        if (balanceLabel != null) balanceLabel.setText(String.format("💰 Balance: ₹%.2f", portfolio.getBalance()));
    }

    static void styleTable(JTable t) {
        t.setBackground(new Color(15, 23, 42)); t.setForeground(new Color(226, 232, 240));
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13)); t.setRowHeight(28);
        t.setGridColor(new Color(51, 65, 85)); t.setSelectionBackground(new Color(56, 189, 248, 60));
        t.getTableHeader().setBackground(new Color(10, 15, 28));
        t.getTableHeader().setForeground(new Color(56, 189, 248));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
    }

    static void styleField(JTextField f) {
        f.setBackground(new Color(15, 23, 42)); f.setForeground(Color.WHITE); f.setCaretColor(Color.WHITE);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(71, 85, 105)), BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    static void styleButton(JButton b, Color bg, Color fg) {
        b.setBackground(bg); b.setForeground(fg); b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false); b.setBorderPainted(false); b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(7, 18, 7, 18));
    }

    static void styleCombo(JComboBox<String> c) {
        c.setBackground(new Color(15, 23, 42)); c.setForeground(Color.WHITE);
        c.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    }
}
