package org.knowm.xchart.internal.chartpart;

import org.knowm.xchart.style.BoxStyler.BoxplotCalCulationMethod;

/**
 * Box plot data information(Upper whisker, Upper quartile, Middle quartile, Lower quartile, Lower
 * whisker)
 */
// TODO remove these BoxPlot DTOs
public class BoxPlotData {

  /** Upper whisker */
  protected double upper;

  /** Upper quartile */
  protected double q3;

  /** Middle quartile */
  protected double median;

  /** Lower quartile */
  protected double q1;

  /** Lower whisker */
  protected double lower;

  /** Calculates quartiles and whiskers from sorted, nonempty data. */
  static BoxPlotData fromSortedValues(
      double[] data, BoxplotCalCulationMethod boxplotCalCulationMethod) {

    BoxPlotData boxPlotData = new BoxPlotData();
    int n = data.length;
    double q1P = 0.0;
    double q2P = 0.0;
    double q3P = 0.0;
    double four = 4d;
    if (BoxplotCalCulationMethod.N_PLUS_1.equals(boxplotCalCulationMethod)) {
      q1P = (n + 1) / four;
      q2P = 2 * (n + 1) / four;
      q3P = 3 * (n + 1) / four;
    } else if (BoxplotCalCulationMethod.N_LESS_1.equals(boxplotCalCulationMethod)) {
      q1P = (n - 1) / four;
      q2P = 2 * (n - 1) / four;
      q3P = 3 * (n - 1) / four;
    } else if (BoxplotCalCulationMethod.NP.equals(boxplotCalCulationMethod)) {
      q1P = n / four;
      q2P = 2 * n / four;
      q3P = 3 * n / four;
    } else if (BoxplotCalCulationMethod.N_LESS_1_PLUS_1.equals(boxplotCalCulationMethod)) {
      q1P = (n - 1) / four + 1;
      q2P = 2 * (n - 1) / four + 1;
      q3P = 3 * (n - 1) / four + 1;
    }

    boxPlotData.q1 = getQuartile(data, q1P, boxplotCalCulationMethod);
    boxPlotData.median = getQuartile(data, q2P, boxplotCalCulationMethod);
    boxPlotData.q3 = getQuartile(data, q3P, boxplotCalCulationMethod);

    // Interquartile range, IQR = Q3 - Q1
    double irq = boxPlotData.q3 - boxPlotData.q1;

    // Lower whisker, lower = Q1 - 1.5 * IQR
    boxPlotData.lower = boxPlotData.q1 - 1.5 * irq;
    if (boxPlotData.lower < data[0]) {
      boxPlotData.lower = data[0];
    }

    // Upper whisker, upper = Q3 + 1.5 * IQR
    boxPlotData.upper = boxPlotData.q3 + 1.5 * irq;
    if (boxPlotData.upper > data[data.length - 1]) {
      boxPlotData.upper = data[data.length - 1];
    }
    return boxPlotData;
  }

  private static double getQuartile(
      double[] data, double qiP, BoxplotCalCulationMethod boxplotCalCulationMethod) {

    int previousItem = (int) Math.floor(qiP);
    int previousItem_index = previousItem == 0 ? 0 : previousItem - 1;
    int nextItem = (int) Math.ceil(qiP);
    int nextItem_index = data.length == 1 ? 0 : nextItem - 1;
    final double qi;
    if (BoxplotCalCulationMethod.NP == boxplotCalCulationMethod) {
      if (previousItem == nextItem) {
        qi = (data[previousItem_index] + data[nextItem_index]) / 2;
      } else {
        qi = data[nextItem_index];
      }
    } else {
      if (previousItem == nextItem) {
        qi = data[previousItem_index];
      } else {
        qi =
            data[previousItem_index] * (nextItem - qiP)
                + data[nextItem_index] * (qiP - previousItem);
      }
    }
    return qi;
  }
}
