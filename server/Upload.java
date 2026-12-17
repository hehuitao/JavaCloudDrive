import javax.servlet.http.*;
import java.io.IOException;
import javax.servlet.ServletException;

class Upload extends Drive {
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException, ServletException {
        Long uid = user(req);
        if (uid == null) { reply(res,401,"请登录"); return; }
        req.setCharacterEncoding("UTF-8");
        Part file;
        try { file = req.getPart("file"); }
        catch (IllegalStateException e) { reply(res,413,"限 5 MiB"); return; }
        if (file == null || file.getSubmittedFileName()==null || file.getSubmittedFileName().isBlank()) {
            reply(res,400,"请选择文件"); return;
        }
        long id = ids.incrementAndGet();
        try (var in = file.getInputStream()) {
            files.put(id,new Item(id,uid,file.getSubmittedFileName(),in.readAllBytes()));
        }
        result(res,200,"上传成功","{\"fileId\":"+id+"}");
    }
}
