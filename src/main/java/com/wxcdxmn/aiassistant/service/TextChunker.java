package com.wxcdxmn.aiassistant.service;

import java.util.ArrayList;
import java.util.List;

/**
 * 简易文本切片器：按固定窗口切分长文档，片段之间保留重叠，避免语义被截断。
 */
public final class TextChunker {

    private static final int CHUNK_SIZE = 400;
    private static final int OVERLAP = 50;

    private TextChunker() {
    }

    public static List<String> chunk(String text) {
        String cleaned = text == null ? "" : text.replace("\r\n", "\n").trim();
        if (cleaned.isEmpty()) {
            return List.of();
        }

        List<String> chunks = new ArrayList<>();
        int step = CHUNK_SIZE - OVERLAP;
        for (int start = 0; start < cleaned.length(); start += step) {
            int end = Math.min(start + CHUNK_SIZE, cleaned.length());
            chunks.add(cleaned.substring(start, end));
            if (end == cleaned.length()) {
                break;
            }
        }
        return chunks;
    }
}
