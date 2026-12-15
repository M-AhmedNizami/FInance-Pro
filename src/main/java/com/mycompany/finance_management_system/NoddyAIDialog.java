package com.mycompany.finance_management_system;

import java.awt.*;
import java.math.BigDecimal;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class NoddyAIDialog extends JDialog {

    public interface BudgetAction {
        String monthLabel();                                  
        void apply(BigDecimal limit) throws Exception;        
    }

    private static final Pattern BUDGET_TAG =
            Pattern.compile("\\[\\[SET_BUDGET:([^\\]]*)\\]\\]");
    private static final int MAX_TEXT_WIDTH = 340;

    public NoddyAIDialog(Window parent, String userName, double balance,
                         double monthlyExpense, double monthlyBudget,
                         Map<String, Double> categories) {
        this(parent, userName, balance, monthlyExpense, monthlyBudget, categories, "", null);
    }

    public NoddyAIDialog(Window parent, String userName, double balance,
                         double monthlyExpense, double monthlyBudget,
                         Map<String, Double> categories, String extraContext) {
        this(parent, userName, balance, monthlyExpense, monthlyBudget, categories,
                extraContext, null);
    }

    public NoddyAIDialog(Window parent, String userName, double balance,
                         double monthlyExpense, double monthlyBudget,
                         Map<String, Double> categories, String extraContext,
                         BudgetAction budgetAction) {
        super(parent, "Noddy AI", ModalityType.APPLICATION_MODAL);
        setSize(560, 700);
        setResizable(false);
        setLocationRelativeTo(parent);
        setContentPane(new Content(userName, balance, monthlyExpense, monthlyBudget,
                categories, extraContext, budgetAction));
    }

    /** The whole chat screen (kept separate from the dialog window). */
    static class Content extends JPanel {

        private final String userName;
        private final String extraContext; // plans, recent transactions, monthly totals
        private final BudgetAction budgetAction; // may be null
        private final double balance;
        private final double monthlyExpense;
        private final double monthlyBudget; // 0 if not set
        private final Map<String, Double> categories;

        private final JPanel chatPanel = new JPanel();
        private final JScrollPane scroll;
        private final JTextField input = new JTextField();
        private final UiKit.Pill sendBtn =
                new UiKit.Pill("Send", UiKit.PURPLE, new Color(124, 58, 237), Color.WHITE);
        private final JPanel chips = new JPanel(new GridLayout(2, 3, 8, 8));
        private JComponent thinkingRow;

        Content(String userName, double balance, double monthlyExpense, double monthlyBudget,
                Map<String, Double> categories, String extraContext, BudgetAction budgetAction) {
            this.userName = userName;
            this.extraContext = extraContext;
            this.budgetAction = budgetAction;
            this.balance = balance;
            this.monthlyExpense = monthlyExpense;
            this.monthlyBudget = monthlyBudget;
            this.categories = categories;

            setLayout(new BorderLayout());
            setBackground(UiKit.BG);

            // ---- header ----
            UiKit.GradientHeader header =
                    new UiKit.GradientHeader(new Color(91, 33, 182), new Color(139, 92, 246));
            header.setLayout(new BorderLayout(14, 0));
            header.setBorder(new EmptyBorder(16, 20, 16, 20));
            JPanel titles = new JPanel();
            titles.setOpaque(false);
            titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
            JLabel title = new JLabel("Noddy AI");
            title.setFont(UiKit.font(Font.BOLD, 20));
            title.setForeground(Color.WHITE);
            JLabel sub = new JLabel("Your personal finance assistant");
            sub.setFont(UiKit.font(Font.PLAIN, 12));
            sub.setForeground(new Color(233, 213, 255));
            titles.add(Box.createVerticalGlue());
            titles.add(title);
            titles.add(sub);
            titles.add(Box.createVerticalGlue());
            header.add(new JLabel(UiKit.robotIcon(46)), BorderLayout.WEST);
            header.add(titles, BorderLayout.CENTER);
            add(header, BorderLayout.NORTH);

            // ---- chat area ----
            chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
            chatPanel.setOpaque(false);
            chatPanel.setBorder(new EmptyBorder(10, 0, 10, 0));
            JPanel chatWrap = new JPanel(new BorderLayout());
            chatWrap.setBackground(UiKit.CHAT_BG);
            chatWrap.add(chatPanel, BorderLayout.NORTH);
            scroll = new JScrollPane(chatWrap);
            scroll.setBorder(null);
            scroll.getViewport().setBackground(UiKit.CHAT_BG);
            scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            add(scroll, BorderLayout.CENTER);

            // ---- suggestion chips + input bar ----
            chips.setOpaque(false);
            String[][] suggestions = {
                {"My balance", "What is my balance?"},
                {"Budget status", "How is my budget doing this month?"},
                {"Plan progress", "How much have I saved in each of my future plans?"},
                {"Saving tips", "Give me 3 practical tips to save more."},
                {"Suggest budget", "Suggest a monthly budget for me."},
                {"Top spending", "Which category do I spend the most on?"}
            };
            for (String[] s : suggestions) {
                UiKit.Pill chip = new UiKit.Pill(s[0], UiKit.CARD_LIGHT, new Color(62, 66, 76), UiKit.TEXT);
                chip.setFont(UiKit.font(Font.PLAIN, 12));
                chip.setBorder(new EmptyBorder(7, 10, 7, 10));
                final String question = s[1];
                chip.addActionListener(e -> send(question));
                chips.add(chip);
            }

            UiKit.RoundPanel inputBar = new UiKit.RoundPanel(UiKit.CARD, UiKit.BORDER, 26);
            inputBar.setLayout(new BorderLayout(8, 0));
            inputBar.setBorder(new EmptyBorder(5, 16, 5, 5));
            input.setBorder(null);
            input.setOpaque(true);
            input.setBackground(UiKit.CARD);
            input.setForeground(UiKit.TEXT);
            input.setCaretColor(UiKit.TEXT);
            input.setFont(UiKit.font(Font.PLAIN, 14));
            input.putClientProperty("JTextField.placeholderText", "Ask Noddy about your money...");
            inputBar.add(input, BorderLayout.CENTER);
            inputBar.add(sendBtn, BorderLayout.EAST);

            JPanel south = new JPanel(new BorderLayout(0, 10));
            south.setBackground(UiKit.BG);
            south.setBorder(new EmptyBorder(12, 14, 14, 14));
            south.add(chips, BorderLayout.NORTH);
            south.add(inputBar, BorderLayout.CENTER);
            add(south, BorderLayout.SOUTH);

            sendBtn.addActionListener(e -> send(input.getText()));
            input.addActionListener(e -> send(input.getText()));

            say("Noddy", "Hi " + userName + "! I can help with your balance, budget, spending "
                    + "and future plans.\nTap a suggestion below or ask me anything.");
        }

        // ------------------------------------------------------------ sending
        private void send(String q) {
            final String question = q == null ? "" : q.trim();
            if (question.isEmpty() || !input.isEnabled()) return;
            input.setText("");
            chips.setVisible(false);
            say("You", question);
            setBusy(true);
            thinkingRow = addRow("Noddy", "Thinking...");

            new SwingWorker<String, Void>() {
                @Override
                protected String doInBackground() {
                    try {
                        return ApiClient.chat(question, userName, balance, monthlyExpense,
                                monthlyBudget, categories, extraContext);
                    } catch (Exception ex) {
                        return offlineReply(question.toLowerCase())
                                + "\n(Error: " + ex.getMessage() + ")";
                    }
                }

                @Override
                protected void done() {
                    removeThinking();
                    try {
                        handleReply(get());
                    } catch (Exception ignored) {
                    }
                    setBusy(false);
                    input.requestFocus();
                }
            }.execute();
        }

        private void setBusy(boolean busy) {
            input.setEnabled(!busy);
            sendBtn.setEnabled(!busy);
        }

        /** Shows Noddy's reply; if it asks to set the budget, confirm with the user first. */
        private void handleReply(String text) {
            Matcher m = BUDGET_TAG.matcher(text);
            BigDecimal newBudget = null;
            if (m.find()) {
                try {
                    newBudget = new BigDecimal(m.group(1).replace(",", "").trim());
                } catch (NumberFormatException ignored) {
                }
            }
            say("Noddy", BUDGET_TAG.matcher(text).replaceAll("").trim());

            if (newBudget == null || newBudget.signum() <= 0 || budgetAction == null) return;
            int ok = JOptionPane.showConfirmDialog(this,
                    "Set the budget for " + budgetAction.monthLabel() + " to Rs. "
                            + newBudget.stripTrailingZeros().toPlainString() + "?",
                    "Noddy AI - set budget", JOptionPane.YES_NO_OPTION);
            if (ok != JOptionPane.YES_OPTION) {
                say("Noddy", "Okay, I did not change your budget.");
                return;
            }
            try {
                budgetAction.apply(newBudget);
                say("Noddy", "Done. Your budget for " + budgetAction.monthLabel() + " is now Rs. "
                        + newBudget.stripTrailingZeros().toPlainString() + ".");
            } catch (Exception ex) {
                say("Noddy", "Sorry, I couldn't save the budget: " + ex.getMessage());
            }
        }

        // ------------------------------------------------------------ chat bubbles
        void say(String who, String text) {
            addRow(who, clean(text));
        }

        /** Removes simple markdown (**bold**, "* " bullets, # headings) from AI replies. */
        private static String clean(String s) {
            String t = s.replace("**", "").replace("__", "");
            t = t.replaceAll("(?m)^\\s*[*-]\\s+", "\u2022 ");
            t = t.replaceAll("(?m)^#+\\s*", "");
            return t.trim();
        }

        private JComponent addRow(String who, String text) {
            boolean mine = "You".equals(who);
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(4, 12, 4, 12));
            row.setAlignmentX(Component.LEFT_ALIGNMENT);

            JPanel holder = new JPanel(new FlowLayout(mine ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
            holder.setOpaque(false);
            holder.add(new Bubble(text, mine));
            row.add(holder, BorderLayout.CENTER);

            if (!mine) {
                JLabel avatar = new JLabel(UiKit.robotIcon(30));
                avatar.setVerticalAlignment(SwingConstants.TOP);
                row.add(avatar, BorderLayout.WEST);
            }
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));

            chatPanel.add(row);
            chatPanel.revalidate();
            chatPanel.repaint();
            SwingUtilities.invokeLater(() -> {
                JScrollBar bar = scroll.getVerticalScrollBar();
                bar.setValue(bar.getMaximum());
            });
            return row;
        }

        private void removeThinking() {
            if (thinkingRow != null) {
                chatPanel.remove(thinkingRow);
                chatPanel.revalidate();
                chatPanel.repaint();
                thinkingRow = null;
            }
        }

        private static class Bubble extends JPanel {
            private final boolean mine;

            Bubble(String text, boolean mine) {
                this.mine = mine;
                setOpaque(false);
                setLayout(new BorderLayout());
                setBorder(new EmptyBorder(9, 14, 9, 14));

                JTextArea area = new JTextArea(text);
                area.setEditable(false);
                area.setOpaque(false);
                area.setBorder(null);
                area.setFont(UiKit.font(Font.PLAIN, 14));
                area.setForeground(mine ? Color.WHITE : UiKit.TEXT);
                area.setWrapStyleWord(true);

                area.setLineWrap(false);
                int width = Math.min(area.getPreferredSize().width + 2, MAX_TEXT_WIDTH);
                area.setLineWrap(true);
                area.setSize(width, Short.MAX_VALUE);
                area.setPreferredSize(new Dimension(width, area.getPreferredSize().height));
                add(area, BorderLayout.CENTER);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = UiKit.hq(g);
                g2.setColor(mine ? UiKit.BLUE : UiKit.CARD_LIGHT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        }

        // ------------------------------------------------------------ offline fallback
        private String offlineReply(String q) {
            if (has(q, "balance")) {
                return String.format("Your total balance is Rs. %,.0f.", balance);
            }
            if (has(q, "budget")) {
                if (monthlyBudget <= 0) return "You haven't set a monthly budget yet.";
                double pct = monthlyExpense / monthlyBudget * 100;
                return String.format("You spent Rs. %,.0f of Rs. %,.0f (%.0f%%).",
                        monthlyExpense, monthlyBudget, pct);
            }
            if (has(q, "spend", "spent", "expense", "top", "category")) {
                return String.format("This month you spent Rs. %,.0f. %s",
                        monthlyExpense, topCategory());
            }
            return "AI server is offline. I can still answer: balance, budget, expenses.";
        }

        private String topCategory() {
            if (categories == null || categories.isEmpty()) return "No expenses recorded this month.";
            String best = null;
            double max = -1;
            for (Map.Entry<String, Double> e : categories.entrySet()) {
                if (e.getValue() > max) {
                    max = e.getValue();
                    best = e.getKey();
                }
            }
            return String.format("Top category: %s (Rs. %,.0f).", best, max);
        }

        private boolean has(String q, String... words) {
            for (String w : words) if (q.contains(w)) return true;
            return false;
        }
    }
}
