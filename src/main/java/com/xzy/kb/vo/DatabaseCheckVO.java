package com.xzy.kb.vo;

/**
 * Database connectivity check result returned to the frontend.
 */
public class DatabaseCheckVO {

    private boolean available;
    private String message;
    private String url;
    private String username;
    private String databaseProduct;
    private long elapsedMs;

    public static DatabaseCheckVO available(
            String message,
            String url,
            String username,
            String databaseProduct,
            long elapsedMs) {
        DatabaseCheckVO vo = new DatabaseCheckVO();
        vo.setAvailable(true);
        vo.setMessage(message);
        vo.setUrl(url);
        vo.setUsername(username);
        vo.setDatabaseProduct(databaseProduct);
        vo.setElapsedMs(elapsedMs);
        return vo;
    }

    public static DatabaseCheckVO unavailable(String message, String url, String username, long elapsedMs) {
        DatabaseCheckVO vo = new DatabaseCheckVO();
        vo.setAvailable(false);
        vo.setMessage(message);
        vo.setUrl(url);
        vo.setUsername(username);
        vo.setElapsedMs(elapsedMs);
        return vo;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getDatabaseProduct() {
        return databaseProduct;
    }

    public void setDatabaseProduct(String databaseProduct) {
        this.databaseProduct = databaseProduct;
    }

    public long getElapsedMs() {
        return elapsedMs;
    }

    public void setElapsedMs(long elapsedMs) {
        this.elapsedMs = elapsedMs;
    }
}
