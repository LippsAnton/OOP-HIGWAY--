package ui;

import model.*;
import simulation.Highway;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Random;

public class HighwayGUI extends JFrame {
    private static final Color COLOR_BUTTON_STEP = new Color(46, 204, 113);
    private static final Color COLOR_BUTTON_SPEED = new Color(52, 152, 219);
    private static final Color COLOR_BUTTON_DIST = new Color(155, 89, 182);
    private static final Color COLOR_BUTTON_TYPE = new Color(230, 126, 34);
    private static final Color COLOR_TABLE_HEADER = new Color(41, 128, 185);
    private static final Color COLOR_STATS_BG = new Color(255, 248, 225);
    private static final Color COLOR_TABLE_BG = Color.WHITE;
    private static final Font  FONT_MAIN = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font  FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);

    private Highway highway;
    private DefaultTableModel tableModel;
    private JTextArea statsArea;
    private int currentTime = 0;

    public HighwayGUI() {
        setTitle("Автострада – симуляция движения");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setContentPane(new GradientPanel());
        getContentPane().setLayout(new BorderLayout());

        highway = new Highway();
        generateRandomCars(30);

        String[] columns = {"ID", "Тип", "Скорость (км/ч)", "Путь (м)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setFont(FONT_MAIN);
        table.setRowHeight(26);
        table.setBackground(COLOR_TABLE_BG);
        table.setSelectionBackground(new Color(200, 220, 255));
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(COLOR_TABLE_HEADER);
        table.getTableHeader().setForeground(Color.WHITE);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        tableScroll.setOpaque(false);
        tableScroll.getViewport().setOpaque(false);

        statsArea = new JTextArea(12, 35);
        statsArea.setEditable(false);
        statsArea.setFont(FONT_MAIN);
        statsArea.setBackground(COLOR_STATS_BG);
        statsArea.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(COLOR_TABLE_HEADER, 1),
                new EmptyBorder(8, 8, 8, 8)
        ));
        JScrollPane statsScroll = new JScrollPane(statsArea);
        statsScroll.setBorder(BorderFactory.createEmptyBorder());
        statsScroll.setOpaque(false);
        statsScroll.getViewport().setOpaque(false);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(15, 20, 20, 20));

        JButton stepBtn      = createColoredButton("Шаг (1 сек)", COLOR_BUTTON_STEP);
        JButton sortSpeedBtn = createColoredButton("Сортировка по скорости", COLOR_BUTTON_SPEED);
        JButton sortDistBtn  = createColoredButton("Сортировка по дистанции", COLOR_BUTTON_DIST);
        JButton sortTypeBtn  = createColoredButton("Сортировка по типу", COLOR_BUTTON_TYPE);

        buttonPanel.add(stepBtn);
        buttonPanel.add(sortSpeedBtn);
        buttonPanel.add(sortDistBtn);
        buttonPanel.add(sortTypeBtn);

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);
        leftPanel.add(tableScroll, BorderLayout.CENTER);
        leftPanel.setBorder(new EmptyBorder(10, 10, 10, 5));

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.add(statsScroll, BorderLayout.CENTER);
        rightPanel.setBorder(new EmptyBorder(10, 5, 10, 10));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        split.setResizeWeight(0.6);
        split.setBorder(null);
        split.setOpaque(false);
        add(split, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        stepBtn.addActionListener(e -> doStep());
        sortSpeedBtn.addActionListener(e -> { highway.sortBySpeed(); refreshTable(); updateStats(); });
        sortDistBtn.addActionListener(e -> { highway.sortByDist(); refreshTable(); updateStats(); });
        sortTypeBtn.addActionListener(e -> { highway.sortByType(); refreshTable(); updateStats(); });

        refreshTable();
        updateStats();
        setVisible(true);
    }

    private JButton createColoredButton(String text, Color bgColor) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        btn.setFont(FONT_BOLD);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 20, 8, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        return btn;
    }

    private class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            int w = getWidth();
            int h = getHeight();
            Color color1 = new Color(235, 245, 255);
            Color color2 = new Color(200, 220, 250);
            GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, w, h);
        }
    }

    private void generateRandomCars(int count) {
        Random r = new Random();
        for (int i = 0; i < count; i++) {
            int type = r.nextInt(4);
            boolean off = r.nextDouble() < 0.2;
            Car c;
            if (type == 0) {
                c = new Passenger(3.5 + r.nextDouble() * 1.5, 90 + r.nextDouble() * 30, off);
            } else if (type == 1) {
                c = new Taxi(3.5 + r.nextDouble() * 1.5, 90 + r.nextDouble() * 30, off);
            } else if (type == 2) {
                c = new Truck(6 + r.nextDouble() * 6, 60 + r.nextDouble() * 20, off);
            } else {
                c = new Bus(8 + r.nextDouble() * 4, 60 + r.nextDouble() * 20, off);
            }
            highway.add(c);
        }
    }

    private void doStep() {
        if (currentTime >= 500) {
            statsArea.append("Симуляция завершена (500 сек).\n");
            return;
        }
        highway.update();
        currentTime++;
        refreshTable();
        updateStats();
        if (currentTime % 100 == 0) {
            statsArea.append("--- Время " + currentTime + " сек ---\n");
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Car c : highway.getCars()) {
            String type;
            if (c instanceof Taxi) type = "Такси";
            else if (c instanceof Bus) type = "Автобус";
            else if (c instanceof Truck) type = "Груз";
            else type = "Легк";
            tableModel.addRow(new Object[]{
                    c.getId(),
                    type,
                    Math.round(c.getSpeed()),
                    Math.round(c.getDist())
            });
        }
    }

    private void updateStats() {
        statsArea.setText(highway.getStatsText());
        statsArea.append("\n\nВремя симуляции: " + currentTime + " сек / 500 сек");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HighwayGUI::new);
    }
}