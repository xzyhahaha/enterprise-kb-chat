package com.xzy.kb.exception;

import com.xzy.kb.common.ResultVO;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * 统一异常处理器，保证接口失败时仍返回 ResultVO。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ResultVO<Void> handleBusinessException(BusinessException ex) {
        return ResultVO.fail(400, ex.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResultVO<Void> handleMaxUploadSizeExceededException() {
        return ResultVO.fail(400, "上传文件过大");
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
    public ResultVO<Void> handleBadRequest(Exception ex) {
        return ResultVO.fail(400, "请求参数不正确：" + ex.getMessage());
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResultVO<Void> handleNoResourceFoundException() {
        return ResultVO.fail(404, "资源不存在");
    }

    @ExceptionHandler(Exception.class)
    public ResultVO<Void> handleException(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResultVO.fail(500, "系统异常，请查看服务端日志");
    }
}
