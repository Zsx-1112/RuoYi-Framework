package com.ruoyi.aiedu.exception;

import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.exception.auth.NotPermissionException;
import com.ruoyi.common.core.exception.auth.NotRoleException;
import com.ruoyi.common.core.web.domain.AjaxResult;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * AI 教育模块异常处理器。
 *
 * <p>通过 {@link Order} 声明比 {@code ruoyi-common-security} 的 {@code GlobalExceptionHandler}
 * 更高的优先级，避免本模块的业务错误码被通用处理器覆盖为 500。
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "com.ruoyi.aiedu.controller")
public class AiEduExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(AiEduExceptionHandler.class);

    @ExceptionHandler(ServiceException.class)
    public AjaxResult handleServiceException(ServiceException e, HttpServletRequest request) {
        // 业务异常是可预期的用户输入/状态问题，不应以 error 级别污染日志
        log.warn("业务异常: {} - {}", request.getRequestURI(), e.getMessage());
        Integer code = e.getCode();
        return code != null ? AjaxResult.error(code, e.getMessage()) : AjaxResult.error(e.getMessage());
    }

    /**
     * 权限码校验失败返回 403，避免被通用 RuntimeException 处理器吞成 500。
     *
     * <p>同时把 HTTP 状态码置为 403，便于网关、监控和第三方调用方按协议识别越权，
     * 响应体仍保留 {@code code=403} 供现有前端读取提示语。</p>
     */
    @ExceptionHandler(NotPermissionException.class)
    public ResponseEntity<AjaxResult> handleNotPermission(NotPermissionException e, HttpServletRequest request) {
        log.warn("权限码校验失败: {} - {}", request.getRequestURI(), e.getMessage());
        return forbidden();
    }

    /**
     * 角色校验失败返回 403。
     */
    @ExceptionHandler(NotRoleException.class)
    public ResponseEntity<AjaxResult> handleNotRole(NotRoleException e, HttpServletRequest request) {
        log.warn("角色校验失败: {} - {}", request.getRequestURI(), e.getMessage());
        return forbidden();
    }

    private ResponseEntity<AjaxResult> forbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(AjaxResult.error(HttpStatus.FORBIDDEN.value(), "没有访问权限，请联系管理员授权"));
    }

    @ExceptionHandler(MissingPathVariableException.class)
    public AjaxResult handleMissingPathVariable(MissingPathVariableException e, HttpServletRequest request) {
        log.error("缺少路径变量: {} - {}", request.getRequestURI(), e.getMessage());
        return AjaxResult.error(AiEduErrorCode.BAD_REQUEST.getCode(),
                String.format("请求路径中缺少必需的路径变量[%s]", e.getVariableName()));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public AjaxResult handleMethodArgumentTypeMismatch(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        log.error("参数类型不匹配: {} - {}", request.getRequestURI(), e.getMessage());
        return AjaxResult.error(AiEduErrorCode.BAD_REQUEST.getCode(),
                String.format("参数[%s]类型不匹配", e.getName()));
    }

    @ExceptionHandler(BindException.class)
    public AjaxResult handleBindException(BindException e) {
        return AjaxResult.error(AiEduErrorCode.BAD_REQUEST.getCode(), firstMessage(e));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public AjaxResult handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        return AjaxResult.error(AiEduErrorCode.BAD_REQUEST.getCode(), firstMessage(e.getBindingResult()));
    }

    /**
     * 提取校验错误的首条可读信息，兼容对象级校验（无字段错误）与字段级校验。
     *
     * @param e 绑定异常
     * @return 错误描述，无错误时返回默认提示
     */
    private String firstMessage(BindException e) {
        return firstMessage(e.getBindingResult());
    }

    /**
     * 提取校验错误的首条可读信息。
     *
     * @param result 校验结果
     * @return 错误描述，无错误时返回默认提示
     */
    private String firstMessage(org.springframework.validation.BindingResult result) {
        if (result == null) {
            return AiEduErrorCode.BAD_REQUEST.getMessage();
        }
        FieldError fieldError = result.getFieldError();
        if (fieldError != null && fieldError.getDefaultMessage() != null) {
            return fieldError.getDefaultMessage();
        }
        if (result.getAllErrors().isEmpty()) {
            return AiEduErrorCode.BAD_REQUEST.getMessage();
        }
        return result.getAllErrors().get(0).getDefaultMessage();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public AjaxResult handleIllegalArgument(IllegalArgumentException e) {
        return AjaxResult.error(AiEduErrorCode.BAD_REQUEST.getCode(), e.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public AjaxResult handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        log.error("运行时异常: {} - {}", request.getRequestURI(), e.getMessage(), e);
        return AjaxResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统繁忙，请稍后重试");
    }

    @ExceptionHandler(Exception.class)
    public AjaxResult handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常: {} - {}", request.getRequestURI(), e.getMessage(), e);
        return AjaxResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统繁忙，请稍后重试");
    }
}
