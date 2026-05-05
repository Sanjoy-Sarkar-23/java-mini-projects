// Main.java
package com.chatapp;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.DefaultServlet;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.eclipse.jetty.websocket.jsr356.server.deploy.WebSocketServerContainerInitializer;

import java.net.URL;

public class Main {

    public static final int PORT = 8080;

    /** Shared factory used by both web-mode and desktop-mode */
    public static Server createServer() throws Exception {
        Server server = new Server(PORT);

        ServletContextHandler ctx =
                new ServletContextHandler(ServletContextHandler.SESSIONS);
        ctx.setContextPath("/");

        URL webappUrl = Main.class.getClassLoader().getResource("webapp");
        if (webappUrl == null) throw new RuntimeException("webapp resources not found on classpath");
        ctx.setResourceBase(webappUrl.toExternalForm());

        ServletHolder def = new ServletHolder("default", DefaultServlet.class);
        def.setInitParameter("dirAllowed", "false");
        ctx.addServlet(def, "/");

        WebSocketServerContainerInitializer.configure(ctx, (sc, ws) -> {
            ws.addEndpoint(ChatEndpoint.class);
        });

        server.setHandler(ctx);
        return server;
    }

    /** Web mode: server + auto-open browser */
    public static void main(String[] args) throws Exception {
        Server server = createServer();
        server.start();

        String url = "http://localhost:" + PORT + "/";
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║  NexusChat is running!               ║");
        System.out.printf( "║  %-38s  ║%n", url);
        System.out.println("║  Press Ctrl+C to stop                ║");
        System.out.println("╚══════════════════════════════════════╝");

        openBrowser(url);
        server.join();
    }

    static void openBrowser(String url) {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            Runtime rt = Runtime.getRuntime();
            if      (os.contains("mac"))  rt.exec(new String[]{"open", url});
            else if (os.contains("win"))  rt.exec(new String[]{"cmd", "/c", "start", url});
            else                          rt.exec(new String[]{"xdg-open", url});
        } catch (Exception e) {
            System.out.println("Open your browser at: " + url);
        }
    }
}
