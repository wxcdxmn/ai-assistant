package com.wxcdxmn.aiassistant.model;

import java.util.List;

/**
 * 知识库问答结果：模型回答 + 命中的参考片段
 */
public record AskResult(String answer, List<Source> sources) {

    public record Source(String snippet, double score) {
    }
}
