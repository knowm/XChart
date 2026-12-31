package org.knowm.xchart.standalone.issues;

import java.awt.event.MouseWheelEvent;
import java.util.Locale;
import javax.swing.JFrame;
import javax.swing.WindowConstants;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.XYSeries;
import org.knowm.xchart.XChartPanel;
import org.knowm.xchart.internal.chartpart.AxesChart;
import org.knowm.xchart.internal.chartpart.ChartButton;
import org.knowm.xchart.internal.chartpart.ChartZoom;

/**
 * Demonstrates issue #663 — installing a custom {@link ChartZoom} on an {@link XChartPanel}.
 *
 * <p>{@code SelectionZoom} was replaced by {@code ChartZoom}. Subclasses override {@link
 * XChartPanel#createChartZoom} to supply their own handler. This demo's handler:
 *
 * <ul>
 *   <li>overrides {@code filterXByScreen}, the hook for loading more data for the selected window
 *   <li>opts into wheel zoom with {@code isWheelZoomEnabled} and overrides {@code mouseWheelMoved}
 *   <li>reaches the reset button through {@link ChartZoom#getResetButton()}
 * </ul>
 *
 * <p>Drag a range to zoom, scroll to zoom around the cursor, and press the reset button,
 * double-click, or Escape to restore the full series. Position, font and colors of the reset
 * button stay on {@link org.knowm.xchart.ChartButtonConfig}.
 */
public class TestForIssue663 {

  private static final String BASE_TITLE = "Issue #663 — custom ChartZoom";

  public static void main(String[] args) {

    CustomZoomPanel panel = new CustomZoomPanel(getChart());
    panel.setZoomEnabled(true).setZoomResetByButton(true).setZoomResetByDoubleClick(true);

    // The installed handler and its reset button are available to custom zoom UIs. The button
    // starts hidden; ChartZoom shows it after a zoom when setZoomResetByButton is enabled.
    ChartButton resetButton = panel.getChartZoom().getResetButton();
    resetButton.setVisible(false);

    JFrame frame = new JFrame(BASE_TITLE);
    frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    frame.add(panel);
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }

  /** Constructs and returns the chart without launching a window (headless-safe). */
  public static XYChart getChart() {

    int n = 400;
    double[] xData = new double[n];
    double[] yData = new double[n];
    for (int i = 0; i < n; i++) {
      xData[i] = i;
      yData[i] = Math.sin(i / 12.0) * 10 + i / 40.0;
    }

    XYChart chart =
        new XYChartBuilder()
            .width(800)
            .height(500)
            .title(BASE_TITLE)
            .xAxisTitle("X")
            .yAxisTitle("Y")
            .build();
    chart.addSeries("series", xData, yData);
    return chart;
  }

  /** Panel that installs {@link WheelZoom} instead of the default handler. */
  private static final class CustomZoomPanel extends XChartPanel<XYChart> {

    private CustomZoomPanel(XYChart chart) {

      super(chart);
    }

    @Override
    protected ChartZoom createChartZoom(
        AxesChart<?, ?> chart, XChartPanel<?> panel, String resetString) {

      return new WheelZoom(chart, panel, resetString);
    }
  }

  /**
   * Drag-zoom plus wheel zoom. {@code filterXByScreen} is where an application would fetch a denser
   * series for the selected x window before the default filter runs.
   */
  private static final class WheelZoom extends ChartZoom {

    private final double fullMin;
    private final double fullMax;

    private WheelZoom(AxesChart<?, ?> chart, XChartPanel<?> panel, String resetString) {

      super(chart, panel, resetString);
      double[] range = visibleXRange();
      fullMin = range[0];
      fullMax = range[1];
    }

    @Override
    public boolean filterXByScreen(int screenXmin, int screenXmax) {

      double minValue = chart.getChartXFromCoordinate(Math.min(screenXmin, screenXmax));
      double maxValue = chart.getChartXFromCoordinate(Math.max(screenXmin, screenXmax));
      // Load or trim source data for [minValue, maxValue] here, then let the default filter run.
      chart.setTitle(
          String.format(Locale.ROOT, "Issue #663 — zoom %.1f to %.1f", minValue, maxValue));
      return super.filterXByScreen(screenXmin, screenXmax);
    }

    @Override
    public boolean isWheelZoomEnabled() {

      return true;
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {

      double[] range = visibleXRange();
      double min = range[0];
      double max = range[1];
      double span = max - min;
      if (!(span > 0) || Double.isInfinite(span)) {
        return;
      }

      double anchor = chart.getChartXFromCoordinate(e.getX());
      if (Double.isNaN(anchor)) {
        anchor = (min + max) / 2.0;
      } else if (anchor < min) {
        anchor = min;
      } else if (anchor > max) {
        anchor = max;
      }

      // Scroll up zooms in; scroll down zooms out toward the original series.
      double factor = e.getWheelRotation() > 0 ? 1.25 : 0.8;
      double newSpan = span * factor;
      double left = (anchor - min) / span;
      double newMin = anchor - left * newSpan;
      double newMax = newMin + newSpan;
      if (newMin <= fullMin && newMax >= fullMax) {
        resetZoom();
        return;
      }

      int screenMin = (int) Math.round(chart.getScreenXFromChart(newMin));
      int screenMax = (int) Math.round(chart.getScreenXFromChart(newMax));
      if (screenMin > screenMax) {
        int swap = screenMin;
        screenMin = screenMax;
        screenMax = swap;
      }
      filtered = filterXByScreen(screenMin, screenMax);
      getResetButton().setVisible(filtered && xChartPanel.isZoomResetByButton());
      xChartPanel.invalidate();
      xChartPanel.repaint();
      e.consume();
    }

    @Override
    public void resetZoom() {

      chart.setTitle(BASE_TITLE);
      super.resetZoom();
    }

    private double[] visibleXRange() {

      double min = Double.POSITIVE_INFINITY;
      double max = Double.NEGATIVE_INFINITY;
      for (Object series : chart.getSeriesCollection()) {
        if (!(series instanceof XYSeries)) {
          continue;
        }
        XYSeries xySeries = (XYSeries) series;
        min = Math.min(min, xySeries.getXMin());
        max = Math.max(max, xySeries.getXMax());
      }
      return new double[] {min, max};
    }
  }
}
