package org.knowm.xchart.internal.style;

import java.awt.*;
import java.util.function.Predicate;
import org.knowm.xchart.style.markers.Marker;

/**
 * Cycles through the different colors, markers, and strokes in a predetermined way
 *
 * <p>This is an internal class that should not be used be clients
 */
public class SeriesColorMarkerLineStyleCycler {

  /** a List holding the Colors */
  private final Color[] seriesColorList;

  /** a map holding the SeriesMarkers */
  private final Marker[] seriesMarkerList;

  /** a map holding the SeriesLineStyles */
  private final BasicStroke[] seriesLineStyleList;

  /** an internal counter */
  private int counter = 0;

  /** Constructor */
  public SeriesColorMarkerLineStyleCycler(
      Color[] seriesColorList, Marker[] seriesMarkerList, BasicStroke[] seriesLineStyleList) {

    this.seriesColorList = seriesColorList;
    this.seriesMarkerList = seriesMarkerList;
    this.seriesLineStyleList = seriesLineStyleList;
  }

  /**
   * Get the next ColorMarkerLineStyle
   *
   * @return the next ColorMarkerLineStyle
   */
  public SeriesColorMarkerLineStyle getNextSeriesColorMarkerLineStyle() {

    return getSeriesColorMarkerLineStyle(counter++);
  }

  /**
   * Get the next ColorMarkerLineStyle or, if it is in use, the first one after it that is not. If
   * every ColorMarkerLineStyle is in use, the next one is returned.
   *
   * @param isInUse tells whether a ColorMarkerLineStyle is already in use, e.g. by another series
   * @return the next ColorMarkerLineStyle that is not in use
   */
  public SeriesColorMarkerLineStyle getNextSeriesColorMarkerLineStyle(
      Predicate<SeriesColorMarkerLineStyle> isInUse) {

    int position = counter++;
    // the styles repeat after this many steps at the latest
    int cycleLength = seriesColorList.length * seriesMarkerList.length * seriesLineStyleList.length;
    for (int i = position; i < position + cycleLength; i++) {
      SeriesColorMarkerLineStyle seriesColorMarkerLineStyle = getSeriesColorMarkerLineStyle(i);
      if (!isInUse.test(seriesColorMarkerLineStyle)) {
        return seriesColorMarkerLineStyle;
      }
    }
    return getSeriesColorMarkerLineStyle(position);
  }

  /**
   * Get the ColorMarkerLineStyle at a position in the cycle
   *
   * @param position the number of ColorMarkerLineStyles before it in the cycle
   * @return the ColorMarkerLineStyle at that position
   */
  private SeriesColorMarkerLineStyle getSeriesColorMarkerLineStyle(int position) {

    // 1. Color - cycle through colors one by one
    Color seriesColor = seriesColorList[position % seriesColorList.length];

    // 2. BasicStroke - cycle through strokes one by one but only after a color cycle
    BasicStroke seriesLineStyle =
        seriesLineStyleList[position / seriesColorList.length % seriesLineStyleList.length];

    // 3. Marker - cycle through markers one by one
    Marker marker = seriesMarkerList[position % seriesMarkerList.length];

    return new SeriesColorMarkerLineStyle(seriesColor, marker, seriesLineStyle);
  }
}
