package filter;

import entity.User;
import enums.RoleEnum;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebFilter(urlPatterns = {"/panel/*", "/app/*"})
public class SessionFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        HttpSession session = request.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        String root = request.getContextPath();
        if (user == null) {
            response.sendRedirect(root + "/auth/login");
            return;
        }
        String path = request.getServletPath();
        boolean patient = user.getRole() == RoleEnum.PATIENT;
        if (patient != path.startsWith("/app/")) {
            response.sendRedirect(root + (patient ? "/app/dashboard" :
                    user.getRole() == RoleEnum.DOCTOR ? "/panel/doctor_dashboard" : "/panel/dietitian_dashboard"));
            return;
        }
        chain.doFilter(req, res);
    }
}
