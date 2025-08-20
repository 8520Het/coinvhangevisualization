package src;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class CoinChangeVisualization extends JFrame {
    private JTextField amountField;
    private JTextField coinsField;
    private JButton solveButton;
    private JPanel dpPanel;
    private JLabel resultLabel;
    private JPanel coinsPanel;

    public CoinChangeVisualization() {
        setTitle("Coin Change Visualization");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new FlowLayout());
        JLabel amountLabel = new JLabel("Enter Amount: ");
        amountField = new JTextField(10);
        JLabel coinsLabel = new JLabel("Enter Coins (comma-separated): ");
        coinsField = new JTextField(15);
        solveButton = new JButton("Find Coin Change");
        
        amountField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar())) {
                    e.consume();
                }
            }
        });
        
        coinsField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                if (!Character.isDigit(e.getKeyChar()) && e.getKeyChar() != ',') {
                    e.consume();
                }
            }
        });
        
        inputPanel.add(amountLabel);
        inputPanel.add(amountField);
        inputPanel.add(coinsLabel);
        inputPanel.add(coinsField);
        inputPanel.add(solveButton);

        solveButton.addActionListener(e -> {
            String amountText = amountField.getText();
            String coinsText = coinsField.getText();

            if (amountText.isEmpty() || coinsText.isEmpty()) {
                resultLabel.setText("Please enter both amount and coins!");
                return;
            }

            try {
                int amount = Integer.parseInt(amountText);
                String[] coinsArray = coinsText.split(",");
                List<Integer> coins = new ArrayList<>();
                for (String coin : coinsArray) {
                    int coinValue = Integer.parseInt(coin.trim());
                    if(coinValue == 0){
                        resultLabel.setText("Coins cannot be zero");
                        return;
                    }
                    coins.add(coinValue);
                }
                if (amount < 0) {
                    resultLabel.setText("Amount must be positive!");
                    return;
                }
                visualizeDP(amount, coins);
            } catch (NumberFormatException ex) {
                resultLabel.setText("Invalid input format!");
            }
        });

        add(inputPanel, BorderLayout.NORTH);

        dpPanel = new JPanel();
        dpPanel.setLayout(new GridLayout(0, 1));
        JScrollPane scrollPane = new JScrollPane(dpPanel);
        add(scrollPane, BorderLayout.CENTER);

        resultLabel = new JLabel("Final Coins Used: ");
        resultLabel.setFont(new Font("Arial", Font.BOLD, 14));
        add(resultLabel, BorderLayout.SOUTH);

        coinsPanel = new JPanel();
        add(coinsPanel, BorderLayout.EAST);

        setVisible(true);
    }

    private void visualizeDP(int amount, List<Integer> coins) {
        dpPanel.removeAll();
        coinsPanel.removeAll();
        resultLabel.setText("Final Coins Used: Calculating...");

        int[][] dp = new int[coins.size() + 1][amount + 1];
        int[][] coinsUsed = new int[coins.size() + 1][amount + 1];
        
        for (int i = 0; i <= coins.size(); i++) {
            for (int j = 0; j <= amount; j++) {
                if (j == 0) {
                    dp[i][j] = 0;
                } else if (i == 0) {
                    dp[i][j] = Integer.MAX_VALUE;
                } else {
                    if (j >= coins.get(i - 1) && dp[i][j - coins.get(i - 1)] != Integer.MAX_VALUE) {
                        if (dp[i - 1][j] <= dp[i][j - coins.get(i - 1)] + 1) {
                            dp[i][j] = dp[i - 1][j];
                            coinsUsed[i][j] = 0;
                        } else {
                            dp[i][j] = dp[i][j - coins.get(i - 1)] + 1;
                            coinsUsed[i][j] = coins.get(i - 1);
                        }
                    } else {
                        dp[i][j] = dp[i - 1][j];
                        coinsUsed[i][j] = 0;
                    }
                }
            }
        }

        JPanel dpHeaderPanel = new JPanel(new GridLayout(1, amount + 2));
        dpHeaderPanel.add(new JLabel("Capacity"));
        for (int j = 0; j <= amount; j++) {
            JLabel label = new JLabel(String.valueOf(j), SwingConstants.CENTER);
            label.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            dpHeaderPanel.add(label);
        }
        dpPanel.add(dpHeaderPanel);

        for (int i = 0; i <= coins.size(); i++) {
            JPanel dpRowPanel = new JPanel(new GridLayout(1, amount + 2));
            JLabel indexLabel = new JLabel(i == 0 ? "None" : "Coin " + coins.get(i - 1), SwingConstants.CENTER);
            indexLabel.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            dpRowPanel.add(indexLabel);
            for (int j = 0; j <= amount; j++) {
                JLabel label = new JLabel(dp[i][j] == Integer.MAX_VALUE ? "N/A" : String.valueOf(dp[i][j]), SwingConstants.CENTER);
                label.setBorder(BorderFactory.createLineBorder(Color.BLACK));
                if (coinsUsed[i][j] != 0) {
                    label.setBackground(Color.GREEN);
                    label.setOpaque(true);
                }
                dpRowPanel.add(label);
            }
            dpPanel.add(dpRowPanel);
        }
        
        dpPanel.revalidate();
        dpPanel.repaint();
        showFinalCoinsUsed(coinsUsed, amount, dp[coins.size()][amount]);
    }

    private void showFinalCoinsUsed(int[][] coinsUsed, int amount, int finalDpValue) {
        if (finalDpValue == Integer.MAX_VALUE) {
            resultLabel.setText("CANT GENERATE EXACT AMOUNT WITH GIVEN COINS");
            coinsPanel.removeAll();
            coinsPanel.revalidate();
            coinsPanel.repaint();
            return;
        }

        List<Integer> usedCoins = new ArrayList<>();
        int row = coinsUsed.length - 1;
        while (amount > 0) {
            if (coinsUsed[row][amount] == 0) {
                row--;
            } else {
                usedCoins.add(coinsUsed[row][amount]);
                amount -= coinsUsed[row][amount];
            }
        }
        resultLabel.setText("Coins Used: " + usedCoins);
        drawCoins(usedCoins);
    }

    private void drawCoins(List<Integer> usedCoins) {
        coinsPanel.removeAll();
        for (Integer coin : usedCoins) {
            JLabel coinLabel = new JLabel(new ImageIcon(createCoinImage(coin)));
            coinsPanel.add(coinLabel);
        }
        coinsPanel.revalidate();
        coinsPanel.repaint();
    }

    private Image createCoinImage(int value) {
        int size = 50;
        BufferedImage coinImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = coinImage.createGraphics();
        g.setColor(new Color(255, 223, 0));
        g.fillOval(0, 0, size, size);
        g.setColor(Color.BLACK);
        g.drawString(String.valueOf(value), size / 3, size / 2);
        g.dispose();
        return coinImage;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CoinChangeVisualization::new);
    }
}