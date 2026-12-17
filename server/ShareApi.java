import javax.servlet.http.*;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.UUID;

class ShareApi extends Drive {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Long uid = user(req);
        if (uid == null) { reply(res,401,"请登录"); return; }
        var f = item(req);
        if (f == null || f.owner()!=uid) { reply(res,404,"找不到自己的文件"); return; }
        String token = UUID.randomUUID().toString();
        String code = String.format(java.util.Locale.ROOT,"%04d",new SecureRandom().nextInt(10000));
        shares.put(token,new Share(f.id(),code));
        result(res,200,"分享已生成","{\"token\":"+quote(token)+",\"code\":"+quote(code)+"}");
    }
}
