package com.payloadqrforge;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class QrRenderer {

    private final int moduleSize;
    private final int quietZone;
    private final String darkColor;
    private final String lightColor;

    public QrRenderer() {
        this(10, 4, "#111827", "#FFFFFF");
    }

    public QrRenderer(int moduleSize, int quietZone, String darkColor, String lightColor) {
        if (moduleSize <= 0 || quietZone < 0) {
            throw new IllegalArgumentException("Modul boyutu pozitif, sessiz bolge negatif olmamalidir.");
        }
        this.moduleSize = moduleSize;
        this.quietZone = quietZone;
        this.darkColor = darkColor;
        this.lightColor = lightColor;
    }

    public String toAscii(boolean[][] matrix) {
        validateMatrix(matrix);
        StringBuilder sb = new StringBuilder();
        int totalRows = matrix.length + quietZone * 2;
        int totalCols = matrix[0].length + quietZone * 2;

        for (int r = 0; r < totalRows; r++) {
            for (int c = 0; c < totalCols; c++) {
                int mr = r - quietZone;
                int mc = c - quietZone;
                boolean dark = mr >= 0 && mr < matrix.length && mc >= 0 && mc < matrix[0].length && matrix[mr][mc];
                sb.append(dark ? "##" : "  ");
            }
            sb.append(System.lineSeparator());
        }
        return sb.toString();
    }

    public String toSvg(boolean[][] matrix) {
        validateMatrix(matrix);
        int rows = matrix.length;
        int cols = matrix[0].length;
        int totalUnitsW = cols + quietZone * 2;
        int totalUnitsH = rows + quietZone * 2;
        int viewBoxW = totalUnitsW * moduleSize;
        int viewBoxH = totalUnitsH * moduleSize;

        StringBuilder svg = new StringBuilder();
        svg.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        svg.append("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 ")
           .append(viewBoxW).append(" ").append(viewBoxH)
           .append("\" width=\"").append(viewBoxW)
           .append("\" height=\"").append(viewBoxH)
           .append("\" shape-rendering=\"crispEdges\">\n");

        svg.append("  <rect width=\"100%\" height=\"100%\" fill=\"")
           .append(lightColor).append("\"/>\n");

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (matrix[r][c]) {
                    int x = (c + quietZone) * moduleSize;
                    int y = (r + quietZone) * moduleSize;
                    svg.append("  <rect x=\"").append(x)
                       .append("\" y=\"").append(y)
                       .append("\" width=\"").append(moduleSize)
                       .append("\" height=\"").append(moduleSize)
                       .append("\" fill=\"").append(darkColor).append("\"/>\n");
                }
            }
        }

        svg.append("</svg>\n");
        return svg.toString();
    }

    public Path writeSvgToFile(boolean[][] matrix, Path outputPath) throws IOException {
        String svgContent = toSvg(matrix);
        if (outputPath.getParent() != null) {
            Files.createDirectories(outputPath.getParent());
        }
        return Files.writeString(outputPath, svgContent, StandardCharsets.UTF_8);
    }

    private void validateMatrix(boolean[][] matrix) {
        if (matrix == null || matrix.length == 0 || matrix[0].length == 0) {
            throw new IllegalArgumentException("Gecersiz matris.");
        }
    }
}
