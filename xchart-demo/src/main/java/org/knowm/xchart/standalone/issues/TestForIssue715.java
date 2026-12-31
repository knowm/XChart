package org.knowm.xchart.standalone.issues;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;
import org.knowm.xchart.AnnotationLine;
import org.knowm.xchart.SwingWrapper;
import org.knowm.xchart.XYChart;
import org.knowm.xchart.XYChartBuilder;
import org.knowm.xchart.style.Styler;

/** The vertical line for June 2014 should fall between the 2014 and 2015 ticks (issue #715). */
public class TestForIssue715 {

  public static void main(String[] args) {
    new SwingWrapper<>(getChart()).displayChart();
  }

  public static XYChart getChart() {
    XYChart chart =
        new XYChartBuilder()
            .width(1600)
            .theme(Styler.ChartTheme.GGPlot2)
            .xAxisTitle("Date")
            .yAxisTitle("Message Count")
            .build();
    chart.getStyler().setTimezone(TimeZone.getTimeZone("UTC"));

    List<Date> dates = new ArrayList<>();
    List<Integer> counts = new ArrayList<>();
    dates.add(Date.from(Instant.parse("2011-12-01T00:00:00Z")));
    counts.add(10);
    for (LocalDate date = LocalDate.of(2012, 1, 10);
        date.getYear() <= 2022;
        date = date.plusMonths(1)) {
      dates.add(Date.from(date.atStartOfDay(ZoneOffset.UTC).toInstant()));
      counts.add(10 + date.getMonthValue());
    }
    chart.addSeries("Messages", dates, counts);
    long june = Instant.parse("2014-06-01T00:00:00Z").toEpochMilli();
    chart.addAnnotation(new AnnotationLine(june, true, false));
    return chart;
  }
}
