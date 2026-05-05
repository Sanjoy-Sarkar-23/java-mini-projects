// DesktopApp.java
package com.chatapp;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import org.eclipse.jetty.server.Server;

public class DesktopApp extends Application {

    private static Server jettyServer;

    /** Entry point when running as a desktop app */
    public static void main(String[] args) throws Exception {
        // Start Jetty in a background daemon thread
        Thread serverThread = new Thread(() -> {
            try {
                jettyServer = Main.createServer();
                jettyServer.start();
                jettyServer.join();
            } catch (Exception e) {
                e.printStackTrace();
                Platform.exit();
            }
        });
        serverThread.setDaemon(true);
        serverThread.setName("jetty-main");
        serverThread.start();

        // Brief pause so Jetty is ready before WebView loads
        Thread.sleep(1000);

        launch(args);
    }

    @Override
    public void start(Stage stage) {
        WebView webView = new WebView();
        webView.getEngine().load("http://localhost:" + Main.PORT + "/");

        // Remove right-click context menu
        webView.setContextMenuEnabled(false);

        StackPane root = new StackPane(webView);
        Scene scene = new Scene(root, 1100, 720);
        scene.getStylesheets().add(
            "data:text/css,.root{-fx-background-color:#0a0b14;}"
        );

        stage.setTitle("NexusChat");
        stage.setScene(scene);
        stage.setMinWidth(600);
        stage.setMinHeight(420);
        stage.show();

        System.out.println("Desktop window opened → http://localhost:" + Main.PORT);
    }

    @Override
    public void stop() {
        if (jettyServer != null) {
            try { jettyServer.stop(); } catch (Exception ignored) {}
        }
        System.exit(0);
    }
}
