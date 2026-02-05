package nhom2.TranHuuKhang.controllers;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Controller để xử lý các lỗi HTTP (404, 403, 500, ...).
 * ErrorMvcAutoConfiguration đã được exclude trong Application.java và application.properties
 * để tránh conflict với BasicErrorController.
 */
@Controller
public class ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        
        if (status != null) {
            Integer statusCode = Integer.valueOf(status.toString());
            
            if (statusCode == HttpStatus.NOT_FOUND.value()) {
                // 404 - Page Not Found
                return "errors/404";
            } else if (statusCode == HttpStatus.FORBIDDEN.value()) {
                // 403 - Access Denied
                return "errors/403";
            } else if (statusCode == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
                // 500 - Internal Server Error
                return "errors/500";
            }
        }
        
        // Default error page
        return "errors/500";
    }
}
