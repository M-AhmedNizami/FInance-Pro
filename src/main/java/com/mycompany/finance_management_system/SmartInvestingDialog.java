package com.mycompany.finance_management_system;

import java.awt.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class SmartInvestingDialog extends JDialog {

    private static final Color[] RISK_COLORS = {UiKit.GREEN, new Color(245, 158, 11), UiKit.RED};
    private static final String[] RISK_NAMES = {"Low", "Medium", "High"};
    private static final String[] RISK_RATES = {"8", "12", "16"};

    /** Use this if you don't have past monthly expenses handy. */
    public SmartInvestingDialog(Window parent) {
        this(parent, new double[0]);
    }

    /** monthlyExpenses = total expense of each past month, oldest first. */
    public SmartInvestingDialog(Window parent, double[] monthlyExpenses) {
        super(parent, "Smart Investing", ModalityType.APPLICATION_MODAL);
        setSize(580, 810);
        setResizable(false);
        setLocationRelativeTo(parent);
        setContentPane(new Content(monthlyExpenses));
    }

    /** The whole screen (kept separate from the dialog window). */
    static class Content extends JPanel {

        private final JTextField monthlyField = field("5000");
        private final JTextField yearsField = field("5");
        private final JTextField rateField = field("12");
        private final UiKit.Pill[] riskPills = new UiKit.Pill[3];
        private int risk = 0;

        private final MetricCard card1 = new MetricCard();
        private final MetricCard card2 = new MetricCard();
        private final MetricCard card3 = new MetricCard();
        private final BarChart chart = new BarChart();
        private final JTextArea details = new JTextArea();
        private final UiKit.Pill quickBtn =
                new UiKit.Pill("Quick Calculate", UiKit.CARD_LIGHT, new Color(62, 66, 76), UiKit.TEXT);
        private final UiKit.Pill aiBtn =
                new UiKit.Pill("AI Forecast (ML)", UiKit.TEAL, new Color(20, 184, 166), Color.WHITE);
        private final double[] monthlyExpenses;

        Content(double[] monthlyExpenses) {
            this.monthlyExpenses = monthlyExpenses;
            setLayout(new BorderLayout());
            setBackground(UiKit.BG);

            // ---- header ----
            UiKit.GradientHeader header =
                    new UiKit.GradientHeader(new Color(15, 118, 110), new Color(16, 185, 129));
            header.setLayout(new BorderLayout(14, 0));
            header.setBorder(new EmptyBorder(16, 20, 16, 20));
            JPanel titles = new JPanel();
            titles.setOpaque(false);
            titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
            JLabel title = new JLabel("Smart Investing");
            title.setFont(UiKit.font(Font.BOLD, 20));
            title.setForeground(Color.WHITE);
            JLabel sub = new JLabel("Plan a monthly SIP with an ML forecast");
            sub.setFont(UiKit.font(Font.PLAIN, 12));
            sub.setForeground(new Color(209, 250, 229));
            titles.add(Box.createVerticalGlue());
            titles.add(title);
            titles.add(sub);
            titles.add(Box.createVerticalGlue());
            header.add(new JLabel(UiKit.investIcon(46)), BorderLayout.WEST);
            header.add(titles, BorderLayout.CENTER);
            add(header, BorderLayout.NORTH);

            // ---- inputs card ----
            UiKit.RoundPanel inputs = new UiKit.RoundPanel(UiKit.CARD, UiKit.BORDER, 16);
            inputs.setLayout(new GridBagLayout());
            inputs.setBorder(new EmptyBorder(14, 16, 16, 16));
            place(inputs, label("Monthly investment (Rs.)"), 0, 0, 0);
            place(inputs, label("Duration (years)"), 1, 0, 0);
            place(inputs, monthlyField, 0, 1, 4);
            place(inputs, yearsField, 1, 1, 4);
            place(inputs, label("Expected return / year (%)"), 0, 2, 12);
            place(inputs, label("Risk profile"), 1, 2, 12);
            place(inputs, rateField, 0, 3, 4);

            JPanel riskRow = new JPanel(new GridLayout(1, 3, 6, 0));
            riskRow.setOpaque(false);
            for (int i = 0; i < 3; i++) {
                final int idx = i;
                riskPills[i] = new UiKit.Pill(RISK_NAMES[i], UiKit.CARD_LIGHT, UiKit.CARD_LIGHT, UiKit.MUTED);
                riskPills[i].setFont(UiKit.font(Font.BOLD, 12));
                riskPills[i].setBorder(new EmptyBorder(8, 6, 8, 6));
                riskPills[i].addActionListener(e -> selectRisk(idx));
                riskRow.add(riskPills[i]);
            }
            place(inputs, riskRow, 1, 3, 4);
            selectRisk(0);

            // ---- buttons ----
            quickBtn.setArc(14);
            aiBtn.setArc(14);
            quickBtn.addActionListener(e -> quickCalculate());
            aiBtn.addActionListener(e -> aiForecast());
            JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
            buttons.setOpaque(false);
            buttons.add(quickBtn);
            buttons.add(aiBtn);

            // ---- results ----
            JPanel metrics = new JPanel(new GridLayout(1, 3, 10, 0));
            metrics.setOpaque(false);
            card1.set("Total invested", "-", UiKit.BLUE);
            card2.set("Estimated value", "-", UiKit.GREEN);
            card3.set("Estimated profit", "-", new Color(45, 212, 191));
            metrics.add(card1);
            metrics.add(card2);
            metrics.add(card3);

            JPanel top = new JPanel();
            top.setOpaque(false);
            top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
            for (JComponent c : new JComponent[]{inputs, buttons, metrics, chart}) {
                c.setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            inputs.setMaximumSize(new Dimension(Integer.MAX_VALUE, inputs.getPreferredSize().height));
            buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            metrics.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));
            chart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
            chart.setPreferredSize(new Dimension(100, 150));
            top.add(inputs);
            top.add(Box.createVerticalStrut(12));
            top.add(buttons);
            top.add(Box.createVerticalStrut(12));
            top.add(metrics);
            top.add(Box.createVerticalStrut(10));
            top.add(chart);

            details.setEditable(false);
            details.setLineWrap(true);
            details.setWrapStyleWord(true);
            details.setBackground(UiKit.CARD);
            details.setForeground(UiKit.TEXT);
            details.setFont(new Font("Consolas", Font.PLAIN, 12));
            details.setBorder(new EmptyBorder(10, 12, 10, 12));
            details.setText("Quick Calculate = simple compound-interest formula.\n"
                    + "AI Forecast = ML expense forecast + 5000-scenario simulation "
                    + "(needs the Python server running).");
            JScrollPane sp = new JScrollPane(details);
            sp.setBorder(BorderFactory.createLineBorder(UiKit.BORDER));
            sp.getViewport().setBackground(UiKit.CARD);

            JPanel body = new JPanel(new BorderLayout(0, 10));
            body.setOpaque(false);
            body.setBorder(new EmptyBorder(14, 16, 16, 16));
            body.add(top, BorderLayout.NORTH);
            body.add(sp, BorderLayout.CENTER);
            add(body, BorderLayout.CENTER);
        }

        // ------------------------------------------------------------ helpers
        private static JTextField field(String text) {
            JTextField f = new JTextField(text);
            f.setFont(UiKit.font(Font.PLAIN, 14));
            f.setForeground(UiKit.TEXT);
            f.setCaretColor(UiKit.TEXT);
            f.setBackground(new Color(24, 26, 30));
            f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UiKit.BORDER, 1, true),
                    new EmptyBorder(8, 10, 8, 10)));
            return f;
        }

        private static JLabel label(String text) {
            JLabel l = new JLabel(text);
            l.setFont(UiKit.font(Font.PLAIN, 12));
            l.setForeground(UiKit.MUTED);
            return l;
        }

        private static void place(JPanel p, JComponent c, int x, int y, int top) {
            GridBagConstraints gc = new GridBagConstraints();
            gc.gridx = x;
            gc.gridy = y;
            gc.weightx = 0.5;
            gc.fill = GridBagConstraints.HORIZONTAL;
            gc.insets = new Insets(top, x == 0 ? 0 : 7, 0, x == 0 ? 7 : 0);
            p.add(c, gc);
        }

        private void selectRisk(int i) {
            risk = i;
            rateField.setText(RISK_RATES[i]);
            for (int k = 0; k < 3; k++) {
                if (k == i) {
                    riskPills[k].setColors(RISK_COLORS[k], RISK_COLORS[k], Color.WHITE);
                } else {
                    riskPills[k].setColors(UiKit.CARD_LIGHT, new Color(62, 66, 76), UiKit.MUTED);
                }
            }
        }

        private static String rs(double v) {
            return String.format("Rs. %,.0f", v);
        }

        /** Short money format used on the chart: Lac and Crore. */
        private static String compact(double v) {
            if (v >= 1e7) return String.format("Rs. %.2f Cr", v / 1e7);
            if (v >= 1e5) return String.format("Rs. %.2f Lac", v / 1e5);
            return String.format("Rs. %,.0f", v);
        }

        private double[] readInputs() {
            try {
                double p = Double.parseDouble(monthlyField.getText().trim());
                double y = Double.parseDouble(yearsField.getText().trim());
                double r = Double.parseDouble(rateField.getText().trim());
                if (p <= 0 || y <= 0 || r < 0) throw new NumberFormatException();
                return new double[]{p, y, r};
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid positive numbers.");
                return null;
            }
        }

        // ------------------------------------------------------------ actions
        private void quickCalculate() {
            double[] in = readInputs();
            if (in == null) return;
            int n = (int) Math.round(in[1] * 12);
            double r = in[2] / 100.0 / 12.0;
            double fv = (r == 0) ? in[0] * n : in[0] * ((Math.pow(1 + r, n) - 1) / r) * (1 + r);
            double invested = in[0] * n;

            card1.set("Total invested", rs(invested), UiKit.BLUE);
            card2.set("Estimated value", rs(fv), UiKit.GREEN);
            card3.set("Estimated profit", rs(fv - invested), new Color(45, 212, 191));
            chart.set(new String[]{"Invested", "Estimated value"},
                    new double[]{invested, fv}, new Color[]{UiKit.BLUE, UiKit.GREEN});
            details.setText(String.format(
                    "Quick estimate at %.1f%% per year for %.1f years.%n%n"
                    + "Returns are assumptions, not guaranteed. Try 'AI Forecast (ML)' "
                    + "to see bad, typical and good scenarios.", in[2], in[1]));
            details.setCaretPosition(0);
        }

        private void aiForecast() {
            double[] in = readInputs();
            if (in == null) return;
            final double p = in[0], y = in[1];
            final int riskLevel = risk;
            details.setText("Running ML forecast and simulation...");
            quickBtn.setEnabled(false);
            aiBtn.setEnabled(false);
            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() throws Exception {
                    return ApiClient.invest(p, y, riskLevel, monthlyExpenses);
                }

                @Override
                protected void done() {
                    try {
                        showAiResult(get());
                    } catch (Exception ex) {
                        details.setText("AI server not reachable.\nStart it first: python server.py");
                    }
                    quickBtn.setEnabled(true);
                    aiBtn.setEnabled(true);
                }
            }.execute();
        }

        private void showAiResult(String text) {
            Double invested = grab(text, "Total invested:\\s+Rs\\. ([\\d,]+)");
            Double bad = grab(text, "Bad case \\(10%\\):\\s+Rs\\. ([\\d,]+)");
            Double typical = grab(text, "Typical \\(median\\):\\s+Rs\\. ([\\d,]+)");
            Double good = grab(text, "Good case \\(90%\\):\\s+Rs\\. ([\\d,]+)");
            if (invested != null && bad != null && typical != null && good != null) {
                Color amber = new Color(245, 158, 11);
                Color blue = new Color(96, 165, 250);
                card1.set("Bad case", rs(bad), amber);
                card2.set("Typical", rs(typical), new Color(52, 211, 153));
                card3.set("Good case", rs(good), blue);
                chart.set(new String[]{"Invested", "Bad", "Typical", "Good"},
                        new double[]{invested, bad, typical, good},
                        new Color[]{new Color(107, 114, 128), amber, UiKit.GREEN, UiKit.BLUE});
            }
            details.setText(text);
            details.setCaretPosition(0);
        }

        private static Double grab(String text, String regex) {
            Matcher m = Pattern.compile(regex).matcher(text);
            if (!m.find()) return null;
            try {
                return Double.parseDouble(m.group(1).replace(",", ""));
            } catch (NumberFormatException e) {
                return null;
            }
        }

        // ------------------------------------------------------------ components
        private static class MetricCard extends UiKit.RoundPanel {
            private final JLabel titleLbl = new JLabel();
            private final JLabel valueLbl = new JLabel();

            MetricCard() {
                super(UiKit.CARD, UiKit.BORDER, 14);
                setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
                setBorder(new EmptyBorder(12, 14, 12, 14));
                titleLbl.setFont(UiKit.font(Font.BOLD, 11));
                titleLbl.setForeground(UiKit.MUTED);
                valueLbl.setFont(UiKit.font(Font.BOLD, 16));
                add(titleLbl);
                add(Box.createVerticalStrut(6));
                add(valueLbl);
            }

            void set(String title, String value, Color accent) {
                titleLbl.setText(title.toUpperCase());
                valueLbl.setText(value);
                valueLbl.setForeground(accent);
                revalidate();
                repaint();
            }
        }

        private static class BarChart extends UiKit.RoundPanel {
            private String[] labels;
            private double[] values;
            private Color[] colors;

            BarChart() {
                super(UiKit.CARD, UiKit.BORDER, 14);
            }

            void set(String[] labels, double[] values, Color[] colors) {
                this.labels = labels;
                this.values = values;
                this.colors = colors;
                repaint();
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = UiKit.hq(g);
                int w = getWidth(), h = getHeight();
                if (values == null) {
                    g2.setFont(UiKit.font(Font.PLAIN, 12));
                    g2.setColor(UiKit.MUTED);
                    String s = "Run a calculation to see the projection";
                    g2.drawString(s, (w - g2.getFontMetrics().stringWidth(s)) / 2, h / 2 + 4);
                    g2.dispose();
                    return;
                }
                int n = values.length;
                int padX = 24, top = 30, bottom = 28;
                double max = 1;
                for (double v : values) max = Math.max(max, v);
                int slot = (w - 2 * padX) / n;
                int barW = Math.min(76, slot * 5 / 8);
                int base = h - bottom;
                int maxH = base - top;

                g2.setColor(UiKit.BORDER);
                g2.drawLine(padX, base, w - padX, base);
                for (int i = 0; i < n; i++) {
                    int bh = Math.max(3, (int) Math.round(values[i] / max * maxH));
                    int x = padX + i * slot + (slot - barW) / 2;
                    int y = base - bh;
                    g2.setColor(colors[i]);
                    g2.fillRoundRect(x, y, barW, bh, 10, 10);

                    g2.setFont(UiKit.font(Font.BOLD, 12));
                    g2.setColor(UiKit.TEXT);
                    String v = compact(values[i]);
                    g2.drawString(v, x + (barW - g2.getFontMetrics().stringWidth(v)) / 2, y - 6);

                    g2.setFont(UiKit.font(Font.PLAIN, 11));
                    g2.setColor(UiKit.MUTED);
                    g2.drawString(labels[i], x + (barW - g2.getFontMetrics().stringWidth(labels[i])) / 2, h - 10);
                }
                g2.dispose();
            }
        }
    }
}
