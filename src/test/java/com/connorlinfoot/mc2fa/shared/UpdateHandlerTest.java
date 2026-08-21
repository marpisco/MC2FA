package com.connorlinfoot.mc2fa.shared;

import com.sun.net.httpserver.HttpServer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

import static org.junit.Assert.assertEquals;

public class UpdateHandlerTest {
    private HttpServer server;
    private String response;
    private int responseCode;

    @Before
    public void startServer() throws IOException {
        responseCode = 200;
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/release", exchange -> {
            byte[] responseBytes = response.getBytes("UTF-8");
            exchange.sendResponseHeaders(responseCode, responseBytes.length);
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(responseBytes);
            }
        });
        server.start();
    }

    @After
    public void stopServer() {
        server.stop(0);
    }

    @Test
    public void detectsNewerGitHubReleaseTag() throws Exception {
        response = "{\"tag_name\":\"v0.3.0\",\"body\":\"Bug fixes\"}";

        UpdateHandler updateHandler = createUpdateHandler("0.2.0-SNAPSHOT");

        updateHandler.checkForUpdate();

        assertEquals(UpdateHandler.UpdateResult.UPDATE_AVAILABLE, updateHandler.getUpdateResult());
        assertEquals("0.3.0", updateHandler.getNewestVersion());
    }

    @Test
    public void marksNonJsonResponseAsFailedCheck() throws Exception {
        response = "<html>Not found</html>";

        UpdateHandler updateHandler = createUpdateHandler("0.2.0-SNAPSHOT");

        updateHandler.checkForUpdate();

        assertEquals(UpdateHandler.UpdateResult.FAIL_HTTP, updateHandler.getUpdateResult());
    }

    @Test
    public void marksUnexpectedJsonPayloadAsFailedCheck() throws Exception {
        response = "[]";

        UpdateHandler updateHandler = createUpdateHandler("0.2.0-SNAPSHOT");

        updateHandler.checkForUpdate();

        assertEquals(UpdateHandler.UpdateResult.FAIL_HTTP, updateHandler.getUpdateResult());
    }

    private UpdateHandler createUpdateHandler(String currentVersion) throws Exception {
        return new UpdateHandler(true, currentVersion, "http://localhost:" + server.getAddress().getPort() + "/release");
    }
}
