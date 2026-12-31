package org.knowm.xchart.internal.style;

import java.awt.*;
import java.util.Objects;
import org.knowm.xchart.style.markers.Marker;

/** A DTO to hold the Series' Color, Marker, and LineStyle */
public final class SeriesColorMarkerLineStyle {

  private final Color color;
  private final Marker marker;
  private final BasicStroke stroke;

  /**
   * Constructor
   *
   * @param color
   * @param marker
   * @param stroke
   */
  public SeriesColorMarkerLineStyle(Color color, Marker marker, BasicStroke stroke) {

    this.color = color;
    this.marker = marker;
    this.stroke = stroke;
  }

  public Color getColor() {

    return color;
  }

  public Marker getMarker() {

    return marker;
  }

  public BasicStroke getStroke() {

    return stroke;
  }

  @Override
  public boolean equals(Object o) {

    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SeriesColorMarkerLineStyle that = (SeriesColorMarkerLineStyle) o;
    return Objects.equals(color, that.color)
        && Objects.equals(marker, that.marker)
        && Objects.equals(stroke, that.stroke);
  }

  @Override
  public int hashCode() {

    return Objects.hash(color, marker, stroke);
  }
}
