package org.knowm.xchart.standalone.issues;

import java.awt.BorderLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import org.knowm.xchart.SwingWrapper;
import org.knowm.xchart.XYChart;

/** Drag to zoom, add the second series, then reset to see every point of both series. */
public class TestForIssue1054 {

  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          XYChart chart = getChart();
          SwingWrapper<XYChart> wrapper = new SwingWrapper<>(chart);
          JFrame frame = wrapper.displayChart();
          wrapper.getXChartPanel().setZoomEnabled(true);
          JButton add = new JButton("Add series");
          add.addActionListener(
              e -> {
                chart.addSeries(
                    "Added", new double[] {0, 1.75, 3, 4.25, 6}, new double[] {2, 4, 1, 3, 2});
                add.setEnabled(false);
                wrapper.getXChartPanel().repaint();
              });
          frame.add(add, BorderLayout.SOUTH);
          frame.pack();
        });
  }

  public static XYChart getChart() {
    XYChart chart = new XYChart(800, 500);
    chart.addSeries("Original", new double[] {0, 2, 4, 6}, new double[] {1, 3, 2, 4});
    return chart;
  }
}
