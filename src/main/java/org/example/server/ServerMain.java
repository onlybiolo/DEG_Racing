package org.example.server;

import org.example.server.db.PlaceholderDataSource;

import java.io.IOException;

/** Entry point del server. Uso: {@code ServerMain [porta] [maxGiocatori]}. */
public final class ServerMain {

    private ServerMain() {}

    public static void main(String[] args) throws IOException {
        ServerConfig config = configFromArgs(args);

        //serve il db!
        PlaceholderDataSource data = new PlaceholderDataSource();

        GameServer server = new GameServer(config, data, data, data);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop, "server-shutdown"));
        server.start();
    }

    static ServerConfig configFromArgs(String[] args) {
        ServerConfig d = ServerConfig.defaults();
        int port = args.length > 0 ? Integer.parseInt(args[0]) : d.port();
        int maxPlayers = args.length > 1 ? Integer.parseInt(args[1]) : d.maxPlayers();
        return new ServerConfig(port, maxPlayers, d.tickRateHz(), d.trackId(), d.defaultCarId(),
                d.inputTimeoutMillis(), d.helloTimeoutMillis());
    }
}
