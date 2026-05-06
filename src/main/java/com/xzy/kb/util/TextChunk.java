package com.xzy.kb.util;

/**
 * 切分后的文本片段，token 数是近似值，用于第一版控制 chunk 大小。
 */
public record TextChunk(int index, String content, int tokenCount) {
}
