package org.knowm.xchart.internal.chartpart;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.Map;
import org.knowm.xchart.BubbleSeries;
import org.knowm.xchart.internal.Utils;
import org.knowm.xchart.style.BubbleStyler;

public class PlotContent_Bubble<ST extends BubbleStyler, S extends BubbleSeries>
    extends PlotContent_<ST, S> {

  private final ST stylerBubble;
  private final AxesChart<ST, S> axesChart;

  /**
   * Constructor
   *
   * @param chart
   */
  PlotContent_Bubble(AxesChart<ST, S> chart) {

    super(chart);
    this.axesChart = chart;
    stylerBubble = chart.getStyler();
  }

  @Override
  public void doPaint(Graphics2D g) {

    // X-Axis
    double xTickSpace = stylerBubble.getPlotContentSize() * getBounds().getWidth();
    double xLeftMargin = Utils.getTickStartOffset((int) getBounds().getWidth(), xTickSpace);

    // Y-Axis
    double yTickSpace = stylerBubble.getPlotContentSize() * getBounds().getHeight();
    double yTopMargin = Utils.getTickStartOffset((int) getBounds().getHeight(), yTickSpace);

    double xMin = axesChart.getXAxis().getMin();
    double xMax = axesChart.getXAxis().getMax();

    // logarithmic
    if (stylerBubble.isXAxisLogarithmic()) {
      xMin = Math.log10(xMin);
      xMax = Math.log10(xMax);
    }

    Map<String, S> map = chart.getSeriesMap();
    for (S series : map.values()) {

      if (!series.isEnabled()) {
        continue;
      }

      double yMin = axesChart.getYAxis(series.getYAxisGroup()).getMin();
      double yMax = axesChart.getYAxis(series.getYAxisGroup()).getMax();
      if (stylerBubble.isYAxisLogarithmic()) {
        yMin = Math.log10(yMin);
        yMax = Math.log10(yMax);
      }

      // data points

      for (int i = 0; i < series.getXData().length; i++) {

        double xOrig = series.getXData()[i];
        double x = xOrig;
        // System.out.println(x);
        if (stylerBubble.isXAxisLogarithmic()) {
          x = Math.log10(x);
        }
        // System.out.println(x);

        if (Double.isNaN(series.getYData()[i])) {

          // previousX = -Double.MAX_VALUE;
          // previousY = -Double.MAX_VALUE;
          continue;
        }

        double yOrig = series.getYData()[i];

        double y;

        // System.out.println(y);
        if (stylerBubble.isYAxisLogarithmic()) {
          y = Math.log10(yOrig);
        } else {
          y = yOrig;
        }
        // System.out.println(y);

        double xTransform = xLeftMargin + ((x - xMin) / (xMax - xMin) * xTickSpace);
        double yTransform =
            getBounds().getHeight() - (yTopMargin + (y - yMin) / (yMax - yMin) * yTickSpace);

        // a check if all x data are the exact same values
        if (Math.abs(xMax - xMin) / 5 == 0.0) {
          xTransform = getBounds().getWidth() / 2.0;
        }

        // a check if all y data are the exact same values
        if (Math.abs(yMax - yMin) / 5 == 0.0) {
          yTransform = getBounds().getHeight() / 2.0;
        }

        double xOffset = getBounds().getX() + xTransform;
        double yOffset = getBounds().getY() + yTransform;
        // System.out.println(xTransform);
        // System.out.println(xOffset);
        // System.out.println(yTransform);
        // System.out.println(yOffset);
        // System.out.println("---");

        // previousX = xOffset;
        // previousY = yOffset;

        // paint bubbles
        if (series.getExtraValues() != null) {

          double bubbleSize = series.getExtraValues()[i];

          // Draw it
          Shape bubble =
              new Ellipse2D.Double(
                  xOffset - bubbleSize / 2, yOffset - bubbleSize / 2, bubbleSize, bubbleSize);
          // set bubble color
          g.setColor(series.getFillColor());
          g.fill(bubble);

          // set bubble color
          g.setColor(series.getLineColor());
          g.setStroke(series.getLineStyle());
          g.draw(bubble);

          // add tooltips
          if (interactionData != null) {

            String[] customToolTips = series.getToolTips();
            if (series.isCustomToolTips()
                && customToolTips != null
                && i < customToolTips.length
                && customToolTips[i] != null) {
              interactionData
                  .addToolTip(bubble, xOffset, yOffset, 0, customToolTips[i])
                  .withSeries(series, i);
            } else {
              interactionData
                  .addToolTip(
                      bubble,
                      xOffset,
                      yOffset,
                      0,
                      axesChart.getXAxisFormat().format(xOrig),
                      axesChart.getYAxisFormat().format(yOrig))
                  .withSeries(series, i);
            }
          }
        }
      }
    }
  }
}
