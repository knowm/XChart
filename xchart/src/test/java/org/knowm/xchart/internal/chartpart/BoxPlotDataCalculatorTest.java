package org.knowm.xchart.internal.chartpart;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.knowm.xchart.BoxChart;
import org.knowm.xchart.BoxChartBuilder;
import org.knowm.xchart.BoxSeries;
import org.knowm.xchart.style.BoxStyler;
import org.knowm.xchart.style.BoxStyler.BoxplotCalCulationMethod;

class BoxPlotDataCalculatorTest {

  private final BoxChart chart = new BoxChartBuilder().build();
  private final BoxPlotDataCalculator<BoxStyler, BoxSeries> calculator =
      new BoxPlotDataCalculator<>();

  @Test
  void npAveragesAdjacentSamplesAtIntegerRanks() {
    chart.getStyler().setBoxplotCalCulationMethod(BoxplotCalCulationMethod.NP);
    BoxSeries series = chart.addSeries("values", List.of(40, 10, 30, 20));

    BoxPlotData box = calculator.calculate(Map.of("values", series), chart.getStyler()).get(0);

    assertThat(box.q1).isEqualTo(15);
    assertThat(box.median).isEqualTo(25);
    assertThat(box.q3).isEqualTo(35);
  }

  @Test
  void nPlusOneUsesTheEndpointsForTwoSamples() {
    chart.getStyler().setBoxplotCalCulationMethod(BoxplotCalCulationMethod.N_PLUS_1);
    BoxSeries series = chart.addSeries("values", List.of(2, 6));

    BoxPlotData box = calculator.calculate(Map.of("values", series), chart.getStyler()).get(0);

    assertThat(box.q1).isEqualTo(2);
    assertThat(box.median).isEqualTo(4);
    assertThat(box.q3).isEqualTo(6);
  }
}
