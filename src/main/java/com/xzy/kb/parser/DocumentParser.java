package com.xzy.kb.parser;

import java.io.IOException;
import java.nio.file.Path;

/**
 * 文档解析器抽象接口，不同文件格式各自实现。
 */
public interface DocumentParser {

    /**
     * 判断当前解析器是否支持该文件名。
     */
    boolean supports(String fileName);

    /**
     * 从文件中抽取纯文本。
     */
    String parse(Path path) throws IOException;
}
