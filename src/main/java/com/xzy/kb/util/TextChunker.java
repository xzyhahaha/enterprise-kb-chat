package com.xzy.kb.util;

import java.util.ArrayList;
import java.util.List;
import org.springframework.util.StringUtils;

/**
 * 简单文本切分器。
 * 第一版不引入专用 tokenizer：中文按单字近似，英文和数字按连续词近似。
 */
public final class TextChunker {

    private TextChunker() {
    }

    public static List<TextChunk> split(String text, int chunkTokenSize, int overlapTokens) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }
        if (chunkTokenSize <= 0) {
            throw new IllegalArgumentException("chunkTokenSize must be positive");
        }

        List<String> tokens = tokenize(normalize(text));
        if (tokens.isEmpty()) {
            return List.of();
        }

        int safeOverlap = Math.max(0, Math.min(overlapTokens, chunkTokenSize - 1));
        int step = chunkTokenSize - safeOverlap;
        List<TextChunk> chunks = new ArrayList<>();

        for (int start = 0, index = 0; start < tokens.size(); start += step, index++) {
            int end = Math.min(start + chunkTokenSize, tokens.size());
            String content = rebuild(tokens.subList(start, end)).trim();
            if (StringUtils.hasText(content)) {
                chunks.add(new TextChunk(index, content, end - start));
            }
            if (end == tokens.size()) {
                break;
            }
        }
        return chunks;
    }

    private static String normalize(String text) {
        return text.replace("\r\n", "\n")
                .replace('\r', '\n')
                .replaceAll("[ \\t\\x0B\\f]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }

    private static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        StringBuilder ascii = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (Character.isWhitespace(ch)) {
                flushAsciiToken(tokens, ascii);
                if (ch == '\n') {
                    tokens.add("\n");
                }
                continue;
            }
            if (isCjk(ch)) {
                flushAsciiToken(tokens, ascii);
                tokens.add(String.valueOf(ch));
            } else if (Character.isLetterOrDigit(ch) || ch == '_' || ch == '-') {
                ascii.append(ch);
            } else {
                flushAsciiToken(tokens, ascii);
                tokens.add(String.valueOf(ch));
            }
        }
        flushAsciiToken(tokens, ascii);
        return tokens;
    }

    private static void flushAsciiToken(List<String> tokens, StringBuilder ascii) {
        if (!ascii.isEmpty()) {
            tokens.add(ascii.toString());
            ascii.setLength(0);
        }
    }

    private static boolean isCjk(char ch) {
        Character.UnicodeBlock block = Character.UnicodeBlock.of(ch);
        return Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS.equals(block)
                || Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A.equals(block)
                || Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS.equals(block)
                || Character.UnicodeBlock.HIRAGANA.equals(block)
                || Character.UnicodeBlock.KATAKANA.equals(block)
                || Character.UnicodeBlock.HANGUL_SYLLABLES.equals(block);
    }

    private static String rebuild(List<String> tokens) {
        StringBuilder builder = new StringBuilder();
        String previous = "";
        for (String token : tokens) {
            if ("\n".equals(token)) {
                builder.append('\n');
            } else if (needsSpace(previous, token)) {
                builder.append(' ').append(token);
            } else {
                builder.append(token);
            }
            previous = token;
        }
        return builder.toString();
    }

    private static boolean needsSpace(String previous, String current) {
        if (!StringUtils.hasText(previous) || "\n".equals(previous) || "\n".equals(current)) {
            return false;
        }
        return isAsciiWord(previous) && isAsciiWord(current);
    }

    private static boolean isAsciiWord(String value) {
        return value.chars().allMatch(ch -> Character.isLetterOrDigit(ch) || ch == '_' || ch == '-');
    }
}
