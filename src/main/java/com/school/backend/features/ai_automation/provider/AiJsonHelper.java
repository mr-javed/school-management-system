package com.school.backend.features.ai_automation.provider;

public final class AiJsonHelper {

    private AiJsonHelper() {}

    public static String escape(String raw) {
        if (raw == null) {
            return "";
        }
        return raw.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    public static String extractStringField(String json, String key) {
        if (json == null || json.isBlank()) {
            return null;
        }
        String token = "\"" + key + "\"";
        int searchFrom = 0;
        while (true) {
            int idx = json.indexOf(token, searchFrom);
            if (idx < 0) {
                return null;
            }
            int i = idx + token.length();
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i >= json.length() || json.charAt(i) != ':') {
                searchFrom = i;
                continue;
            }
            i++;
            while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
            if (i >= json.length() || json.charAt(i) != '"') {
                searchFrom = i;
                continue;
            }
            i++;
            StringBuilder sb = new StringBuilder();
            while (i < json.length()) {
                char ch = json.charAt(i++);
                if (ch == '\\' && i < json.length()) {
                    char next = json.charAt(i++);
                    switch (next) {
                        case '"' -> sb.append('"');
                        case '\\' -> sb.append('\\');
                        case '/' -> sb.append('/');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            if (i + 4 <= json.length()) {
                                String hex = json.substring(i, i + 4);
                                try {
                                    sb.append((char) Integer.parseInt(hex, 16));
                                } catch (NumberFormatException ignored) {
                                    sb.append("\\u").append(hex);
                                }
                                i += 4;
                            }
                        }
                        default -> sb.append(next);
                    }
                } else if (ch == '"') {
                    return sb.toString();
                } else {
                    sb.append(ch);
                }
            }
            return sb.toString();
        }
    }
}