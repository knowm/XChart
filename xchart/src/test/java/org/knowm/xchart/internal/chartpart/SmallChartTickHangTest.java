package org.knowm.xchart.internal.chartpart;

import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.time.Duration;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;

class SmallChartTickHangTest {

  @ParameterizedTest
  @CsvSource({
    "5500000, 7000000, 9900000, 240",
    "15060, 17000, 19145, 200",
    "15060, 17000, 19145, 240"
  })
  void smallChartPaintsWithoutHanging(double x0, double x1, double x2, int width) {
    assertTimeoutPreemptively(
        Duration.ofSeconds(15),
        () -> {
          XYChart chart = new XYChartBuilder().width(width).height(300).build();
          chart.addSeries("s", new double[] {x0, x1, x2}, new double[] {1, 2, 3});
          BufferedImage image = new BufferedImage(width, 300, BufferedImage.TYPE_INT_ARGB);
          Graphics2D g = image.createGraphics();
          try {
            chart.paint(g, width, 300);
          } finally {
            g.dispose();
          }
        });
  }
}
