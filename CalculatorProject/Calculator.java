import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class Calculator {
    private JFrame frame;
    private JTextField display;
    private String currentOp = "";
    private double firstValue = 0;
    private boolean startNewNumber = true;

    public Calculator() {
        frame = new JFrame("Calculator");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(350, 480);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(6,6));

        display = new JTextField("0");
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        display.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        frame.add(display, BorderLayout.NORTH);

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new GridLayout(5, 4, 6, 6));
        String[] buttons = {
            "C", "±", "%", "/",
            "7", "8", "9", "*",
            "4", "5", "6", "-",
            "1", "2", "3", "+",
            "0", ".", "=", ""
        };

        for (String text : buttons) {
            if (text.equals("")) {
                buttonsPanel.add(new JLabel()); // placeholder
                continue;
            }
            JButton btn = new JButton(text);
            btn.setFont(new Font("Segoe UI", Font.PLAIN, 20));
            btn.addActionListener(this::onButtonClick);
            buttonsPanel.add(btn);
        }

        frame.add(buttonsPanel, BorderLayout.CENTER);

        // Add some padding
        frame.getRootPane().setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        frame.setVisible(true);
    }

    private void onButtonClick(ActionEvent e) {
        String cmd = ((JButton)e.getSource()).getText();

        if ("0123456789".contains(cmd)) {
            numberPressed(cmd);
            return;
        }
        switch (cmd) {
            case ".":
                dotPressed();
                break;
            case "C":
                clearAll();
                break;
            case "±":
                toggleSign();
                break;
            case "%":
                percentPressed();
                break;
            case "+":
            case "-":
            case "*":
            case "/":
                operatorPressed(cmd);
                break;
            case "=":
                equalsPressed();
                break;
        }
    }

    private void numberPressed(String num) {
        if (startNewNumber) {
            display.setText(num);
            startNewNumber = false;
        } else {
            if (display.getText().equals("0")) {
                display.setText(num);
            } else {
                display.setText(display.getText() + num);
            }
        }
    }

    private void dotPressed() {
        if (startNewNumber) {
            display.setText("0.");
            startNewNumber = false;
            return;
        }
        if (!display.getText().contains(".")) {
            display.setText(display.getText() + ".");
        }
    }

    private void clearAll() {
        display.setText("0");
        firstValue = 0;
        currentOp = "";
        startNewNumber = true;
    }

    private void toggleSign() {
        String txt = display.getText();
        if (txt.equals("0")) return;
        if (txt.startsWith("-")) display.setText(txt.substring(1));
        else display.setText("-" + txt);
    }

    private void percentPressed() {
        try {
            double val = Double.parseDouble(display.getText());
            val = val / 100.0;
            display.setText(formatNumber(val));
            startNewNumber = true;
        } catch (NumberFormatException ex) {
            display.setText("0");
        }
    }

    private void operatorPressed(String op) {
        try {
            firstValue = Double.parseDouble(display.getText());
        } catch (NumberFormatException ex) {
            firstValue = 0;
        }
        currentOp = op;
        startNewNumber = true;
    }

    private void equalsPressed() {
        if (currentOp.isEmpty()) return;
        double secondValue;
        try {
            secondValue = Double.parseDouble(display.getText());
        } catch (NumberFormatException ex) {
            secondValue = 0;
        }
        double result = 0;
        boolean error = false;
        switch (currentOp) {
            case "+":
                result = firstValue + secondValue;
                break;
            case "-":
                result = firstValue - secondValue;
                break;
            case "*":
                result = firstValue * secondValue;
                break;
            case "/":
                if (secondValue == 0) {
                    error = true;
                } else {
                    result = firstValue / secondValue;
                }
                break;
        }
        if (error) {
            display.setText("Error");
        } else {
            display.setText(formatNumber(result));
            firstValue = result;
        }
        startNewNumber = true;
        currentOp = "";
    }

    private String formatNumber(double v) {
        // Avoid showing ".0" for integers
        if (v == (long)v) return String.format("%d", (long)v);
        DecimalFormat df = new DecimalFormat("#.##########");
        return df.format(v);
    }

    public static void main(String[] args) {
        // Use system look and feel when possible
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(Calculator::new);
    }
}