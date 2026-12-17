package com.payloadqrforge;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Harici bagimlilik olmadan calisan, payload icerigine gore deterministik
 * bir matris ve hizalama/bulma isaretleri ureten varsayilan saglayici.
 * Gercek kamera taramasi icin ZXing vb. bir kutuphane ile degistirilebilir.
 */
public class DeterministicMatrixProvider implements QrMatrixProvider {

    private static final int SIZE = 29;

    @Override
    public boolean[][] generateMatrix(String payload) {
        if (payload == null || payload.isEmpty()) {
            throw new IllegalArgumentException("Matris uretmek icin payload bos olamaz.");
        }

        boolean[][] matrix = new boolean[SIZE][SIZE];
        placeFinderPattern(matrix, 0, 0);
        placeFinderPattern(matrix, SIZE - 7, 0);
        placeFinderPattern(matrix, 0, SIZE - 7);

        byte[] digest = sha256(payload);
        int bitIndex = 0;

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (isReserved(r, c)) {
                    continue;
                }
                int currentByte = digest[(bitIndex / 8) % digest.length] & 0xFF;
                int bit = (currentByte >> (7 - (bitIndex % 8))) & 1;
                boolean patternXor = ((r + c) % 3 == 0);
                matrix[r][c] = (bit == 1) ^ patternXor;
                bitIndex++;
            }
        }
        return matrix;
    }

    private void placeFinderPattern(boolean[][] matrix, int topRow, int leftCol) {
        for (int r = -1; r <= 7; r++) {
            for (int c = -1; c <= 7; c++) {
                int rr = topRow + r;
                int cc = leftCol + c;
                if (rr < 0 || rr >= SIZE || cc < 0 || cc >= SIZE) {
                    continue;
                }
                boolean onOuter = (r == 0 || r == 6 || c == 0 || c == 6) && (r >= 0 && r <= 6 && c >= 0 && c <= 6);
                boolean onInner = (r >= 2 && r <= 4 && c >= 2 && c <= 4);
                matrix[rr][cc] = onOuter || onInner;
            }
        }
    }

    private boolean isReserved(int r, int c) {
        boolean topLeft = r <= 7 && c <= 7;
        boolean topRight = r <= 7 && c >= SIZE - 8;
        boolean bottomLeft = r >= SIZE - 8 && c <= 7;
        return topLeft || topRight || bottomLeft;
    }

    private byte[] sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return md.digest(text.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algoritmasi bulunamadi.", e);
        }
    }
}
