package org.knowm.xchart.style;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;
import java.util.function.Function;

public abstract class AxesChartStyler extends Styler {

  // Chart Axes ///////////////////////////////
  private boolean xAxisTitleVisible;
  private boolean yAxisTitleVisible;
  private Font axisTitleFont;
  private boolean xAxisTicksVisible;
  private boolean yAxisTicksVisible;
  private Font axisTickLabelsFont;
  private int axisTickMarkLength;
  private int axisTickPadding;
  private Color axisTickMarksColor;
  private BasicStroke axisTickMarksStroke;
  private Color axisTickLabelsColor;
  private boolean isAxisTicksLineVisible;
  private boolean isAxisTicksMarksVisible;
  private int plotMargin;
  private int axisTitlePadding;
  private int xAxisTickMarkSpacingHint;
  private int yAxisTickMarkSpacingHint;
  private Map<Integer, Integer> yAxisTickMarkSpacingHintMap;
  private final Map<Integer, Double> yAxisTickIntervals = new HashMap<>();
  private boolean isXAxisLogarithmic;
  private boolean isYAxisLogarithmic;
  private Double xAxisMin;
  private Double xAxisMax;
  private final HashMap<Integer, Double> yAxisMinMap = new HashMap<>();
  private final HashMap<Integer, Double> yAxisMaxMap = new HashMap<>();

  // By default, all available labels are displayed
  // TODO what's this for anyway??
  private int xAxisMaxLabelCount = 0;

  // Chart Plot Area ///////////////////////////////
  private boolean isPlotGridHorizontalLinesVisible;
  private boolean isPlotGridVerticalLinesVisible;
  private boolean isPlotTicksMarksVisible;
  private Color plotGridLinesColor;
  private BasicStroke plotGridLinesStroke;

  // Error Bars ///////////////////////////////
  private Color errorBarsColor;
  private boolean isErrorBarsColorSeriesColor;

  // Formatting ////////////////////////////////
  private TimeZone timezone;
  private String datePattern;
  private String xAxisDecimalPattern;
  private String yAxisDecimalPattern;
  private Map<Integer, String> yAxisGroupDecimalPatternMap;
  private boolean xAxisLogarithmicDecadeOnly;
  private boolean yAxisLogarithmicDecadeOnly;
  private Function<Double, String> xAxisTickLabelsFormattingFunction;
  private Function<Double, String> yAxisTickLabelsFormattingFunction;

  // TickLabels and MarksColor colors for xAxis, yAxis, yAxisGroup ////////////////////////////////
  private Color xAxisTickLabelsColor;
  private Color yAxisTickLabelsColor;
  private Color xAxisTickMarksColor;
  private Color yAxisTickMarksColor;
  // TODO where's the axis title color map?? Add it here!
  private final Map<Integer, Color> yAxisGroupTickLabelsColorMap = new HashMap<>();
  private final Map<Integer, Color> yAxisGroupTickMarksColorMap = new HashMap<>();

  // Merged Y-Axes ///////////////////////////////////////////////////////////////
  /**
   * Maps each logical Y-axis group index to a visual group ID (= the minimum index in the merged
   * set). Only populated when {@link #mergeYAxisGroups(int...)} is called.
   */
  private final HashMap<Integer, Integer> yAxisGroupMergeMap = new HashMap<>();

  /**
   * @see #setMergedAxisColocateSlaveLabels
   */
  private boolean mergedAxisColocateSlaveLabels = false;

  /**
   * Vertical gap in pixels between a master tick label and the slave label stacked below it when
   * colocate mode is active. Default: {@code 6.0}.
   *
   * @see #setMergedAxisColocatedSlaveLabelsGap
   */
  private double mergedAxisColocatedSlaveLabelsGap = 6.0;

  private TextAlignment xAxisLabelAlignment = TextAlignment.Centre;
  private TextAlignment xAxisLabelAlignmentVertical = TextAlignment.Centre;
  private TextAlignment yAxisLabelAlignment = TextAlignment.Left;
  private int xAxisLabelRotation = 0;

  @Override
  void setAllStyles() {

    super.setAllStyles();

    // axes
    this.xAxisTitleVisible = theme.isXAxisTitleVisible();
    this.yAxisTitleVisible = theme.isYAxisTitleVisible();
    this.axisTitleFont = theme.getAxisTitleFont();
    this.xAxisTicksVisible = theme.isXAxisTicksVisible();
    this.yAxisTicksVisible = theme.isYAxisTicksVisible();
    this.axisTickLabelsFont = theme.getAxisTickLabelsFont();
    this.axisTickMarkLength = theme.getAxisTickMarkLength();
    this.axisTickPadding = theme.getAxisTickPadding();
    this.axisTickMarksColor = theme.getAxisTickMarksColor();
    this.axisTickMarksStroke = theme.getAxisTickMarksStroke();
    this.axisTickLabelsColor = theme.getAxisTickLabelsColor();
    this.isAxisTicksLineVisible = theme.isAxisTicksLineVisible();
    this.isAxisTicksMarksVisible = theme.isAxisTicksMarksVisible();
    this.plotMargin = theme.getPlotMargin();
    this.axisTitlePadding = theme.getAxisTitlePadding();
    this.xAxisTickMarkSpacingHint = theme.getXAxisTickMarkSpacingHint();
    this.yAxisTickMarkSpacingHint = theme.getYAxisTickMarkSpacingHint();
    this.yAxisTickMarkSpacingHintMap = new HashMap<>();
    this.isXAxisLogarithmic = false;
    this.isYAxisLogarithmic = false;
    this.xAxisMin = null;
    this.xAxisMax = null;
    this.yAxisMinMap.clear();
    this.yAxisMaxMap.clear();

    // Chart Plot Area ///////////////////////////////
    this.isPlotGridVerticalLinesVisible = theme.isPlotGridVerticalLinesVisible();
    this.isPlotGridHorizontalLinesVisible = theme.isPlotGridHorizontalLinesVisible();
    this.isPlotTicksMarksVisible = theme.isPlotTicksMarksVisible();
    this.plotGridLinesColor = theme.getPlotGridLinesColor();
    this.plotGridLinesStroke = theme.getPlotGridLinesStroke();

    // Error Bars ///////////////////////////////
    this.errorBarsColor = theme.getErrorBarsColor();
    this.isErrorBarsColorSeriesColor = theme.isErrorBarsColorSeriesColor();

    // Formatting ////////////////////////////////
    this.timezone = TimeZone.getDefault();
    this.datePattern = null; // if not null, this override pattern will be used
    this.xAxisDecimalPattern = null;
    this.yAxisDecimalPattern = null;
    this.yAxisGroupDecimalPatternMap = new HashMap<>();
    this.xAxisLogarithmicDecadeOnly = true;
    this.yAxisLogarithmicDecadeOnly = true;
  }

  // Chart Axes ///////////////////////////////

  public boolean isXAxisTitleVisible() {

    return xAxisTitleVisible;
  }

  /**
   * Set the x-axis title visibility
   *
   * @param xAxisTitleVisible
   */
  public AxesChartStyler setXAxisTitleVisible(boolean xAxisTitleVisible) {

    this.xAxisTitleVisible = xAxisTitleVisible;
    return this;
  }

  public boolean isYAxisTitleVisible() {

    return yAxisTitleVisible;
  }

  /**
   * Set the y-axis title visibility
   *
   * @param yAxisTitleVisible
   */
  public AxesChartStyler setYAxisTitleVisible(boolean yAxisTitleVisible) {

    this.yAxisTitleVisible = yAxisTitleVisible;
    return this;
  }

  /**
   * Set the x- and y-axis titles visibility
   *
   * @param isVisible
   */
  public AxesChartStyler setAxisTitlesVisible(boolean isVisible) {

    this.xAxisTitleVisible = isVisible;
    this.yAxisTitleVisible = isVisible;
    return this;
  }

  public Font getAxisTitleFont() {

    return axisTitleFont;
  }

  /**
   * Set the x- and y-axis title font
   *
   * @param axisTitleFont
   */
  public AxesChartStyler setAxisTitleFont(Font axisTitleFont) {

    this.axisTitleFont = axisTitleFont;
    return this;
  }

  public boolean isXAxisTicksVisible() {

    return xAxisTicksVisible;
  }

  /**
   * Set the x-axis tick marks and labels visibility
   *
   * @param xAxisTicksVisible
   */
  public AxesChartStyler setXAxisTicksVisible(boolean xAxisTicksVisible) {

    this.xAxisTicksVisible = xAxisTicksVisible;
    return this;
  }

  public boolean isYAxisTicksVisible() {

    return yAxisTicksVisible;
  }

  /**
   * Set the y-axis tick marks and labels visibility
   *
   * @param yAxisTicksVisible
   */
  public AxesChartStyler setYAxisTicksVisible(boolean yAxisTicksVisible) {

    this.yAxisTicksVisible = yAxisTicksVisible;
    return this;
  }

  /**
   * Set the x- and y-axis tick marks and labels visibility
   *
   * @param isVisible
   */
  public AxesChartStyler setAxisTicksVisible(boolean isVisible) {

    this.xAxisTicksVisible = isVisible;
    this.yAxisTicksVisible = isVisible;
    return this;
  }

  public Font getAxisTickLabelsFont() {

    return axisTickLabelsFont;
  }

  /**
   * Set the x- and y-axis tick label font
   *
   * @param axisTicksFont
   */
  public AxesChartStyler setAxisTickLabelsFont(Font axisTicksFont) {

    this.axisTickLabelsFont = axisTicksFont;
    return this;
  }

  public int getAxisTickMarkLength() {

    return axisTickMarkLength;
  }

  /**
   * Set the axis tick mark length (in pixels)
   *
   * @param axisTickMarkLength
   */
  public AxesChartStyler setAxisTickMarkLength(int axisTickMarkLength) {

    this.axisTickMarkLength = axisTickMarkLength;
    return this;
  }

  public int getAxisTickPadding() {

    return axisTickPadding;
  }

  /**
   * sets the padding (in pixels) between the tick labels and the tick marks
   *
   * @param axisTickPadding
   */
  public AxesChartStyler setAxisTickPadding(int axisTickPadding) {

    this.axisTickPadding = axisTickPadding;
    return this;
  }

  public Color getAxisTickMarksColor() {

    return axisTickMarksColor;
  }

  /**
   * sets the axis tick mark color
   *
   * @param axisTickColor
   */
  public AxesChartStyler setAxisTickMarksColor(Color axisTickColor) {

    this.axisTickMarksColor = axisTickColor;
    return this;
  }

  public BasicStroke getAxisTickMarksStroke() {

    return axisTickMarksStroke;
  }

  /**
   * sets the axis tick marks Stroke
   *
   * @param axisTickMarksStroke
   */
  public AxesChartStyler setAxisTickMarksStroke(BasicStroke axisTickMarksStroke) {

    this.axisTickMarksStroke = axisTickMarksStroke;
    return this;
  }

  public Color getAxisTickLabelsColor() {

    return axisTickLabelsColor;
  }

  /**
   * sets the axis tick label color
   *
   * @param axisTickLabelsColor
   */
  public AxesChartStyler setAxisTickLabelsColor(Color axisTickLabelsColor) {

    this.axisTickLabelsColor = axisTickLabelsColor;
    return this;
  }

  public boolean isAxisTicksLineVisible() {

    return isAxisTicksLineVisible;
  }

  /**
   * sets the visibility of the line parallel to the plot edges that go along with the tick marks
   *
   * @param isAxisTicksLineVisible
   */
  public AxesChartStyler setAxisTicksLineVisible(boolean isAxisTicksLineVisible) {

    this.isAxisTicksLineVisible = isAxisTicksLineVisible;
    return this;
  }

  public boolean isAxisTicksMarksVisible() {

    return isAxisTicksMarksVisible;
  }

  /**
   * sets the visibility of the tick marks
   *
   * @param isAxisTicksMarksVisible
   */
  public AxesChartStyler setAxisTicksMarksVisible(boolean isAxisTicksMarksVisible) {

    this.isAxisTicksMarksVisible = isAxisTicksMarksVisible;
    return this;
  }

  public int getPlotMargin() {

    return plotMargin;
  }

  /**
   * sets the margin (in pixels) around the plot area
   *
   * @param plotMargin
   */
  public AxesChartStyler setPlotMargin(int plotMargin) {

    this.plotMargin = plotMargin;
    return this;
  }

  public int getAxisTitlePadding() {

    return axisTitlePadding;
  }

  /**
   * sets the padding (in pixels) between the axis title and the tick labels
   *
   * @param axisTitlePadding
   */
  public AxesChartStyler setAxisTitlePadding(int axisTitlePadding) {

    this.axisTitlePadding = axisTitlePadding;
    return this;
  }

  public int getXAxisTickMarkSpacingHint() {

    return xAxisTickMarkSpacingHint;
  }

  /**
   * set the spacing (in pixels) between tick marks for the X-Axis
   *
   * @param xAxisTickMarkSpacingHint
   */
  public AxesChartStyler setXAxisTickMarkSpacingHint(int xAxisTickMarkSpacingHint) {

    this.xAxisTickMarkSpacingHint = xAxisTickMarkSpacingHint;
    return this;
  }

  public int getYAxisTickMarkSpacingHint() {

    return yAxisTickMarkSpacingHint;
  }

  /**
   * set the spacing (in pixels) between tick marks for the Y-Axis
   *
   * @param yAxisTickMarkSpacingHint
   */
  public AxesChartStyler setYAxisTickMarkSpacingHint(int yAxisTickMarkSpacingHint) {

    if (yAxisTickMarkSpacingHint < 0) {
      throw new IllegalArgumentException("yAxisTickMarkSpacingHint cannot be less than 0 !!!");
    }
    this.yAxisTickMarkSpacingHint = yAxisTickMarkSpacingHint;
    return this;
  }

  /**
   * Returns the spacing hint configured for a Y-axis group, or {@code null} if it uses the global
   * hint.
   *
   * @param yAxisGroup the Y-axis group
   * @return the group-specific hint in pixels, or {@code null}
   */
  public Integer getYAxisGroupTickMarkSpacingHint(int yAxisGroup) {

    return yAxisTickMarkSpacingHintMap.get(yAxisGroup);
  }

  /**
   * Sets a tick spacing hint in pixels for a linear numeric Y-axis group. This overrides the global
   * hint for that group, including when its data values are equally spaced. Tick positions are
   * calculated automatically; this does not set an interval in data units. Merged axes use the
   * master group's tick positions. Explicit group hints take precedence over the short-plot
   * squeeze. When a hint exceeds the available space, the axis retains its minimum and maximum
   * ticks if their formatted labels differ and positive tick space remains.
   *
   * @param yAxisGroup the Y-axis group
   * @param yAxisTickMarkSpacingHint the non-negative spacing hint, or {@code null} to use the
   *     global hint again
   * @return this styler
   */
  public AxesChartStyler setYAxisGroupTickMarkSpacingHint(
      int yAxisGroup, Integer yAxisTickMarkSpacingHint) {

    if (yAxisTickMarkSpacingHint == null) {
      yAxisTickMarkSpacingHintMap.remove(yAxisGroup);
    } else {
      if (yAxisTickMarkSpacingHint < 0) {
        throw new IllegalArgumentException("yAxisTickMarkSpacingHint cannot be less than 0 !!!");
      }
      yAxisTickMarkSpacingHintMap.put(yAxisGroup, yAxisTickMarkSpacingHint);
    }
    return this;
  }

  /** Returns the group's interval in linear Y-axis units, or {@code null} for automatic ticks. */
  public Double getYAxisGroupTickInterval(int group) {
    return yAxisTickIntervals.get(group);
  }

  /**
   * Sets a positive finite interval in linear Y-axis units. Ticks use the smallest multiple
   * that satisfies the pixel spacing hint. Synchronized axes follow their master.
   * Pass {@code null} to restore automatic ticks.
   */
  public AxesChartStyler setYAxisGroupTickInterval(int group, Double interval) {
    if (interval == null) {
      yAxisTickIntervals.remove(group);
    } else if (!Double.isFinite(interval) || interval <= 0) {
      throw new IllegalArgumentException("Tick interval must be positive and finite");
    } else {
      yAxisTickIntervals.put(group, interval);
    }
    return this;
  }

  public boolean isXAxisLogarithmic() {

    return isXAxisLogarithmic;
  }

  /**
   * sets the X-Axis to be rendered with a logarithmic scale or not
   *
   * @param isXAxisLogarithmic
   */
  public AxesChartStyler setXAxisLogarithmic(boolean isXAxisLogarithmic) {

    this.isXAxisLogarithmic = isXAxisLogarithmic;
    return this;
  }

  public boolean isYAxisLogarithmic() {

    return isYAxisLogarithmic;
  }

  /**
   * sets the Y-Axis to be rendered with a logarithmic scale or not
   *
   * @param isYAxisLogarithmic
   */
  public AxesChartStyler setYAxisLogarithmic(boolean isYAxisLogarithmic) {

    this.isYAxisLogarithmic = isYAxisLogarithmic;
    return this;
  }

  public Double getXAxisMin() {

    return xAxisMin;
  }

  public AxesChartStyler setXAxisMin(Double xAxisMin) {

    this.xAxisMin = xAxisMin;
    return this;
  }

  public Double getXAxisMax() {

    return xAxisMax;
  }

  public AxesChartStyler setXAxisMax(Double xAxisMax) {

    this.xAxisMax = xAxisMax;
    return this;
  }

  public AxesChartStyler setYAxisMin(Integer yAxisGroup, Double yAxisMin) {

    this.yAxisMinMap.put(yAxisGroup, yAxisMin);
    return this;
  }

  public Double getYAxisMin() {

    return yAxisMinMap.get(null);
  }

  public AxesChartStyler setYAxisMin(Double yAxisMin) {

    this.yAxisMinMap.put(null, yAxisMin);
    return this;
  }

  public Double getYAxisMin(Integer yAxisGroup) {

    return yAxisMinMap.get(yAxisGroup);
  }

  public AxesChartStyler setYAxisMax(Integer yAxisGroup, Double yAxisMax) {

    this.yAxisMaxMap.put(yAxisGroup, yAxisMax);
    return this;
  }

  public Double getYAxisMax() {

    return yAxisMaxMap.get(null);
  }

  public AxesChartStyler setYAxisMax(Double yAxisMax) {

    this.yAxisMaxMap.put(null, yAxisMax);
    return this;
  }

  public Double getYAxisMax(Integer yAxisGroup) {

    return yAxisMaxMap.get(yAxisGroup);
  }

  public int getXAxisMaxLabelCount() {

    return xAxisMaxLabelCount;
  }

  public AxesChartStyler setXAxisMaxLabelCount(int xAxisMaxLabelCount) {

    this.xAxisMaxLabelCount = xAxisMaxLabelCount;
    return this;
  }

  // Chart Plot Area ///////////////////////////////

  public boolean isPlotGridLinesVisible() {

    return isPlotGridHorizontalLinesVisible && isPlotGridVerticalLinesVisible;
  }

  /**
   * sets the visibility of the gridlines inside the plot area
   *
   * @param isPlotGridLinesVisible
   */
  public AxesChartStyler setPlotGridLinesVisible(boolean isPlotGridLinesVisible) {

    this.isPlotGridHorizontalLinesVisible = isPlotGridLinesVisible;
    this.isPlotGridVerticalLinesVisible = isPlotGridLinesVisible;
    return this;
  }

  public boolean isPlotGridHorizontalLinesVisible() {

    return isPlotGridHorizontalLinesVisible;
  }

  /**
   * sets the visibility of the horizontal gridlines on the plot area
   *
   * @param isPlotGridHorizontalLinesVisible
   */
  public AxesChartStyler setPlotGridHorizontalLinesVisible(
      boolean isPlotGridHorizontalLinesVisible) {

    this.isPlotGridHorizontalLinesVisible = isPlotGridHorizontalLinesVisible;
    return this;
  }

  public boolean isPlotGridVerticalLinesVisible() {

    return isPlotGridVerticalLinesVisible;
  }

  /**
   * sets the visibility of the vertical gridlines on the plot area
   *
   * @param isPlotGridVerticalLinesVisible
   */
  public AxesChartStyler setPlotGridVerticalLinesVisible(boolean isPlotGridVerticalLinesVisible) {

    this.isPlotGridVerticalLinesVisible = isPlotGridVerticalLinesVisible;
    return this;
  }

  public boolean isPlotTicksMarksVisible() {

    return isPlotTicksMarksVisible;
  }

  /**
   * sets the visibility of the ticks marks inside the plot area
   *
   * @param isPlotTicksMarksVisible
   */
  public AxesChartStyler setPlotTicksMarksVisible(boolean isPlotTicksMarksVisible) {

    this.isPlotTicksMarksVisible = isPlotTicksMarksVisible;
    return this;
  }

  public Color getPlotGridLinesColor() {

    return plotGridLinesColor;
  }

  /**
   * set the plot area's grid lines color
   *
   * @param plotGridLinesColor
   */
  public AxesChartStyler setPlotGridLinesColor(Color plotGridLinesColor) {

    this.plotGridLinesColor = plotGridLinesColor;
    return this;
  }

  public BasicStroke getPlotGridLinesStroke() {

    return plotGridLinesStroke;
  }

  /**
   * set the plot area's grid lines Stroke
   *
   * @param plotGridLinesStroke
   */
  public AxesChartStyler setPlotGridLinesStroke(BasicStroke plotGridLinesStroke) {

    this.plotGridLinesStroke = plotGridLinesStroke;
    return this;
  }

  // Error Bars ///////////////////////////////

  public Color getErrorBarsColor() {

    return errorBarsColor;
  }

  /**
   * Sets the color of the error bars
   *
   * @param errorBarsColor
   */
  public AxesChartStyler setErrorBarsColor(Color errorBarsColor) {

    this.errorBarsColor = errorBarsColor;
    return this;
  }

  public boolean isErrorBarsColorSeriesColor() {

    return isErrorBarsColorSeriesColor;
  }

  /**
   * Set true if the the error bar color should match the series color
   *
   * @return
   */
  public AxesChartStyler setErrorBarsColorSeriesColor(boolean isErrorBarsColorSeriesColor) {

    this.isErrorBarsColorSeriesColor = isErrorBarsColorSeriesColor;
    return this;
  }

  // Formatting ////////////////////////////////

  public TimeZone getTimezone() {

    return timezone;
  }

  /**
   * Set the timezone to use for formatting Date axis tick labels
   *
   * @param timezone the timezone to use when formatting date data
   */
  public AxesChartStyler setTimezone(TimeZone timezone) {

    this.timezone = timezone;
    return this;
  }

  public String getDatePattern() {

    return datePattern;
  }

  /**
   * Set the String formatter for Data x-axis
   *
   * @param datePattern - the pattern describing the date and time format
   */
  public AxesChartStyler setDatePattern(String datePattern) {

    this.datePattern = datePattern;
    return this;
  }

  public String getXAxisDecimalPattern() {

    return xAxisDecimalPattern;
  }

  /**
   * Set the decimal formatting pattern for the X-Axis
   *
   * @param xAxisDecimalPattern
   */
  public AxesChartStyler setXAxisDecimalPattern(String xAxisDecimalPattern) {

    this.xAxisDecimalPattern = xAxisDecimalPattern;
    return this;
  }

  public String getYAxisDecimalPattern() {

    return yAxisDecimalPattern;
  }

  /**
   * Set the decimal formatting pattern for the Y-Axis
   *
   * @param yAxisDecimalPattern
   */
  public AxesChartStyler setYAxisDecimalPattern(String yAxisDecimalPattern) {

    this.yAxisDecimalPattern = yAxisDecimalPattern;
    return this;
  }

  public Map<Integer, String> getYAxisGroupDecimalPatternMap() {

    return yAxisGroupDecimalPatternMap;
  }

  public void putYAxisGroupDecimalPatternMap(int yIndex, String yAxisDecimalPattern) {

    yAxisGroupDecimalPatternMap.put(yIndex, yAxisDecimalPattern);
  }

  public boolean isXAxisLogarithmicDecadeOnly() {
    return xAxisLogarithmicDecadeOnly;
  }

  /**
   * Set the decade only support for logarithmic Y-Axis
   *
   * @param xAxisLogarithmicDecadeOnly
   */
  public AxesChartStyler setXAxisLogarithmicDecadeOnly(boolean xAxisLogarithmicDecadeOnly) {
    this.xAxisLogarithmicDecadeOnly = xAxisLogarithmicDecadeOnly;
    return this;
  }

  public boolean isYAxisLogarithmicDecadeOnly() {
    return yAxisLogarithmicDecadeOnly;
  }

  /**
   * Set the decade only support for logarithmic Y-Axis
   *
   * @param yAxisLogarithmicDecadeOnly
   */
  public AxesChartStyler setYAxisLogarithmicDecadeOnly(boolean yAxisLogarithmicDecadeOnly) {
    this.yAxisLogarithmicDecadeOnly = yAxisLogarithmicDecadeOnly;
    return this;
  }

  public Function<Double, String> getXAxisTickLabelsFormattingFunction() {

    return xAxisTickLabelsFormattingFunction;
  }

  /**
   * Sets a custom formatting function for X-axis tick labels. The function receives the raw tick
   * value as a {@code Double} and returns the label string to display.
   *
   * @param xAxisTickLabelsFormattingFunction the formatting function; pass {@code null} to remove
   */
  public AxesChartStyler setXAxisTickLabelsFormattingFunction(
      Function<Double, String> xAxisTickLabelsFormattingFunction) {

    this.xAxisTickLabelsFormattingFunction = xAxisTickLabelsFormattingFunction;
    return this;
  }

  /**
   * @deprecated Use {@link #getXAxisTickLabelsFormattingFunction()} instead.
   */
  @Deprecated
  public Function<Double, String> getxAxisTickLabelsFormattingFunction() {
    return getXAxisTickLabelsFormattingFunction();
  }

  /**
   * @deprecated Use {@link #setXAxisTickLabelsFormattingFunction(Function)} instead.
   */
  @Deprecated
  public AxesChartStyler setxAxisTickLabelsFormattingFunction(
      Function<Double, String> xAxisTickLabelsFormattingFunction) {
    return setXAxisTickLabelsFormattingFunction(xAxisTickLabelsFormattingFunction);
  }

  public Function<Double, String> getYAxisTickLabelsFormattingFunction() {

    return yAxisTickLabelsFormattingFunction;
  }

  /**
   * Sets a custom formatting function for Y-axis tick labels. The function receives the raw tick
   * value as a {@code Double} and returns the label string to display.
   *
   * @param yAxisTickLabelsFormattingFunction the formatting function; pass {@code null} to remove
   */
  public AxesChartStyler setYAxisTickLabelsFormattingFunction(
      Function<Double, String> yAxisTickLabelsFormattingFunction) {

    this.yAxisTickLabelsFormattingFunction = yAxisTickLabelsFormattingFunction;
    return this;
  }

  /**
   * @deprecated Use {@link #getYAxisTickLabelsFormattingFunction()} instead.
   */
  @Deprecated
  public Function<Double, String> getyAxisTickLabelsFormattingFunction() {
    return getYAxisTickLabelsFormattingFunction();
  }

  /**
   * @deprecated Use {@link #setYAxisTickLabelsFormattingFunction(Function)} instead.
   */
  @Deprecated
  public AxesChartStyler setyAxisTickLabelsFormattingFunction(
      Function<Double, String> yAxisTickLabelsFormattingFunction) {
    return setYAxisTickLabelsFormattingFunction(yAxisTickLabelsFormattingFunction);
  }

  // TickLabels and MarksColor colors for xAxis, yAxis, yAxisGroup ////////////////////////////////

  public Color getXAxisTickLabelsColor() {

    if (xAxisTickLabelsColor == null) {
      return axisTickLabelsColor;
    }
    return xAxisTickLabelsColor;
  }

  public AxesChartStyler setXAxisTickLabelsColor(Color xAxisTickLabelsColor) {

    this.xAxisTickLabelsColor = xAxisTickLabelsColor;
    return this;
  }

  public Color getYAxisTickLabelsColor() {

    if (yAxisTickLabelsColor == null) {
      return axisTickLabelsColor;
    }
    return yAxisTickLabelsColor;
  }

  public AxesChartStyler setYAxisTickLabelsColor(Color yAxisTickLabelsColor) {

    this.yAxisTickLabelsColor = yAxisTickLabelsColor;
    return this;
  }

  public Color getXAxisTickMarksColor() {

    if (xAxisTickMarksColor == null) {
      return axisTickMarksColor;
    }
    return xAxisTickMarksColor;
  }

  public AxesChartStyler setXAxisTickMarksColor(Color xAxisTickMarksColor) {

    this.xAxisTickMarksColor = xAxisTickMarksColor;
    return this;
  }

  public Color getYAxisTickMarksColor() {

    if (yAxisTickMarksColor == null) {
      return axisTickMarksColor;
    }
    return yAxisTickMarksColor;
  }

  public AxesChartStyler setYAxisTickMarksColor(Color yAxisTickMarksColor) {

    this.yAxisTickMarksColor = yAxisTickMarksColor;
    return this;
  }

  public Color getYAxisGroupTickLabelsColorMap(int yAxisGroup) {

    Color color = yAxisGroupTickLabelsColorMap.get(yAxisGroup);
    if (color == null) {
      color = getYAxisTickLabelsColor();
    }
    return color;
  }

  public AxesChartStyler setYAxisGroupTickLabelsColorMap(
      int yAxisGroup, Color yAxisTickLabelsColor) {

    yAxisGroupTickLabelsColorMap.put(yAxisGroup, yAxisTickLabelsColor);
    return this;
  }

  public Color getYAxisGroupTickMarksColorMap(int yAxisGroup) {

    Color color = yAxisGroupTickMarksColorMap.get(yAxisGroup);
    if (color == null) {
      color = getYAxisTickMarksColor();
    }
    return color;
  }

  public AxesChartStyler setYAxisGroupTickMarksColorMap(int yAxisGroup, Color yAxisTickMarksColor) {

    yAxisGroupTickMarksColorMap.put(yAxisGroup, yAxisTickMarksColor);
    return this;
  }

  // Merged Y-Axes API ///////////////////////////////////////////////////////////

  /**
   * Merge multiple Y-axis groups onto a single shared visual axis line per side. All specified
   * logical group indices will share the axis line of the lowest-numbered index in the set.
   *
   * <p>Example: {@code styler.mergeYAxisGroups(0, 1)} causes group 1 to share group 0's axis line.
   * Group 0 acts as master (drives gridline positions); group 1 is a slave (translates master tick
   * pixels into its own value labels).
   *
   * <p>This is opt-in: charts that do not call this method behave exactly as before.
   *
   * @param groupIndices two or more logical Y-axis group indices to merge
   */
  public AxesChartStyler mergeYAxisGroups(int... groupIndices) {
    if (groupIndices == null || groupIndices.length < 2) {
      throw new IllegalArgumentException("mergeYAxisGroups requires at least 2 group indices");
    }
    int visualGroupId = Arrays.stream(groupIndices).min().getAsInt();
    for (int idx : groupIndices) {
      yAxisGroupMergeMap.put(idx, visualGroupId);
    }
    return this;
  }

  /**
   * Returns the visual group ID for a logical Y-axis group. If the group is not part of a merge,
   * the visual group ID equals the logical group index (identity).
   *
   * @param logicalGroup the logical Y-axis group index
   * @return visual group ID (= lowest index in the merged set, or logicalGroup if not merged)
   */
  public int getYAxisVisualGroup(int logicalGroup) {
    return yAxisGroupMergeMap.getOrDefault(logicalGroup, logicalGroup);
  }

  /**
   * Returns {@code true} when the given logical group is part of a multi-axis merge and is not the
   * master (i.e. it is not the lowest-index in its merge set).
   *
   * @param logicalGroup the logical Y-axis group index to test
   */
  public boolean isYAxisGroupSlave(int logicalGroup) {
    Integer visualId = yAxisGroupMergeMap.get(logicalGroup);
    return visualId != null && visualId != logicalGroup;
  }

  /** Returns an unmodifiable view of the merge map (logical group index → visual group ID). */
  public Map<Integer, Integer> getYAxisGroupMergeMap() {
    return Collections.unmodifiableMap(yAxisGroupMergeMap);
  }

  /**
   * When {@code true}, slave Y-axis tick labels are rendered stacked below the master's labels on
   * the shared axis column instead of appearing as a separate axis column. Colors are controlled by
   * {@link AxesChartStyler#setYAxisGroupTickLabelsColorMap}. Default: {@code false}.
   */
  public AxesChartStyler setMergedAxisColocateSlaveLabels(boolean val) {
    this.mergedAxisColocateSlaveLabels = val;
    return this;
  }

  public boolean isMergedAxisColocateSlaveLabels() {
    return mergedAxisColocateSlaveLabels;
  }

  /**
   * Sets the vertical gap in pixels between a master tick label and the slave label rendered below
   * it when colocate mode is active ({@link #setMergedAxisColocateSlaveLabels(boolean)}). Increase
   * this value when slave labels overlap with adjacent master labels. Default: {@code 6.0}.
   *
   * @param gap gap in pixels; must be &gt;= 0
   */
  public AxesChartStyler setMergedAxisColocatedSlaveLabelsGap(double gap) {
    if (gap < 0) throw new IllegalArgumentException("Gap must be >= 0");
    this.mergedAxisColocatedSlaveLabelsGap = gap;
    return this;
  }

  public double getMergedAxisColocatedSlaveLabelsGap() {
    return mergedAxisColocatedSlaveLabelsGap;
  }

  public TextAlignment getXAxisLabelAlignment() {

    return xAxisLabelAlignment;
  }

  public AxesChartStyler setXAxisLabelAlignment(TextAlignment xAxisLabelAlignment) {

    this.xAxisLabelAlignment = xAxisLabelAlignment;
    return this;
  }

  public TextAlignment getXAxisLabelAlignmentVertical() {

    return xAxisLabelAlignmentVertical;
  }

  public AxesChartStyler setXAxisLabelAlignmentVertical(TextAlignment xAxisLabelAlignmentVertical) {

    this.xAxisLabelAlignmentVertical = xAxisLabelAlignmentVertical;
    return this;
  }

  public TextAlignment getYAxisLabelAlignment() {

    return yAxisLabelAlignment;
  }

  public AxesChartStyler setYAxisLabelAlignment(TextAlignment yAxisLabelAlignment) {

    this.yAxisLabelAlignment = yAxisLabelAlignment;
    return this;
  }

  public enum TextAlignment {
    Left,
    Centre,
    Right
  }

  public int getXAxisLabelRotation() {

    return xAxisLabelRotation;
  }

  public AxesChartStyler setXAxisLabelRotation(int xAxisLabelRotation) {

    this.xAxisLabelRotation = xAxisLabelRotation;
    return this;
  }
}
