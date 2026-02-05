package nhom2.TranHuuKhang.controllers;

import nhom2.TranHuuKhang.entities.UserRole;
import nhom2.TranHuuKhang.services.UserRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller để test MongoDB và quản lý UserRole.
 */
@Controller
@RequestMapping("/test-mongo")
@RequiredArgsConstructor
public class TestMongoController {

    private final UserRoleService userRoleService;

    /**
     * Trang chủ test MongoDB - hiển thị tất cả UserRole.
     */
    @GetMapping
    public String testMongoHome(Model model) {
        List<UserRole> allUserRoles = userRoleService.getAllUserRoles();
        model.addAttribute("userRoles", allUserRoles);
        return "test-mongo/index";
    }

    /**
     * Form để gán role cho user.
     */
    @GetMapping("/assign-role")
    public String assignRoleForm(Model model) {
        model.addAttribute("username", "");
        model.addAttribute("roleName", "");
        return "test-mongo/assign-role";
    }

    /**
     * Xử lý gán role cho user.
     */
    @PostMapping("/assign-role")
    public String assignRole(@RequestParam String username,
                            @RequestParam String roleName,
                            Model model) {
        model.addAttribute("username", username);
        model.addAttribute("roleName", roleName);
        
        UserRole userRole = userRoleService.assignRoleToUser(username, roleName);
        if (userRole != null) {
            model.addAttribute("success", "Đã gán role " + roleName + " cho user " + username + " thành công!");
        } else {
            model.addAttribute("error", "Không thể gán role. Kiểm tra lại username và roleName.");
        }
        return "test-mongo/assign-role";
    }

    /**
     * Xóa role khỏi user.
     */
    @PostMapping("/remove-role")
    public String removeRole(@RequestParam String username,
                            @RequestParam String roleName,
                            Model model) {
        boolean success = userRoleService.removeRoleFromUser(username, roleName);
        if (success) {
            model.addAttribute("success", "Đã xóa role " + roleName + " khỏi user " + username + " thành công!");
        } else {
            model.addAttribute("error", "Không thể xóa role. Kiểm tra lại username và roleName.");
        }
        return testMongoHome(model);
    }

    /**
     * Xem tất cả roles của một user.
     */
    @GetMapping("/user/{username}")
    public String getUserRoles(@PathVariable String username, Model model) {
        List<UserRole> userRoles = userRoleService.getUserRoles(username);
        model.addAttribute("username", username);
        model.addAttribute("userRoles", userRoles);
        return "test-mongo/user-roles";
    }

    /**
     * Xem tất cả users có một role.
     */
    @GetMapping("/role/{roleName}")
    public String getRoleUsers(@PathVariable String roleName, Model model) {
        List<UserRole> roleUsers = userRoleService.getRoleUsers(roleName);
        model.addAttribute("roleName", roleName);
        model.addAttribute("roleUsers", roleUsers);
        return "test-mongo/role-users";
    }

    /**
     * API endpoint để test (trả về JSON).
     */
    @GetMapping("/api/all")
    @ResponseBody
    public List<UserRole> getAllUserRolesApi() {
        return userRoleService.getAllUserRoles();
    }

    /**
     * API endpoint để kiểm tra user có role hay không.
     */
    @GetMapping("/api/check")
    @ResponseBody
    public boolean checkUserRole(@RequestParam String username, @RequestParam String roleName) {
        return userRoleService.hasRole(username, roleName);
    }
}
