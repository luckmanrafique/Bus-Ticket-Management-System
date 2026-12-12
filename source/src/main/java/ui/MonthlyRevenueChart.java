
package ui;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class MonthlyRevenueChart extends JPanel {

    private Map<String, Double> revenueData = new LinkedHashMap<>();

    public MonthlyRevenueChart() {

        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(700, 350));

        setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(225, 230, 235)
                        ),
                        BorderFactory.createEmptyBorder(
                                15, 15, 15, 15
                        )
                )
        );
    }

    public void setRevenueData(Map<String, Double> revenueData) {

        this.revenueData = new LinkedHashMap<>(revenueData);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int width = getWidth();
        int height = getHeight();

        int left = 75;
        int right = 25;
        int top = 45;
        int bottom = 75;

        int chartWidth = width - left - right;
        int chartHeight = height - top - bottom;

        g2.setColor(new Color(20, 39, 70));
        g2.setFont(new Font("Times New Roman", Font.BOLD, 16));

        g2.drawString(
                "Monthly Revenue (BDT)",
                left,
                25
        );

        if (revenueData.isEmpty()) {

            g2.setFont(new Font("Times New Roman", Font.PLAIN, 14));
            g2.setColor(Color.GRAY);

            g2.drawString(
                    "No revenue data available.",
                    left + 30,
                    top + chartHeight / 2
            );

            g2.dispose();
            return;
        }

        double maxRevenue = revenueData.values()
                .stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0);

        maxRevenue = Math.max(maxRevenue, 1000);

        double step = Math.ceil(maxRevenue / 4 / 1000) * 1000;
        double maxValue = step * 4;

        NumberFormat numberFormat =
                NumberFormat.getNumberInstance(Locale.US);

        numberFormat.setMaximumFractionDigits(0);

        g2.setFont(new Font("Times New Roman", Font.PLAIN, 10));

        for (int i = 0; i <= 4; i++) {

            int y = top + chartHeight -
                    (i * chartHeight / 4);

            double value = i * step;

            g2.setColor(new Color(225, 230, 235));

            g2.drawLine(
                    left,
                    y,
                    width - right,
                    y
            );

            g2.setColor(new Color(90, 100, 110));

            g2.drawString(
                    numberFormat.format(value),
                    5,
                    y + 4
            );
        }

        int count = revenueData.size();
        int slotWidth = chartWidth / count;
        int barWidth = Math.min(45, slotWidth / 2);

        int index = 0;

        for (Map.Entry<String, Double> entry :
                revenueData.entrySet()) {

            double revenue = entry.getValue();

            int barHeight = (int) (
                    (revenue / maxValue) * chartHeight
            );

            int x = left +
                    index * slotWidth +
                    (slotWidth - barWidth) / 2;

            int y = top + chartHeight - barHeight;

            g2.setColor(new Color(52, 152, 219));

            g2.fillRoundRect(
                    x,
                    y,
                    barWidth,
                    Math.max(barHeight, 2),
                    8,
                    8
            );

            g2.setColor(new Color(20, 39, 70));

            String month = entry.getKey();

            FontMetrics fm = g2.getFontMetrics();

            int monthX = x +
                    (barWidth - fm.stringWidth(month)) / 2;

            g2.drawString(
                    month,
                    monthX,
                    top + chartHeight + 20
            );

            if (revenue > 0) {

                String value = numberFormat.format(revenue);

                int valueX = x +
                        (barWidth - fm.stringWidth(value)) / 2;

                g2.setFont(new Font("Times New Roman", Font.BOLD, 10));

                g2.drawString(
                        value,
                        valueX,
                        Math.max(top - 5, y - 7)
                );

                g2.setFont(new Font("Times New Roman", Font.PLAIN, 10));
            }

            index++;
        }

        g2.dispose();
    }
}
