import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import javax.servlet.http.*;
import java.io.IOException;

// 账号存入 MySQL；文件和分享暂存内存，供 B～E 并行开发。
class Drive extends HttpServlet {
    static final class Item {
        private final long id, owner;
        private final String name;
        private final byte[] bytes;

        Item(long id, long owner, String name, byte[] bytes) {
            this.id = id;
            this.owner = owner;
            this.name = name;
            this.bytes = bytes;
        }
        long id() { return id; }
        long owner() { return owner; }
        String name() { return name; }
        byte[] bytes() { return bytes; }
    }

    static final class Share {
        private final long id;
        private final String code;

        Share(long id, String code) {
            this.id = id;
            this.code = code;
        }
        long id() { return id; }
        String code() { return code; }
    }
    static final ConcurrentMap<Long,Item> files = new ConcurrentHashMap<>();
    static final ConcurrentMap<String,Share> shares = new ConcurrentHashMap<>();
    static final AtomicLong ids = new AtomicLong();
    static Long user(HttpServletRequest req) {
        var s = req.getSession(false);
        return s == null ? null : (Long)s.getAttribute("userId");
    }
    static String quote(String value) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c < 32) b.append(String.format("\\u%04x",(int)c));
            else b.append(c);
        }
        return b.append('"').toString();
    }
    static void reply(HttpServletResponse res, int status, String msg) throws IOException {
        result(res,status,msg,"null");
    }
    static void result(HttpServletResponse res, int status, String msg, String json) throws IOException {
        res.setStatus(status);
        res.setHeader("Cache-Control","no-store");
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().print("{\"success\":"+(status>=200 && status<300)+",\"code\":"+status+
                ",\"message\":"+quote(msg)+",\"data\":"+json+"}");
    }
    static Item item(HttpServletRequest req) {
        try { return files.get(Long.parseLong(req.getParameter("fileId"))); }
        catch (NumberFormatException e) { return null; }
    }
}
