package model;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SeedLoader {
    private SeedLoader() {
    }
    @SuppressWarnings("unchecked")
    public static Show load(String path) {
        String content;
        try {
            content = new String(Files.readAllBytes(Paths.get(path)), Charset.forName("UTF-8"));
        } catch (IOException e) {
            throw new IllegalStateException("อ่านไฟล์ " + path + " ไม่ได้: " + e.getMessage(), e);
        }

        Map<String, Object> root = (Map<String, Object>) Json.parse(content);
        Show show = new Show();

        for (Object item : (List<Object>) root.get("judges")) {
            Map<String, Object> judge = (Map<String, Object>) item;
            show.addDirector(new Director(text(judge.get("id")), text(judge.get("name"))));
        }

        for (Object item : (List<Object>) root.get("contestants")) {
            Map<String, Object> contestant = (Map<String, Object>) item;
            show.addContestant(new Contestant(
                    text(contestant.get("id")),
                    text(contestant.get("name")),
                    text(contestant.get("performance"))));
        }

        List<Object> decisions = (List<Object>) root.get("decisions");
        if (decisions != null) {
            for (Object item : decisions) {
                Map<String, Object> decision = (Map<String, Object>) item;
                show.vote(text(decision.get("judge_id")),
                        text(decision.get("contestant_id")),
                        Vote.Result.valueOf(text(decision.get("result"))));
            }
        }

        List<Object> buzzers = (List<Object>) root.get("golden_buzzers");
        if (buzzers != null) {
            for (Object item : buzzers) {
                Map<String, Object> buzzer = (Map<String, Object>) item;
                show.goldenBuzzer(text(buzzer.get("judge_id")), text(buzzer.get("contestant_id")));
            }
        }

        return show;
    }

    private static String text(Object value) {
        return value == null ? null : value.toString();
    }
    
    private static final class Json {

        private final String src;
        private int pos;

        private Json(String src) {
            this.src = src;
        }

        static Object parse(String text) {
            Json parser = new Json(text);
            parser.skipWhitespace();
            Object value = parser.readValue();
            parser.skipWhitespace();
            return value;
        }

        private Object readValue() {
            char c = peek();
            switch (c) {
                case '{':
                    return readObject();
                case '[':
                    return readArray();
                case '"':
                    return readString();
                case 't':
                    expect("true");
                    return Boolean.TRUE;
                case 'f':
                    expect("false");
                    return Boolean.FALSE;
                case 'n':
                    expect("null");
                    return null;
                default:
                    return readNumber();
            }
        }

        private Map<String, Object> readObject() {
            Map<String, Object> map = new LinkedHashMap<String, Object>();
            pos++;
            skipWhitespace();
            if (peek() == '}') {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                String key = readString();
                skipWhitespace();
                if (src.charAt(pos++) != ':') {
                    throw error("ต้องมี ':' หลังชื่อคีย์");
                }
                skipWhitespace();
                map.put(key, readValue());
                skipWhitespace();
                char c = src.charAt(pos++);
                if (c == '}') {
                    return map;
                }
                if (c != ',') {
                    throw error("ต้องมี ',' หรือ '}'");
                }
            }
        }

        private List<Object> readArray() {
            List<Object> list = new ArrayList<Object>();
            pos++;
            skipWhitespace();
            if (peek() == ']') {
                pos++;
                return list;
            }
            while (true) {
                skipWhitespace();
                list.add(readValue());
                skipWhitespace();
                char c = src.charAt(pos++);
                if (c == ']') {
                    return list;
                }
                if (c != ',') {
                    throw error("ต้องมี ',' หรือ ']'");
                }
            }
        }

        private String readString() {
            if (peek() != '"') {
                throw error("ต้องขึ้นต้นด้วยเครื่องหมายคำพูด");
            }
            pos++;
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = src.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c != '\\') {
                    sb.append(c);
                    continue;
                }
                char esc = src.charAt(pos++);
                switch (esc) {
                    case '"':
                        sb.append('"');
                        break;
                    case '\\':
                        sb.append('\\');
                        break;
                    case '/':
                        sb.append('/');
                        break;
                    case 'b':
                        sb.append('\b');
                        break;
                    case 'f':
                        sb.append('\f');
                        break;
                    case 'n':
                        sb.append('\n');
                        break;
                    case 'r':
                        sb.append('\r');
                        break;
                    case 't':
                        sb.append('\t');
                        break;
                    case 'u':
                        sb.append((char) Integer.parseInt(src.substring(pos, pos + 4), 16));
                        pos += 4;
                        break;
                    default:
                        throw error("escape ที่ไม่รู้จัก");
                }
            }
        }

        private Double readNumber() {
            int start = pos;
            while (pos < src.length() && "-+.eE0123456789".indexOf(src.charAt(pos)) >= 0) {
                pos++;
            }
            if (start == pos) {
                throw error("อ่านค่าไม่ได้");
            }
            return Double.valueOf(src.substring(start, pos));
        }

        private void expect(String word) {
            if (!src.startsWith(word, pos)) {
                throw error("คาดว่าเป็น " + word);
            }
            pos += word.length();
        }

        private char peek() {
            if (pos >= src.length()) {
                throw error("ข้อมูลจบก่อนกำหนด");
            }
            return src.charAt(pos);
        }

        private void skipWhitespace() {
            while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) {
                pos++;
            }
        }

        private RuntimeException error(String message) {
            return new IllegalArgumentException("JSON ไม่ถูกต้องที่ตำแหน่ง " + pos + ": " + message);
        }
    }
}
