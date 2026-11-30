package org.knowm.xchart.internal.chartpart;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.knowm.xchart.internal.series.AxesChartSeries;
import org.knowm.xchart.internal.series.AxesChartSeriesCategory;
import org.knowm.xchart.style.AxesChartStyler;
import org.knowm.xchart.style.BoxStyler;

/**
 * Calculate box plot data information for all series of BoxChart.
 *
 * @param <ST> BoxPlotStyler
 * @param <S> BoxSeries
 */
public class BoxPlotDataCalculator<ST extends AxesChartStyler, S extends AxesChartSeries> {

  public List<BoxPlotData> calculate(Map<String, S> seriesMap, ST boxPlotStyler) {

    List<BoxPlotData> boxPlotDataList = new ArrayList<>();
    for (S series : seriesMap.values()) {
      if (!series.isEnabled()) {
        continue;
      }

      double[] yRaw = ((AxesChartSeriesCategory) series).getYData();

      // filter out NaN values (converted from null), then sort a copy
      int count = 0;
      for (double v : yRaw) {
        if (!Double.isNaN(v)) count++;
      }
      if (count == 0) {
        boxPlotDataList.add(null);
        continue;
      }
      double[] data = new double[count];
      int idx = 0;
      for (double v : yRaw) {
        if (!Double.isNaN(v)) data[idx++] = v;
      }
      Arrays.sort(data);
      boxPlotDataList.add(
          BoxPlotData.fromSortedValues(
              data, ((BoxStyler) boxPlotStyler).getBoxplotCalCulationMethod()));
    }
    return boxPlotDataList;
  }
}
