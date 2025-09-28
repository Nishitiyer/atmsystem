import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ATMSystem extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainPanel;

    // Account details (single account)
    private String cardNumber = "1234";
    private String pin = "0000";
    private double balance = 1000.0;

    // Transaction history
    private ArrayList<String> transactions = new ArrayList<>();

    // Date-time formatter
    private DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public ATMSystem() {
        setTitle("ATM Simulation System");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Screens
        mainPanel.add(new LoginPanel(), "Login");
        mainPanel.add(new MenuPanel(), "Menu");
        mainPanel.add(new DepositPanel(), "Deposit");
        mainPanel.add(new WithdrawPanel(), "Withdraw");
        mainPanel.add(new BalancePanel(), "Balance");
        mainPanel.add(new HistoryPanel(), "History");

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");
    }

    // ---------------- Login Panel ----------------
    class LoginPanel extends JPanel {
        JTextField cardField;
        JPasswordField pinField;
        JButton loginButton;

        public LoginPanel() {
            setLayout(new GridLayout(4, 2, 10, 10));
            setBackground(new Color(173, 216, 230)); // Light Blue

            JLabel header = new JLabel("=== ATM Login ===", SwingConstants.CENTER);
            header.setFont(new Font("Verdana", Font.BOLD, 20));
            header.setForeground(new Color(0, 0, 128));
            add(header);
            add(new JLabel(""));

            add(new JLabel("Card Number:"));
            cardField = new JTextField();
            add(cardField);

            add(new JLabel("PIN:"));
            pinField = new JPasswordField();
            add(pinField);

            loginButton = new JButton("Login");
            loginButton.setFont(new Font("Arial", Font.BOLD, 16));
            loginButton.setBackground(Color.WHITE);
            loginButton.setForeground(Color.BLUE);
            add(loginButton);
            add(new JLabel(""));

            loginButton.addActionListener(e -> {
                String enteredCard = cardField.getText();
                String enteredPin = new String(pinField.getPassword());

                if (enteredCard.equals(cardNumber) && enteredPin.equals(pin)) {
                    cardLayout.show(mainPanel, "Menu");
                } else {
                    JOptionPane.showMessageDialog(null, "Invalid Card Number or PIN");
                }
            });
        }
    }

    // ---------------- Menu Panel ----------------
    class MenuPanel extends JPanel {
        public MenuPanel() {
            setLayout(new GridLayout(5, 1, 15, 15));
            setBackground(new Color(30, 144, 255)); // Dodger Blue

            JLabel header = new JLabel("=== ATM Main Menu ===", SwingConstants.CENTER);
            header.setFont(new Font("Verdana", Font.BOLD, 22));
            header.setForeground(Color.WHITE);
            add(header);

            JButton balanceBtn = new JButton("Check Balance");
            JButton depositBtn = new JButton("Deposit");
            JButton withdrawBtn = new JButton("Withdraw");
            JButton historyBtn = new JButton("Mini Statement / History");
            JButton exitBtn = new JButton("Exit");

            JButton[] buttons = {balanceBtn, depositBtn, withdrawBtn, historyBtn, exitBtn};
            for (JButton btn : buttons) {
                btn.setFont(new Font("Arial", Font.BOLD, 16));
                btn.setBackground(Color.WHITE);
                btn.setForeground(Color.BLUE);
                btn.setFocusPainted(false);
                add(btn);
            }

            balanceBtn.addActionListener(e -> cardLayout.show(mainPanel, "Balance"));
            depositBtn.addActionListener(e -> cardLayout.show(mainPanel, "Deposit"));
            withdrawBtn.addActionListener(e -> cardLayout.show(mainPanel, "Withdraw"));
            historyBtn.addActionListener(e -> cardLayout.show(mainPanel, "History"));
            exitBtn.addActionListener(e -> System.exit(0));
        }
    }

    // ---------------- Deposit Panel ----------------
    class DepositPanel extends JPanel {
        JTextField amountField;
        JButton depositButton, backButton;

        public DepositPanel() {
            setLayout(new GridLayout(4, 2, 10, 10));
            setBackground(new Color(144, 238, 144)); // Light Green

            JLabel header = new JLabel("=== Deposit Money ===", SwingConstants.CENTER);
            header.setFont(new Font("Verdana", Font.BOLD, 20));
            header.setForeground(new Color(0, 100, 0));
            add(header);
            add(new JLabel(""));

            add(new JLabel("Enter Amount:"));
            amountField = new JTextField();
            add(amountField);

            depositButton = new JButton("Deposit");
            backButton = new JButton("Back");
            depositButton.setFont(new Font("Arial", Font.BOLD, 16));
            depositButton.setBackground(Color.WHITE);
            depositButton.setForeground(Color.BLUE);
            backButton.setFont(new Font("Arial", Font.BOLD, 16));
            backButton.setBackground(Color.WHITE);
            backButton.setForeground(Color.BLUE);

            add(depositButton);
            add(backButton);

            depositButton.addActionListener(e -> {
                try {
                    double amt = Double.parseDouble(amountField.getText());
                    if (amt > 0) {
                        balance += amt;
                        String time = LocalDateTime.now().format(dtf);
                        transactions.add(time + " - Deposited: ₹" + amt);
                        JOptionPane.showMessageDialog(null, "Deposited: ₹" + amt);
                        amountField.setText("");
                        cardLayout.show(mainPanel, "Menu");
                    } else {
                        JOptionPane.showMessageDialog(null, "Enter a valid amount!");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Invalid input!");
                }
            });

            backButton.addActionListener(e -> cardLayout.show(mainPanel, "Menu"));
        }
    }

    // ---------------- Withdraw Panel ----------------
    class WithdrawPanel extends JPanel {
        JTextField amountField;
        JButton withdrawButton, backButton;

        public WithdrawPanel() {
            setLayout(new GridLayout(4, 2, 10, 10));
            setBackground(new Color(255, 228, 196)); // Bisque

            JLabel header = new JLabel("=== Withdraw Money ===", SwingConstants.CENTER);
            header.setFont(new Font("Verdana", Font.BOLD, 20));
            header.setForeground(new Color(139, 69, 19));
            add(header);
            add(new JLabel(""));

            add(new JLabel("Enter Amount:"));
            amountField = new JTextField();
            add(amountField);

            withdrawButton = new JButton("Withdraw");
            backButton = new JButton("Back");
            withdrawButton.setFont(new Font("Arial", Font.BOLD, 16));
            withdrawButton.setBackground(Color.WHITE);
            withdrawButton.setForeground(Color.BLUE);
            backButton.setFont(new Font("Arial", Font.BOLD, 16));
            backButton.setBackground(Color.WHITE);
            backButton.setForeground(Color.BLUE);

            add(withdrawButton);
            add(backButton);

            withdrawButton.addActionListener(e -> {
                try {
                    double amt = Double.parseDouble(amountField.getText());
                    if (amt > 0 && amt <= balance) {
                        balance -= amt;
                        String time = LocalDateTime.now().format(dtf);
                        transactions.add(time + " - Withdrew: ₹" + amt);
                        JOptionPane.showMessageDialog(null, "Withdrawn: ₹" + amt);
                        amountField.setText("");
                        cardLayout.show(mainPanel, "Menu");
                    } else {
                        JOptionPane.showMessageDialog(null, "Insufficient Balance or Invalid amount!");
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Invalid input!");
                }
            });

            backButton.addActionListener(e -> cardLayout.show(mainPanel, "Menu"));
        }
    }

    // ---------------- Balance Panel ----------------
    class BalancePanel extends JPanel {
        JLabel balanceLabel;
        JButton backButton;

        public BalancePanel() {
            setLayout(new BorderLayout());
            setBackground(new Color(224, 255, 255)); // Light Cyan

            JLabel header = new JLabel("=== Your Balance ===", SwingConstants.CENTER);
            header.setFont(new Font("Verdana", Font.BOLD, 20));
            header.setForeground(new Color(0, 100, 0));
            add(header, BorderLayout.NORTH);

            balanceLabel = new JLabel("Your Balance: ₹" + balance, SwingConstants.CENTER);
            balanceLabel.setFont(new Font("Arial", Font.BOLD, 22));
            balanceLabel.setForeground(Color.RED);
            add(balanceLabel, BorderLayout.CENTER);

            backButton = new JButton("Back to Menu");
            backButton.setFont(new Font("Arial", Font.BOLD, 16));
            backButton.setBackground(Color.WHITE);
            backButton.setForeground(Color.BLUE);
            add(backButton, BorderLayout.SOUTH);

            backButton.addActionListener(e -> {
                balanceLabel.setText("Your Balance: ₹" + balance);
                cardLayout.show(mainPanel, "Menu");
            });
        }
    }

    // ---------------- History Panel ----------------
    class HistoryPanel extends JPanel {
        JTextArea historyArea;
        JButton backButton;

        public HistoryPanel() {
            setLayout(new BorderLayout());
            setBackground(new Color(240, 255, 240)); // Honeydew

            JLabel header = new JLabel("=== Mini Statement ===", SwingConstants.CENTER);
            header.setFont(new Font("Verdana", Font.BOLD, 20));
            header.setForeground(new Color(139, 69, 19)); // Brown
            add(header, BorderLayout.NORTH);

            historyArea = new JTextArea();
            historyArea.setEditable(false);
            historyArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
            historyArea.setBackground(new Color(255, 250, 240));
            add(new JScrollPane(historyArea), BorderLayout.CENTER);

            backButton = new JButton("Back to Menu");
            backButton.setFont(new Font("Arial", Font.BOLD, 16));
            backButton.setBackground(Color.WHITE);
            backButton.setForeground(Color.BLUE);
            add(backButton, BorderLayout.SOUTH);

            backButton.addActionListener(e -> cardLayout.show(mainPanel, "Menu"));
        }

        @Override
        public void setVisible(boolean visible) {
            super.setVisible(visible);
            if (visible) {
                historyArea.setText("");
                if (transactions.isEmpty()) {
                    historyArea.append("No transactions yet.\n");
                } else {
                    historyArea.append("Mini Statement:\n");
                    historyArea.append("-----------------------------------------\n");
                    for (String t : transactions) {
                        historyArea.append(t + "\n");
                    }
                    historyArea.append("-----------------------------------------\n");
                    historyArea.append("Current Balance: ₹" + balance + "\n");
                }
            }
        }
    }

    // ---------------- Main ----------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ATMSystem().setVisible(true);
        });
    }
}
