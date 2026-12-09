package com.musicapp.service;

import com.musicapp.model.UserDatasheet;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.Properties;

/**
 * Sends login confirmation emails via the EmailJS REST API
 * (https://api.emailjs.com/api/v1.0/email/send) using pure JDK HTTP.
 */
public class EmailJsService {
    private static final String EMAILJS_ENDPOINT = "https://api.emailjs.com/api/v1.0/email/send";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Path configPath;
    private String serviceId = "";
    private String templateId = "";
    private String publicKey = "";
    private String privateKey = "";

    public EmailJsService() {
        this(Paths.get("data", "emailjs.properties"));
    }

    public EmailJsService(Path configPath) {
        this.configPath = configPath;
        loadConfig();
    }

    public Path getConfigPath() {
        return configPath;
    }

    public boolean isConfigured() {
        return !serviceId.isEmpty() && !templateId.isEmpty() && !publicKey.isEmpty();
    }

    public String getServiceId() {
        return serviceId;
    }

    public String getTemplateId() {
        return templateId;
    }

    public String getPublicKey() {
        return publicKey;
    }

    public String getPrivateKey() {
        return privateKey;
    }

    public void saveConfig(String serviceId, String templateId, String publicKey, String privateKey) throws IOException {
        this.serviceId = safeTrim(serviceId);
        this.templateId = safeTrim(templateId);
        this.publicKey = safeTrim(publicKey);
        this.privateKey = safeTrim(privateKey);

        Path parent = configPath.getParent();
        if (parent != null && !Files.exists(parent)) {
            Files.createDirectories(parent);
        }

        Properties props = new Properties();
        props.setProperty("emailjs.service_id", this.serviceId);
        props.setProperty("emailjs.template_id", this.templateId);
        props.setProperty("emailjs.public_key", this.publicKey);
        props.setProperty("emailjs.private_key", this.privateKey);

        try (BufferedWriter writer = Files.newBufferedWriter(configPath, StandardCharsets.UTF_8)) {
            props.store(writer, "EmailJS Configuration (get these from https://dashboard.emailjs.com)");
        }
    }

    private void loadConfig() {
        if (Files.exists(configPath)) {
            Properties props = new Properties();
            try (BufferedReader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
                props.load(reader);
                serviceId = safeTrim(props.getProperty("emailjs.service_id"));
                templateId = safeTrim(props.getProperty("emailjs.template_id"));
                publicKey = safeTrim(props.getProperty("emailjs.public_key"));
                privateKey = safeTrim(props.getProperty("emailjs.private_key"));
            } catch (IOException ignored) {
                // Fall back to env vars
            }
        }
        if (serviceId.isEmpty()) serviceId = safeTrim(System.getenv("EMAILJS_SERVICE_ID"));
        if (templateId.isEmpty()) templateId = safeTrim(System.getenv("EMAILJS_TEMPLATE_ID"));
        if (publicKey.isEmpty()) publicKey = safeTrim(System.getenv("EMAILJS_PUBLIC_KEY"));
        if (privateKey.isEmpty()) privateKey = safeTrim(System.getenv("EMAILJS_PRIVATE_KEY"));
    }

    /**
     * Builds the EmailJS JSON payload for a login notification email.
     */
    public String buildPayloadJson(UserDatasheet user) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"service_id\":\"").append(escapeJson(serviceId)).append("\",");
        sb.append("\"template_id\":\"").append(escapeJson(templateId)).append("\",");
        sb.append("\"user_id\":\"").append(escapeJson(publicKey)).append("\",");
        if (!privateKey.isEmpty()) {
            sb.append("\"accessToken\":\"").append(escapeJson(privateKey)).append("\",");
        }
        sb.append("\"template_params\":{");
        sb.append("\"to_name\":\"").append(escapeJson(user.getFullName())).append("\",");
        sb.append("\"to_email\":\"").append(escapeJson(user.getEmail())).append("\",");
        sb.append("\"email\":\"").append(escapeJson(user.getEmail())).append("\",");
        sb.append("\"user_id\":\"").append(escapeJson(user.getUserId())).append("\",");
        sb.append("\"subscription_tier\":\"").append(escapeJson(user.getSubscriptionTier())).append("\",");
        sb.append("\"message\":\"Successfully logined to echo. Playlist History!\"");
        sb.append("}");
        sb.append("}");
        return sb.toString();
    }

    /**
     * Sends the "Successfully logined" email via EmailJS.
     */
    public SendResult sendLoginEmail(UserDatasheet user) {
        if (!isConfigured()) {
            return new SendResult(false, "EmailJS is not configured. Open EmailJS Settings to add Service ID, Template ID, and Public Key.");
        }
        if (user == null || user.getEmail() == null || !user.getEmail().contains("@")) {
            return new SendResult(false, "Please enter a valid email address.");
        }

        HttpURLConnection conn = null;
        try {
            URL url = new URL(EMAILJS_ENDPOINT);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Origin", "http://localhost");
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");

            String json = buildPayloadJson(user);
            byte[] payload = json.getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload);
            }

            int status = conn.getResponseCode();
            String body = readStream(status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream());
            if (status >= 200 && status < 300) {
                return new SendResult(true, "Confirmation email sent to " + user.getEmail() + ".");
            }
            String lowerBody = body.toLowerCase();
            if (status == 403 && (lowerBody.contains("non-browser") || lowerBody.contains("server-side"))) {
                return new SendResult(false, "EmailJS 403: Enable 'Allow EmailJS API for non-browser applications' in EmailJS Dashboard → Account → Security.");
            }
            return new SendResult(false, "EmailJS error (" + status + "): " + (body.isEmpty() ? "Request rejected" : body));
        } catch (IOException ex) {
            return new SendResult(false, "Network error sending email: " + ex.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String readStream(InputStream stream) throws IOException {
        if (stream == null) {
            return "";
        }
        byte[] bytes = stream.readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8).trim();
    }

    private String safeTrim(String s) {
        return s == null ? "" : s.trim();
    }

    private String escapeJson(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static class SendResult {
        private final boolean success;
        private final String message;

        public SendResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }
}
