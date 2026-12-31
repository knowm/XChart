package org.knowm.xchart;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;
import org.knowm.xchart.internal.chartpart.AxesChart;
import org.knowm.xchart.internal.chartpart.ChartButton;
import org.knowm.xchart.internal.chartpart.ChartZoom;

/**
 * Headless coverage for the zoom handler exposed so custom {@link ChartZoom} implementations can be
 * installed, and for the screen/chart coordinate conversions those implementations rely on.
 */
public class XChartPanelZoomTest {

  @Test
  void getChartZoomIsNullUntilZoomIsEnabled() {

    XChartPanel<XYChart> panel = new XChartPanel<>(sampleChart());
    assertThat(panel.getChartZoom()).isNull();
    assertThat(panel.getMouseWheelListeners()).isEmpty();

    panel.setZoomEnabled(true);

    ChartZoom installed = panel.getChartZoom();
    assertThat(installed).isExactlyInstanceOf(ChartZoom.class);
    assertThat(panel.getMouseWheelListeners()).isEmpty();

    panel.setZoomResetByButton(false);
    ChartZoom rewired = panel.getChartZoom();
    assertThat(rewired).isNotSameAs(installed).isExactlyInstanceOf(ChartZoom.class);
    assertThat(panel.getMouseWheelListeners()).isEmpty();

    panel.setZoomEnabled(false);
    assertThat(panel.getChartZoom()).isNull();
    assertThat(panel.getMouseWheelListeners()).isEmpty();
  }

  @Test
  void rewiringAndDisablingZoomDetachVisibleResetButtons() {

    XChartPanel<XYChart> panel = new XChartPanel<>(sampleChart());
    panel.setZoomEnabled(true);
    for (int i = 0; i < 3; i++) {
      ChartButton button = panel.getChartZoom().getResetButton();
      button.setVisible(true);
      assertThat(panel.getMouseListeners()).containsOnlyOnce(button);
      assertThat(panel.getMouseMotionListeners()).containsOnlyOnce(button);

      if (i < 2) {
        panel.setZoomResetByDoubleClick(!panel.isZoomResetByDoubleClick());
      } else {
        panel.setZoomEnabled(false);
      }

      assertThat(panel.getMouseListeners()).doesNotContain(button);
      assertThat(panel.getMouseMotionListeners()).doesNotContain(button);
    }
  }

  @Test
  void createChartZoomInstallsTheSubclassAsTheWheelListener() {

    CustomPanel panel = new CustomPanel(sampleChart());
    assertThat(panel.getChartZoom()).isNull();

    panel.setZoomEnabled(true);

    assertThat(panel.getChartZoom()).isInstanceOf(CustomZoom.class).isSameAs(panel.created);
    assertThat(panel.getMouseWheelListeners()).containsExactly(panel.created);

    MouseWheelEvent event =
        new MouseWheelEvent(
            panel,
            MouseEvent.MOUSE_WHEEL,
            0L,
            0,
            20,
            20,
            20,
            20,
            0,
            false,
            MouseWheelEvent.WHEEL_UNIT_SCROLL,
            1,
            -1);
    for (MouseWheelListener listener : panel.getMouseWheelListeners()) {
      listener.mouseWheelMoved(event);
    }
    assertThat(((CustomZoom) panel.getChartZoom()).wheelEvents).isEqualTo(1);

    panel.setZoomResetByButton(false);
    assertThat(panel.getMouseWheelListeners()).containsExactly(panel.getChartZoom());
    panel.setZoomEnabled(false);
    assertThat(panel.getMouseWheelListeners()).isEmpty();
  }

  @Test
  void resetButtonVisibilityRoundTrips() {

    XChartPanel<XYChart> panel = new XChartPanel<>(sampleChart());
    panel.setZoomEnabled(true);
    ChartButton button = panel.getChartZoom().getResetButton();

    assertThat(button).isNotNull();
    assertThat(button.isVisible()).isFalse();
    assertThat(opaquePixels(panel.getChartZoom())).isZero();

    button.setVisible(true);
    assertThat(button.isVisible()).isTrue();
    assertThat(opaquePixels(panel.getChartZoom())).isPositive();

    button.setVisible(false);
    assertThat(button.isVisible()).isFalse();
    assertThat(opaquePixels(panel.getChartZoom())).isZero();
  }

  @Test
  void axesCoordinateConversionsRoundTripAfterPaint() {

    XYChart chart = sampleChart();
    BufferedImage image =
        new BufferedImage(chart.getWidth(), chart.getHeight(), BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    chart.paint(g, chart.getWidth(), chart.getHeight());
    g.dispose();

    assertThat(chart.getScreenXFromChart(4)).isGreaterThan(chart.getScreenXFromChart(1));
    double screenX = chart.getScreenXFromChart(2.5);
    assertThat(chart.getChartXFromCoordinate((int) Math.round(screenX))).isCloseTo(2.5, within(0.05));
    assertThat(chart.getScreenXFromChart(chart.getChartXFromCoordinate((int) Math.round(screenX))))
        .isCloseTo(screenX, within(1.0));

    // Screen Y grows downward, so a larger chart value sits higher on the screen.
    assertThat(chart.getScreenYFromChart(2)).isGreaterThan(chart.getScreenYFromChart(5));
    double screenY = chart.getScreenYFromChart(3.5);
    assertThat(chart.getChartYFromCoordinate((int) Math.round(screenY))).isCloseTo(3.5, within(0.05));
    assertThat(chart.getChartYFromCoordinate((int) Math.round(screenY), 0))
        .isCloseTo(3.5, within(0.05));
    assertThat(chart.getScreenYFromChart(3.5, 0)).isCloseTo(screenY, within(0.001));
    assertThat(chart.getScreenYFromChart(chart.getChartYFromCoordinate((int) Math.round(screenY))))
        .isCloseTo(screenY, within(1.0));
  }

  /** Paints only the zoom overlay, which draws the reset button when it is visible. */
  private static int opaquePixels(ChartZoom zoom) {

    BufferedImage image = new BufferedImage(220, 80, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    g.setClip(0, 0, image.getWidth(), image.getHeight());
    zoom.paint(g);
    g.dispose();
    int count = 0;
    for (int y = 0; y < image.getHeight(); y++) {
      for (int x = 0; x < image.getWidth(); x++) {
        if ((image.getRGB(x, y) >>> 24) != 0) {
          count++;
        }
      }
    }
    return count;
  }

  private static XYChart sampleChart() {

    XYChart chart =
        new XYChartBuilder().width(800).height(600).title("zoom").xAxisTitle("X").yAxisTitle("Y").build();
    chart.addSeries("s", new double[] {0, 1, 2, 3, 4, 5}, new double[] {1, 3, 2, 6, 4, 5});
    return chart;
  }

  private static final class CustomPanel extends XChartPanel<XYChart> {

    private ChartZoom created;

    private CustomPanel(XYChart chart) {

      super(chart);
    }

    @Override
    protected ChartZoom createChartZoom(
        AxesChart<?, ?> chart, XChartPanel<?> panel, String resetString) {

      created = new CustomZoom(chart, panel, resetString);
      return created;
    }
  }

  private static final class CustomZoom extends ChartZoom {

    private int wheelEvents;

    private CustomZoom(AxesChart<?, ?> chart, XChartPanel<?> panel, String resetString) {

      super(chart, panel, resetString);
    }

    @Override
    public boolean isWheelZoomEnabled() {

      return true;
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {

      wheelEvents++;
    }
  }
}
