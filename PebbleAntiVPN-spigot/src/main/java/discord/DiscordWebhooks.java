package discord;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

// own discord class because discord.DiscordWebhooks in their eduardomcb library is missing, thankies to ChatGPT-kun for help <3

public class DiscordWebhooks {

    private final String url;
    private String content;
    private String username;
    private String avatarUrl;
    private boolean tts;
    private final List<EmbedObject> embeds = new ArrayList<EmbedObject>();

    public DiscordWebhooks(String url) {
        this.url = url;
    }

    public DiscordWebhooks setContent(String content) {
        this.content = content;
        return this;
    }

    public DiscordWebhooks setUsername(String username) {
        this.username = username;
        return this;
    }

    public DiscordWebhooks setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
        return this;
    }

    public DiscordWebhooks setTts(boolean tts) {
        this.tts = tts;
        return this;
    }

    public DiscordWebhooks addEmbed(EmbedObject embed) {
        if (embed != null) {
            this.embeds.add(embed);
        }

        return this;
    }

    public void execute() throws IOException {
        if (url == null || url.trim().isEmpty()) {
            throw new IOException("Discord webhook URL is empty");
        }

        String json = toJson();
        byte[] payload = json.getBytes(StandardCharsets.UTF_8);

        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        connection.setRequestProperty("User-Agent", "PebbleAntiVPN");
        connection.setDoOutput(true);

        OutputStream outputStream = connection.getOutputStream();
        outputStream.write(payload);
        outputStream.flush();
        outputStream.close();

        int responseCode = connection.getResponseCode();

        if (responseCode < 200 || responseCode >= 300) {
            throw new IOException("Discord webhook returned HTTP " + responseCode);
        }

        connection.disconnect();
    }

    private String toJson() {
        StringBuilder json = new StringBuilder();
        json.append("{");

        boolean first = true;

        if (content != null) {
            first = appendStringField(json, "content", content, first);
        }

        if (username != null) {
            first = appendStringField(json, "username", username, first);
        }

        if (avatarUrl != null) {
            first = appendStringField(json, "avatar_url", avatarUrl, first);
        }

        if (tts) {
            first = appendBooleanField(json, "tts", true, first);
        }

        if (!embeds.isEmpty()) {
            if (!first) {
                json.append(",");
            }

            json.append("\"embeds\":[");
            for (int i = 0; i < embeds.size(); i++) {
                if (i > 0) {
                    json.append(",");
                }

                json.append(embeds.get(i).toJson());
            }

            json.append("]");
        }

        json.append("}");
        return json.toString();
    }

    private static boolean appendStringField(StringBuilder json, String name, String value, boolean first) {
        if (!first) {
            json.append(",");
        }

        json.append("\"").append(escape(name)).append("\":");
        json.append("\"").append(escape(value)).append("\"");

        return false;
    }

    private static boolean appendNumberField(StringBuilder json, String name, int value, boolean first) {
        if (!first) {
            json.append(",");
        }

        json.append("\"").append(escape(name)).append("\":");
        json.append(value);

        return false;
    }

    private static boolean appendBooleanField(StringBuilder json, String name, boolean value, boolean first) {
        if (!first) {
            json.append(",");
        }

        json.append("\"").append(escape(name)).append("\":");
        json.append(value);

        return false;
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }

        StringBuilder escaped = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);

            switch (character) {
                case '"':
                    escaped.append("\\\"");
                    break;
                case '\\':
                    escaped.append("\\\\");
                    break;
                case '\b':
                    escaped.append("\\b");
                    break;
                case '\f':
                    escaped.append("\\f");
                    break;
                case '\n':
                    escaped.append("\\n");
                    break;
                case '\r':
                    escaped.append("\\r");
                    break;
                case '\t':
                    escaped.append("\\t");
                    break;
                default:
                    if (character < 32) {
                        escaped.append(String.format("\\u%04x", (int) character));
                    } else {
                        escaped.append(character);
                    }
                    break;
            }
        }

        return escaped.toString();
    }

    public static class EmbedObject {

        private String title;
        private String description;
        private String url;
        private Color color;
        private Footer footer;
        private Thumbnail thumbnail;
        private Image image;
        private Author author;
        private final List<Field> fields = new ArrayList<Field>();

        public EmbedObject setTitle(String title) {
            this.title = title;
            return this;
        }

        public EmbedObject setDescription(String description) {
            this.description = description;
            return this;
        }

        public EmbedObject setUrl(String url) {
            this.url = url;
            return this;
        }

        public EmbedObject setColor(Color color) {
            this.color = color;
            return this;
        }

        public EmbedObject setFooter(String text, String iconUrl) {
            this.footer = new Footer(text, iconUrl);
            return this;
        }

        public EmbedObject setThumbnail(String url) {
            this.thumbnail = new Thumbnail(url);
            return this;
        }

        public EmbedObject setImage(String url) {
            this.image = new Image(url);
            return this;
        }

        public EmbedObject setAuthor(String name, String url, String iconUrl) {
            this.author = new Author(name, url, iconUrl);
            return this;
        }

        public EmbedObject addField(String name, String value, boolean inline) {
            this.fields.add(new Field(name, value, inline));
            return this;
        }

        private String toJson() {
            StringBuilder json = new StringBuilder();
            json.append("{");

            boolean first = true;

            if (title != null) {
                first = appendStringField(json, "title", title, first);
            }

            if (description != null) {
                first = appendStringField(json, "description", description, first);
            }

            if (url != null) {
                first = appendStringField(json, "url", url, first);
            }

            if (color != null) {
                int rgb = color.getRed();
                rgb = (rgb << 8) + color.getGreen();
                rgb = (rgb << 8) + color.getBlue();

                first = appendNumberField(json, "color", rgb, first);
            }

            if (footer != null) {
                if (!first) {
                    json.append(",");
                }

                json.append("\"footer\":").append(footer.toJson());
                first = false;
            }

            if (thumbnail != null) {
                if (!first) {
                    json.append(",");
                }

                json.append("\"thumbnail\":").append(thumbnail.toJson());
                first = false;
            }

            if (image != null) {
                if (!first) {
                    json.append(",");
                }

                json.append("\"image\":").append(image.toJson());
                first = false;
            }

            if (author != null) {
                if (!first) {
                    json.append(",");
                }

                json.append("\"author\":").append(author.toJson());
                first = false;
            }

            if (!fields.isEmpty()) {
                if (!first) {
                    json.append(",");
                }

                json.append("\"fields\":[");
                for (int i = 0; i < fields.size(); i++) {
                    if (i > 0) {
                        json.append(",");
                    }

                    json.append(fields.get(i).toJson());
                }

                json.append("]");
            }

            json.append("}");
            return json.toString();
        }
    }

    private static class Footer {

        private final String text;
        private final String iconUrl;

        private Footer(String text, String iconUrl) {
            this.text = text;
            this.iconUrl = iconUrl;
        }

        private String toJson() {
            StringBuilder json = new StringBuilder();
            json.append("{");

            boolean first = true;

            if (text != null) {
                first = appendStringField(json, "text", text, first);
            }

            if (iconUrl != null) {
                appendStringField(json, "icon_url", iconUrl, first);
            }

            json.append("}");
            return json.toString();
        }
    }

    private static class Thumbnail {

        private final String url;

        private Thumbnail(String url) {
            this.url = url;
        }

        private String toJson() {
            StringBuilder json = new StringBuilder();
            json.append("{");
            appendStringField(json, "url", url, true);
            json.append("}");
            return json.toString();
        }
    }

    private static class Image {

        private final String url;

        private Image(String url) {
            this.url = url;
        }

        private String toJson() {
            StringBuilder json = new StringBuilder();
            json.append("{");
            appendStringField(json, "url", url, true);
            json.append("}");
            return json.toString();
        }
    }

    private static class Author {

        private final String name;
        private final String url;
        private final String iconUrl;

        private Author(String name, String url, String iconUrl) {
            this.name = name;
            this.url = url;
            this.iconUrl = iconUrl;
        }

        private String toJson() {
            StringBuilder json = new StringBuilder();
            json.append("{");

            boolean first = true;

            if (name != null) {
                first = appendStringField(json, "name", name, first);
            }

            if (url != null) {
                first = appendStringField(json, "url", url, first);
            }

            if (iconUrl != null) {
                appendStringField(json, "icon_url", iconUrl, first);
            }

            json.append("}");
            return json.toString();
        }
    }

    private static class Field {

        private final String name;
        private final String value;
        private final boolean inline;

        private Field(String name, String value, boolean inline) {
            this.name = name;
            this.value = value;
            this.inline = inline;
        }

        private String toJson() {
            StringBuilder json = new StringBuilder();
            json.append("{");

            boolean first = true;
            first = appendStringField(json, "name", name, first);
            first = appendStringField(json, "value", value, first);
            appendBooleanField(json, "inline", inline, first);

            json.append("}");
            return json.toString();
        }
    }
}