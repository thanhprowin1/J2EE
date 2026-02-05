package nhom2.TranHuuKhang.utils;

import nhom2.TranHuuKhang.services.OAuthService;
import nhom2.TranHuuKhang.services.UserService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
@RequiredArgsConstructor
@Slf4j
public class SecurityConfig {
    private final OAuthService oAuthService;
    private final UserService userService;
    private final UserDetailsService userDetailsService;
    private final ClientRegistrationRepository clientRegistrationRepository;

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(@NotNull HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/oauth2/**", "/login/oauth2/**", "/login", "/register")
                )
                .authorizeHttpRequests(auth -> auth
                        // Public resources - không cần authentication
                        .requestMatchers("/css/**", "/js/**", "/", "/oauth/**", "/oauth2/**", 
                                "/login/oauth2/**", "/login", "/register", "/error")
                        .permitAll()
                        
                        // ========== API ENDPOINTS AUTHORIZATION ==========
                        // Quy tắc: Chỉ những người dùng có vai trò "ADMIN" hoặc "USER" 
                        // mới được phép truy cập vào các API endpoint có đường dẫn bắt đầu là "/api/**"
                        // Dấu "**" được sử dụng làm đại diện cho bất kỳ phần tử nào trong đường dẫn của URL
                        
                        // Public API endpoints - không cần authentication (nếu có)
                        // .requestMatchers("/api/public/**").permitAll()
                        
                        // Admin-only API endpoints - chỉ ROLE_ADMIN mới truy cập được
                        // Lưu ý: ADMIN cũng có quyền truy cập vì ADMIN có cả ROLE_ADMIN và ROLE_USER
                        .requestMatchers("/api/admin/**", "/api/books/**", "/api/users/**")
                        .hasRole("ADMIN")
                        
                        // User and Admin API endpoints - cần đăng nhập (ROLE_USER hoặc ROLE_ADMIN)
                        .requestMatchers("/api/cart/**", "/api/books/list", "/api/books/search")
                        .hasAnyRole("USER", "ADMIN")
                        
                        // General API endpoints - TẤT CẢ các endpoint "/api/**" đều yêu cầu USER hoặc ADMIN
                        // Pattern "/api/**" sẽ match với bất kỳ đường dẫn nào bắt đầu bằng "/api/"
                        // Ví dụ: /api/test, /api/data/list, /api/anything/else đều được bảo vệ
                        // Lưu ý: Các API v1/books (GET) cho phép USER và ADMIN, 
                        // nhưng POST/PUT/DELETE sẽ được kiểm tra ở controller level hoặc method security
                        .requestMatchers("/api/**")
                        .hasAnyRole("USER", "ADMIN")
                        
                        // Test MongoDB API endpoints - chỉ ADMIN mới truy cập được
                        .requestMatchers("/test-mongo/api/**")
                        .hasRole("ADMIN")
                        
                        // Test MongoDB pages - chỉ ADMIN mới truy cập được
                        .requestMatchers("/test-mongo/**")
                        .hasRole("ADMIN")
                        
                        // ========== WEB ENDPOINTS AUTHORIZATION ==========
                        // Admin-only endpoints - chỉ ROLE_ADMIN mới truy cập được
                        .requestMatchers("/books/add", "/books/edit/**", "/books/delete")
                        .hasRole("ADMIN")
                        
                        // Authenticated endpoints - cần đăng nhập (ROLE_USER hoặc ROLE_ADMIN)
                        .requestMatchers("/books", "/books/search", "/books/addToCart/**", 
                                "/cart", "/cart/**")
                        .hasAnyRole("USER", "ADMIN")
                        
                        // Tất cả các request khác - cần đăng nhập
                        .anyRequest().authenticated()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login")
                        .deleteCookies("JSESSIONID")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .permitAll()
                )
                .formLogin(formLogin -> formLogin
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/")
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .oauth2Login(oauth2Login -> oauth2Login
                        .loginPage("/login")
                        // /oauth2/authorization/{registrationId} là endpoint bắt đầu flow
                        .authorizationEndpoint(authorization -> authorization
                                .baseUri("/oauth2/authorization")
                                .authorizationRequestResolver(
                                        new CustomOAuth2AuthorizationRequestResolver(clientRegistrationRepository)
                                )
                        )
                        // /login/oauth2/code/{registrationId} là redirect-uri callback từ Google
                        .redirectionEndpoint(redirection -> redirection
                                .baseUri("/login/oauth2/code/*")
                        )
                        // Log rõ nguyên nhân OAuth2 fail + tách param riêng cho UI
                        .failureHandler(oauth2FailureHandler())
                        .userInfoEndpoint(userInfoEndpoint -> userInfoEndpoint
                                .userService(oAuthService)
                        )
                        .successHandler((request, response, authentication) -> {
                            OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
                            // Google thường trả email, nhưng để an toàn fallback các field khác
                            Object emailObj = oauth2User.getAttributes().get("email");
                            String email = emailObj != null ? emailObj.toString() : null;
                            String username = email;
                            if (username == null || username.isBlank()) {
                                Object subObj = oauth2User.getAttributes().get("sub");
                                username = subObj != null ? subObj.toString() : null;
                            }
                            if (username == null || username.isBlank()) {
                                Object nameObj = oauth2User.getAttributes().get("name");
                                username = nameObj != null ? nameObj.toString() : "oauth2_user";
                            }
                            // Use email (ưu tiên) làm username cho OAuth users
                            userService.saveOauthUser(email != null ? email : username, username);
                            response.sendRedirect("/");
                        })
                        .permitAll()
                )
                .rememberMe(rememberMe -> rememberMe
                        .key("hutech")
                        .rememberMeCookieName("hutech")
                        .tokenValiditySeconds(24 * 60 * 60)
                        .userDetailsService(userDetailsService)
                )
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .accessDeniedPage("/403")
                )
                .sessionManagement(sessionManagement -> sessionManagement
                        .maximumSessions(1)
                        .expiredUrl("/login")
                )
                .httpBasic(httpBasic -> httpBasic
                        .realmName("hutech")
                )
                .build();
    }

    @Bean
    public AuthenticationFailureHandler oauth2FailureHandler() {
        return (request, response, exception) -> {
            // In ra đúng lỗi OAuth2 (redirect_uri_mismatch, invalid_client, access_denied, ...)
            log.error("OAuth2 login failed: {}", exception.getMessage(), exception);
            response.sendRedirect("/login?oauth2_error");
        };
    }
}
