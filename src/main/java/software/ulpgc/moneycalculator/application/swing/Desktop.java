package software.ulpgc.moneycalculator.application.swing;

import software.ulpgc.moneycalculator.architecture.control.Command;
import software.ulpgc.moneycalculator.architecture.model.Currency;
import software.ulpgc.moneycalculator.architecture.model.Money;
import software.ulpgc.moneycalculator.architecture.ui.CurrencyDialog;
import software.ulpgc.moneycalculator.architecture.ui.MoneyDialog;
import software.ulpgc.moneycalculator.architecture.ui.MoneyDisplay;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.geom.Path2D;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.awt.*;
import java.util.Map;

public class Desktop extends JFrame {
    private final Map<String, Command> commands;
    private final List<Currency> currencies;
    private JTextField inputAmount;
    private JComboBox<Currency> inputCurrency;
    private JTextField outputAmount;
    private JComboBox<Currency> outputCurrency;

    public Desktop(List<Currency> currencies) throws HeadlessException {
        this.commands = new HashMap<>();
        this.currencies = currencies;
        URL iconURL = getClass().getResource("/money_icon.png");
        if (iconURL != null) {
            ImageIcon icon = new ImageIcon(iconURL);
            this.setIconImage(icon.getImage());
        }
        this.setTitle("Money Calculator");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(850, 350);
        this.setLocationRelativeTo(null);
        this.setResizable(false);
        this.setLayout(new BorderLayout());
        this.getContentPane().add(panel());
    }

    private JPanel panel() {
        PanelDegradado panel = new PanelDegradado(new Color(3, 150, 241), new Color(132, 198, 213));
        panel.setLayout(new GridBagLayout());
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.NONE; // Cambiado a NONE para respetar el preferredSize

        c.gridx = 0; c.gridy = 0;
        panel.add(inputAmount = amountInput(), c);

        c.gridx = 1;
        panel.add(inputCurrency = currencySelector(), c);

        c.gridx = 2;
        panel.add(outputAmount = amountOutput(), c);

        c.gridx = 3;
        panel.add(outputCurrency = currencySelector(), c);

        c.gridx = 0; c.gridy = 1;
        c.gridwidth = 4;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(30, 10, 10, 10);
        panel.add(calculateButton(), c);

        return panel;
    }

    private Component calculateButton() {
        BotonRedondeado button = new BotonRedondeado("Exchange", 25);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(new Color(0, 253, 129));
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(200, 45));
        button.addActionListener(e -> commands.get("exchange").execute());
        return button;
    }

    private JTextField amountInput() {
        JTextFieldRedondeado field = new JTextFieldRedondeado(8, 15);
        field.setFont(new Font("SansSerif", Font.BOLD, 16));
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(130, 40)); // Altura fija
        return field;
    }

    private JTextField amountOutput() {
        JTextFieldRedondeado field = new JTextFieldRedondeado(8, 15);
        field.setEditable(false);
        field.setFont(new Font("SansSerif", Font.BOLD, 16));
        field.setBackground(new Color(240, 240, 240));
        field.setPreferredSize(new Dimension(130, 40)); // Altura fija
        return field;
    }

    private JComboBox<Currency> currencySelector() {
        JComboBoxRedondeado<Currency> combo = new JComboBoxRedondeado<>(toArray(currencies), 15);
        combo.setFont(new Font("Segoe UI", Font.BOLD, 14));
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(130, 40)); // Altura fija
        combo.setRenderer(new CurrencyRenderer());
        return combo;
    }

    private Currency[] toArray(List<Currency> currencies) {
        return currencies.toArray(new Currency[0]);
    }

    public void addCommand(String name, Command command) {
        this.commands.put(name, command);
    }

    public MoneyDialog moneyDialog() {
        return () -> new Money(inputAmount(), inputCurrency());
    }

    public CurrencyDialog currencyDialog() {
        return this::outputCurrency;
    }

    public MoneyDisplay moneyDisplay() {
        return money -> outputAmount.setText(String.format("%.2f", money.amount()));
    }

    private double inputAmount() {
        return toDouble(inputAmount.getText());
    }

    private double toDouble(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private Currency inputCurrency() {
        return (Currency) inputCurrency.getSelectedItem();
    }

    private Currency outputCurrency() {
        return (Currency) outputCurrency.getSelectedItem();
    }

    // --- CLASES DE DISEÑO MEJORADAS ---

    public static class JTextFieldRedondeado extends JTextField {
        private final int radio;
        public JTextFieldRedondeado(int columns, int radio) {
            super(columns);
            this.radio = radio;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 10));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio, radio);
            g2.dispose();
            super.paintComponent(g);
        }
        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(200, 200, 200));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio, radio);
            g2.dispose();
        }
    }

    public static class JComboBoxRedondeado<E> extends JComboBox<E> {
        private final int radio;
        public JComboBoxRedondeado(E[] items, int radio) {
            super(items);
            this.radio = radio;
            setOpaque(false);
            setUI(new ModernComboBoxUI());
            setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio, radio);
            g2.dispose();
            super.paintComponent(g);
        }
        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(200, 200, 200));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio, radio);
            g2.dispose();
        }
    }

    private static class ModernComboBoxUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton button = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(100, 100, 100));
                    g2.setStroke(new BasicStroke(2));
                    int size = 8;
                    int x = (getWidth() - size) / 2;
                    int y = (getHeight() - size / 2) / 2;
                    Path2D path = new Path2D.Double();
                    path.moveTo(x, y);
                    path.lineTo(x + size / 2.0, y + size / 2.0);
                    path.lineTo(x + size, y);
                    g2.draw(path);
                    g2.dispose();
                }
            };
            button.setBorder(BorderFactory.createEmptyBorder());
            button.setContentAreaFilled(false);
            return button;
        }
        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {}
    }

    // --- RENDERER E ICONOS ---

    private static class CurrencyRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Currency c) {
                label.setText(c.code());
                label.setIcon(loadIcon(c.code()));
                label.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                label.setOpaque(index >= 0 || isSelected);
            }
            if (isSelected) {
                label.setBackground(new Color(3, 150, 241));
                label.setForeground(Color.WHITE);
            } else {
                label.setForeground(Color.BLACK);
            }
            return label;
        }

        private ImageIcon loadIcon(String code) {
            String path = "/flags/" + code.toLowerCase() + ".png";
            URL imgURL = getClass().getResource(path);
            if (imgURL != null) {
                ImageIcon icon = new ImageIcon(imgURL);
                return new ImageIcon(icon.getImage().getScaledInstance(24, 16, Image.SCALE_SMOOTH));
            }
            return null;
        }
    }

    // El PanelDegradado y BotonRedondeado se mantienen igual...
    public static class PanelDegradado extends JPanel {
        private final Color colorInicio;
        private final Color colorFin;
        public PanelDegradado(Color inicio, Color fin) { this.colorInicio = inicio; this.colorFin = fin; }
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setPaint(new GradientPaint(0, 0, colorInicio, 0, getHeight(), colorFin));
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    public static class BotonRedondeado extends JButton {
        private final int radio;
        public BotonRedondeado(String texto, int radio) { super(texto); this.radio = radio; setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false); }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isArmed()) g2.setColor(getBackground().darker());
            else if (getModel().isRollover()) g2.setColor(getBackground().brighter());
            else g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio, radio);
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2, (getHeight() + fm.getAscent()) / 2 - 2);
            g2.dispose();
        }
    }
}