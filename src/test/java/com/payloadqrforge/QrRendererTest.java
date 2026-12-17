package com.payloadqrforge;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QrRendererTest {

    @Test
    void shouldRenderValidSvgWithViewBoxAndRects() {
        QrMatrixProvider provider = new DeterministicMatrixProvider();
        QrRenderer renderer = new QrRenderer();

        boolean[][] matrix = provider.generateMatrix("https://example.com");
        String svg = renderer.toSvg(matrix);

        assertTrue(svg.startsWith("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"));
        assertTrue(svg.contains("<svg "));
        assertTrue(svg.contains("viewBox=\"0 0 "));
        assertTrue(svg.contains("<rect "));
        assertTrue(svg.contains("</svg>"));
    }
}
