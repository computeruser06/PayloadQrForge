package com.payloadqrforge;

public interface QrMatrixProvider {
    boolean[][] generateMatrix(String payload);
}
