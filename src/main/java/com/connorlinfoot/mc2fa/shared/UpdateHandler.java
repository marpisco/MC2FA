package com.connorlinfoot.mc2fa.shared;

import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class UpdateHandler {
    private static final String UPDATE_URL = "https://api.github.com/repos/marpisco/MC2FA/releases/latest";
    private boolean enabled = true;
    private UpdateResult updateResult = UpdateResult.CHECKING;
    private String currentVersion;
    private String newestVersion;
    private String message = null;
    private String updateUrl;

    public enum UpdateResult {
        NO_UPDATE,
        DISABLED,
        CHECKING,
        FAIL_HTTP,
        UPDATE_AVAILABLE
    }

    public UpdateHandler(boolean enabled, String currentVersion) {
        this(enabled, currentVersion, UPDATE_URL);
    }

    UpdateHandler(boolean enabled, String currentVersion, String updateUrl) {
        this.enabled = enabled;
        this.currentVersion = currentVersion;
        this.updateUrl = updateUrl;
        if (!enabled)
            this.updateResult = UpdateResult.DISABLED;
    }

    public UpdateResult getUpdateResult() {
        return updateResult;
    }

    public void checkForUpdate() {
        if (!enabled) {
            return;
        }

        try {
            Object response = new JSONParser().parse(doRequest(updateUrl));
            if (!(response instanceof JSONObject)) {
                updateResult = UpdateResult.FAIL_HTTP;
                return;
            }

            JSONObject obj = (JSONObject) response;
            Object tagName = obj.get("tag_name");
            if (tagName == null) {
                updateResult = UpdateResult.FAIL_HTTP;
                return;
            }

            newestVersion = tagName.toString().replaceFirst("^[vV]", "");
            if (isNewerVersion(newestVersion, currentVersion)) {
                updateResult = UpdateResult.UPDATE_AVAILABLE;
            } else {
                updateResult = UpdateResult.NO_UPDATE;
            }

            if (obj.containsKey("body") && obj.get("body") != null) {
                message = obj.get("body").toString();
            }
        } catch (IOException | ParseException e) {
            updateResult = UpdateResult.FAIL_HTTP;
        }
    }

    private boolean isNewerVersion(String newestVersion, String currentVersion) {
        String[] newestParts = newestVersion.split("[.-]");
        String[] currentParts = currentVersion.split("[.-]");
        int partCount = Math.max(newestParts.length, currentParts.length);

        for (int index = 0; index < partCount; index++) {
            int newestPart = index < newestParts.length ? getVersionPart(newestParts[index]) : 0;
            int currentPart = index < currentParts.length ? getVersionPart(currentParts[index]) : 0;
            if (newestPart != currentPart) {
                return newestPart > currentPart;
            }
        }

        return false;
    }

    private int getVersionPart(String versionPart) {
        int digitCount = 0;
        while (digitCount < versionPart.length() && Character.isDigit(versionPart.charAt(digitCount))) {
            digitCount++;
        }

        if (digitCount == 0) {
            return 0;
        }

        return Integer.parseInt(versionPart.substring(0, digitCount));
    }

    private String doRequest(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");
        con.setInstanceFollowRedirects(true);
        con.setConnectTimeout(5000);
        con.setReadTimeout(5000);
        con.setRequestProperty("Accept", "application/vnd.github+json");
        con.setRequestProperty("User-Agent", "MC2FA");
        if (con.getResponseCode() != HttpURLConnection.HTTP_OK) {
            throw new IOException("Unexpected HTTP response: " + con.getResponseCode());
        }

        StringBuilder resultBuf = new StringBuilder();
        try (BufferedReader input = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"))) {
            String line;
            while ((line = input.readLine()) != null) {
                resultBuf.append(line);
            }
        }
        return resultBuf.toString();
    }

    public String getNewestVersion() {
        return newestVersion;
    }

    public String getMessage() {
        return message;
    }

}
