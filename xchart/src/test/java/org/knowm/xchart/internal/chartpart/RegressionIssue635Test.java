package org.knowm.xchart.internal.chartpart;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.knowm.xchart.BitmapEncoder;
import org.knowm.xchart.CategoryChart;
import org.knowm.xchart.CategoryChartBuilder;

/** Regression tests for <a href="https://github.com/knowm/XChart/issues/635">issue 635</a>. */
public class RegressionIssue635Test {

  @Test
  public void rendersCategoriesBeyondTheFirstSeries() {
    CategoryChart chart = new CategoryChartBuilder().width(400).height(400).build();
    chart.addSeries("one", new double[] {0.0}, new double[] {0.0});
    chart.addSeries("two", new double[] {0.0, 1.0}, new double[] {0.0, 1.0});

    BitmapEncoder.getBufferedImage(chart);

    assertThat(chart.axisPair.getXAxis().getAxisTickCalculator().getTickLocations()).hasSize(2);
  }

  @Test
  public void stackedBarsIncludeCategoriesMissingFromTheFirstSeries() {
    CategoryChart chart = new CategoryChartBuilder().width(400).height(400).build();
    chart.getStyler().setStacked(true);
    chart.addSeries("one", List.of("A"), List.of(2));
    chart.addSeries("two", List.of("A", "B"), List.of(3, -4));

    BitmapEncoder.getBufferedImage(chart);

    assertThat(chart.axisPair.getXAxis().getAxisTickCalculator().getTickLabels())
        .containsExactly("A", "B");
    assertThat(chart.axisPair.getYAxis().getMin()).isEqualTo(-4.0);
    assertThat(chart.axisPair.getYAxis().getMax()).isEqualTo(5.0);
  }
}
