package com.wxcdxmn.aiassistant.model;

import java.util.List;

/**
 * 会话摘要结构化结果
 */
public record ChatSummary(
        String title,
        String summary,
        List<String> keywords
) {
}
