import java.nio.file.Path;
import javax.servlet.MultipartConfigElement;
import org.apache.catalina.startup.Tomcat;

public class Main {
    public static void main(String[] args) throws Exception {
        var server = new Tomcat();
        server.setBaseDir(Path.of("runtime").toAbsolutePath().toString());
        int port = args.length == 0 ? 18081 : Integer.parseInt(args[0]);
        server.setPort(port);
        var connector = server.getConnector();
        connector.setProperty("address", "127.0.0.1");
        connector.setThrowOnFailure(true);
        var app = server.addContext("", Path.of("client").toAbsolutePath().toString());
        app.addMimeMapping("js", "text/javascript");
        app.addMimeMapping("html", "text/html;charset=UTF-8");
        app.addMimeMapping("css", "text/css");
        Drive[] handlers = {new User(), new Upload(), new Manage(), new ShareApi(), new Download()};
        String[] routes = {"user","upload","manage","share","download"};
        for (int i=0; i<routes.length; i++) {
            var w = Tomcat.addServlet(app, routes[i], handlers[i]);
            if (handlers[i] instanceof Upload)
                w.setMultipartConfigElement(new MultipartConfigElement("", 5242880, 6291456, 5242880));
            app.addServletMappingDecoded("/api/"+routes[i], routes[i]);
        }
        Tomcat.addServlet(app,"default",new org.apache.catalina.servlets.DefaultServlet());
        app.addServletMappingDecoded("/", "default");
        server.start();
        System.out.println("Open http://127.0.0.1:"+port+"/index.html");
        server.getServer().await();
    }
}
