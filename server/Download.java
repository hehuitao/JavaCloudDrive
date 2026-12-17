import javax.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

class Download extends Drive {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        var f = item(req);
        var share = shares.get(java.util.Objects.toString(req.getParameter("token"),""));
        if (f == null || (!Long.valueOf(f.owner()).equals(user(req)) &&
            (share == null || share.id()!=f.id() || !share.code().equals(req.getParameter("code"))))) {
            reply(res,403,"请核对文件 ID、分享令牌和提取码"); return;
        }
        res.setContentType("application/octet-stream");
        res.setHeader("Content-Disposition","attachment; filename*=UTF-8''"+
            URLEncoder.encode(f.name(), StandardCharsets.UTF_8).replace("+","%20"));
        res.setContentLength(f.bytes().length);
        res.getOutputStream().write(f.bytes());
    }
}
