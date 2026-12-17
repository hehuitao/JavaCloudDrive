import javax.servlet.http.*;
import java.io.IOException;

class Manage extends Drive {
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Long uid = user(req);
        if (uid == null) { reply(res,401,"请登录"); return; }
        var list = new java.util.StringJoiner(",","[","]");
        for (Item f : files.values()) if (uid == f.owner())
            list.add("{\"fileId\":"+f.id()+",\"fileName\":"+quote(f.name())+",\"fileSize\":"+f.bytes().length+"}");
        result(res,200,"我的文件",list.toString());
    }
}
