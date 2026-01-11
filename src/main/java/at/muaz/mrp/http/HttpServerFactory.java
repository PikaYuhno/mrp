package at.muaz.mrp.http;


import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;


public final class HttpServerFactory {
    public static void start(int port, Router router) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", router::handle);
        server.setExecutor(java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor());
        server.start();
    }
}