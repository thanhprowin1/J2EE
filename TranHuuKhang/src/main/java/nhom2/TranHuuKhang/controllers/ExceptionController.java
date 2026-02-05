package nhom2.TranHuuKhang.controllers;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Controller để xử lý các exception trong toàn bộ ứng dụng.
 * Sử dụng @ControllerAdvice để áp dụng cho tất cả các controller.
 */
@ControllerAdvice
@Slf4j
public class ExceptionController {

    /**
     * Xử lý tất cả các exception không được xử lý cụ thể.
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleException(Exception ex, HttpServletRequest request, Model model) {
        log.error("Unexpected error occurred: {}", ex.getMessage(), ex);
        
        model.addAttribute("error", "An unexpected error occurred");
        model.addAttribute("message", ex.getMessage());
        model.addAttribute("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("path", request.getRequestURI());
        
        return "errors/500";
    }

    /**
     * Xử lý NullPointerException.
     */
    @ExceptionHandler(NullPointerException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleNullPointerException(NullPointerException ex, HttpServletRequest request, Model model) {
        log.error("NullPointerException occurred: {}", ex.getMessage(), ex);
        
        model.addAttribute("error", "Null Pointer Exception");
        model.addAttribute("message", "A null value was encountered where it was not expected");
        model.addAttribute("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("path", request.getRequestURI());
        
        return "errors/500";
    }

    /**
     * Xử lý IllegalArgumentException.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request, Model model) {
        log.error("IllegalArgumentException occurred: {}", ex.getMessage(), ex);
        
        model.addAttribute("error", "Invalid Argument");
        model.addAttribute("message", ex.getMessage());
        model.addAttribute("status", HttpStatus.BAD_REQUEST.value());
        model.addAttribute("path", request.getRequestURI());
        
        return "errors/500";
    }

    /**
     * Xử lý RuntimeException.
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleRuntimeException(RuntimeException ex, HttpServletRequest request, Model model) {
        log.error("RuntimeException occurred: {}", ex.getMessage(), ex);
        
        model.addAttribute("error", "Runtime Error");
        model.addAttribute("message", ex.getMessage());
        model.addAttribute("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("path", request.getRequestURI());
        
        return "errors/500";
    }
}
