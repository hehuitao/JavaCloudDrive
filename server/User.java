import javax.servlet.http.*;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.sql.SQLException;

class User extends Drive {
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        reply(res,200,user(req)==null ? "游客" : "已登录 · "+req.getSession(false).getAttribute("username"));
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");
        if ("logout".equals(action)) {
            HttpSession old = req.getSession(false);
            if (old != null) old.invalidate();
            reply(res,200,"已退出");
            return;
        }
        if (!"register".equals(action) && !"login".equals(action)) {
            reply(res,400,"无效操作"); return;
        }
        String name = req.getParameter("username");
        String password = req.getParameter("password");
        if (name == null || !name.matches("[一-龥A-Za-z0-9_-]{2,32}") ||
                password == null || password.length()<8 || password.length()>128 || password.isBlank()) {
            reply(res,400,"账号需 2～32 位中文、字母、数字、下划线或短横线，密码需 8～128 位"); return;
        }
        try {
            if ("register".equals(action)) {
                UserDao.register(name,password);
                reply(res,200,"注册成功，请登录");
                return;
            }
            Long id = UserDao.authenticate(name,password);
            if (id == null) { reply(res,401,"账号或密码错误"); return; }
            var old = req.getSession(false);
            if (old != null) old.invalidate();
            var session = req.getSession(true);
            session.setMaxInactiveInterval(1800);
            session.setAttribute("userId",id);
            session.setAttribute("username",name);
            reply(res,200,"登录成功");
        } catch (SQLException e) {
            if (e.getErrorCode()==1062) { reply(res,409,"账号已注册"); return; }
            getServletContext().log("DB error: "+e.getSQLState()+" / "+e.getErrorCode());
            reply(res,503,"数据库连接或操作失败，请检查 MySQL 和 setup.ps1 配置");
        } catch (GeneralSecurityException e) {
            reply(res,500,"密码处理失败");
        }
    }
}
