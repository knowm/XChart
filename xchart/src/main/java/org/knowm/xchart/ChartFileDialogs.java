package org.knowm.xchart;

import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.filechooser.FileFilter;
import org.knowm.xchart.BitmapEncoder.BitmapFormat;
import org.knowm.xchart.VectorGraphicsEncoder.VectorGraphicsFormat;
import org.knowm.xchart.internal.chartpart.Chart;

/** Handles the Save As and Export dialogs for a chart. */
final class ChartFileDialogs {

  private final Component parent;
  private final Chart<?, ?> chart;

  ChartFileDialogs(Component parent, Chart<?, ?> chart) {
    this.parent = parent;
    this.chart = chart;
  }

  void showSaveAsDialog() {

    UIManager.put("FileChooser.saveButtonText", "Save");
    UIManager.put("FileChooser.fileNameLabelText", "File Name:");
    JFileChooser fileChooser = new OverwriteConfirmingFileChooser();
    FileFilter pngFileFilter = new SuffixSaveFilter("png"); // default
    fileChooser.addChoosableFileFilter(pngFileFilter);
    fileChooser.addChoosableFileFilter(new SuffixSaveFilter("jpg"));
    fileChooser.addChoosableFileFilter(new SuffixSaveFilter("bmp"));
    fileChooser.addChoosableFileFilter(new SuffixSaveFilter("gif"));

    // VectorGraphics2D is optional, so if it's on the classpath, allow saving charts as vector
    // graphic
    try {
      Class.forName("de.erichseifert.vectorgraphics2d.VectorGraphics2D");
      // it exists on the classpath
      fileChooser.addChoosableFileFilter(new SuffixSaveFilter("svg"));
      fileChooser.addChoosableFileFilter(new SuffixSaveFilter("eps"));
    } catch (ClassNotFoundException e) {
      // it does not exist on the classpath
    }
    try {
      Class.forName("de.rototor.pdfbox.graphics2d.PdfBoxGraphics2D");
      // it exists on the classpath
      fileChooser.addChoosableFileFilter(new SuffixSaveFilter("pdf"));
    } catch (ClassNotFoundException e) {
      // it does not exist on the classpath
    }

    fileChooser.setAcceptAllFileFilterUsed(false);

    fileChooser.setFileFilter(pngFileFilter);

    if (fileChooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {

      if (fileChooser.getSelectedFile() != null) {
        try {
          // The extension is already applied here, matching the path the overwrite check used.
          String path =
              resolveSaveTarget(fileChooser.getSelectedFile(), fileChooser.getFileFilter())
                  .getCanonicalPath();
          switch (suffixOf(fileChooser.getFileFilter())) {
            case "jpg":
              BitmapEncoder.saveJPGWithQuality(chart, path, 1.0f);
              break;
            case "bmp":
              BitmapEncoder.saveBitmap(chart, path, BitmapFormat.BMP);
              break;
            case "gif":
              BitmapEncoder.saveBitmap(chart, path, BitmapFormat.GIF);
              break;
            case "svg":
              VectorGraphicsEncoder.saveVectorGraphic(chart, path, VectorGraphicsFormat.SVG);
              break;
            case "eps":
              VectorGraphicsEncoder.saveVectorGraphic(chart, path, VectorGraphicsFormat.EPS);
              break;
            case "pdf":
              VectorGraphicsEncoder.saveVectorGraphic(chart, path, VectorGraphicsFormat.PDF);
              break;
            case "png":
            default:
              BitmapEncoder.saveBitmap(chart, path, BitmapFormat.PNG);
              break;
          }
        } catch (IOException e) {
          e.printStackTrace();
        }
      }
    }
  }

  void showExportAsDialog() {

    UIManager.put("FileChooser.saveButtonText", "Export");
    UIManager.put("FileChooser.fileNameLabelText", "Export To:");
    UIManager.put("FileChooser.fileNameLabelMnemonic", "Export To:");
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setCurrentDirectory(new File(System.getProperty("user.home")));
    disableLabel(fileChooser.getComponents());
    disableTextField(fileChooser.getComponents());
    fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
    fileChooser.setFileFilter(
        new FileFilter() {

          @Override
          public boolean accept(File f) {

            return f.isDirectory();
          }

          @Override
          public String getDescription() {

            return "Any Directory";
          }
        });
    fileChooser.setAcceptAllFileFilterUsed(false);
    fileChooser.setDialogTitle("Export");

    if (fileChooser.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {

      File theFileToSave = null;
      if (fileChooser.getSelectedFile() != null) {
        if (fileChooser.getSelectedFile().exists()) {
          theFileToSave = fileChooser.getSelectedFile();
        } else {
          theFileToSave = new File(fileChooser.getSelectedFile().getParent());
        }
      }

      try {
        CSVExporter.writeCSVColumns(
            (XYChart) chart, theFileToSave.getCanonicalPath() + File.separatorChar);
      } catch (IOException e) {
        e.printStackTrace();
      }
    }
  }

  private void disableTextField(Component[] comp) {
    for (Component component : comp) {
      //            System.out.println(component.toString());
      if (component instanceof JPanel) {
        disableTextField(((JPanel) component).getComponents());
      } else if (component instanceof JTextField) {
        component.setVisible(false);
        return;
      }
    }
  }

  private void disableLabel(Component[] comp) {
    for (Component component : comp) {
      //      System.out.println(comp[x].toString());
      if (component instanceof JPanel) {
        disableLabel(((JPanel) component).getComponents());
      } else if (component instanceof JLabel) {
        //        System.out.println(comp[x].toString());
        component.setVisible(false);
        return;
      }
    }
  }

  /**
   * Returns the file extension implied by the given save-dialog file filter, without the leading
   * dot. Falls back to {@code "png"} for a null or unrecognized filter, matching both the dialog's
   * default filter and the encoder used when no filter is set.
   */
  static String suffixOf(FileFilter fileFilter) {

    if (fileFilter instanceof SuffixSaveFilter) {
      return ((SuffixSaveFilter) fileFilter).getSuffix().toLowerCase(Locale.ROOT);
    }
    return "png";
  }

  /**
   * Resolves the file that the Save As dialog will actually write, applying the extension implied
   * by the selected filter exactly as the encoder would.
   *
   * <p>The selected file is frequently extension-less, since the user just types "chart" and picks
   * a format from the filter drop-down. An overwrite check therefore has to be made against this
   * resolved path rather than against the raw selection, or the most common case would still
   * clobber silently. The extension is applied by the very same {@code addFileExtension} method the
   * matching encoder calls, so the checked path and the written path cannot drift apart.
   */
  static File resolveSaveTarget(File selectedFile, FileFilter fileFilter) {

    String path = selectedFile.getPath();
    switch (suffixOf(fileFilter)) {
      case "jpg":
        return new File(BitmapEncoder.addFileExtension(path, BitmapFormat.JPG));
      case "bmp":
        return new File(BitmapEncoder.addFileExtension(path, BitmapFormat.BMP));
      case "gif":
        return new File(BitmapEncoder.addFileExtension(path, BitmapFormat.GIF));
      case "svg":
        return new File(VectorGraphicsEncoder.addFileExtension(path, VectorGraphicsFormat.SVG));
      case "eps":
        return new File(VectorGraphicsEncoder.addFileExtension(path, VectorGraphicsFormat.EPS));
      case "pdf":
        return new File(VectorGraphicsEncoder.addFileExtension(path, VectorGraphicsFormat.PDF));
      case "png":
      default:
        return new File(BitmapEncoder.addFileExtension(path, BitmapFormat.PNG));
    }
  }

  /**
   * A JFileChooser that asks before replacing an existing file. Swing has no built-in overwrite
   * confirmation, so overriding {@code approveSelection} is the standard way to add one; declining
   * leaves the dialog open so the user can pick a different name.
   */
  private static class OverwriteConfirmingFileChooser extends JFileChooser {

    @Override
    public void approveSelection() {

      File selectedFile = getSelectedFile();
      if (getDialogType() == SAVE_DIALOG && selectedFile != null) {
        File target = resolveSaveTarget(selectedFile, getFileFilter());
        if (target.exists()) {
          int answer =
              JOptionPane.showConfirmDialog(
                  this,
                  target.getName() + " already exists.\nDo you want to replace it?",
                  "Confirm Save As",
                  JOptionPane.YES_NO_OPTION,
                  JOptionPane.WARNING_MESSAGE);
          if (answer != JOptionPane.YES_OPTION) {
            return;
          }
        }
      }
      super.approveSelection();
    }
  }

  /**
   * File filter based on the suffix of a file. This file filter accepts all files that end with
   * .suffix or the capitalized suffix.
   */
  // Package-private so tests can build the same filters the dialog installs.
  static class SuffixSaveFilter extends FileFilter {

    private final String suffix;

    /**
     * @param suffix This file filter accepts all files that end with .suffix or the capitalized
     *     suffix.
     */
    public SuffixSaveFilter(String suffix) {

      this.suffix = suffix;
    }

    public String getSuffix() {

      return suffix;
    }

    @Override
    public boolean accept(File f) {

      if (f.isDirectory()) {
        return true;
      }

      String s = f.getName();

      return s.endsWith("." + suffix) || s.endsWith("." + suffix.toUpperCase());
    }

    @Override
    public String getDescription() {

      return "*." + suffix + ",*." + suffix.toUpperCase();
    }
  }
}
