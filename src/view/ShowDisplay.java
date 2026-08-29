package view;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Scanner;
import model.Director;
import model.Show;
import model.Vote;

public class ShowDisplay {
    private final PrintStream out;
    private final Scanner in;
    public ShowDisplay() {
        PrintStream stream;
        try {
            stream = new PrintStream(new FileOutputStream(FileDescriptor.out), true, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            stream = System.out;
        }
        this.out = stream;
        this.in = new Scanner(System.in, "UTF-8");
    }

    public void displayWelcome(int totalDirectors, int passThreshold) {
        out.println();
        out.println("==================================================");
        out.println("        Ladkrabang's Got Talent");
        out.println("==================================================");
        out.println("กรรมการทั้งหมด " + totalDirectors + " คน");
        out.println("Golden Buzzer: กรรมการใช้ได้คนละ 1 ครั้ง");
    }

    public void displayMainMenu(Director current) {
        out.println();
        out.println("--------------------------------------------------");
        out.println("ผู้ใช้งาน : " + describeDirector(current));
        out.println("--------------------------------------------------");
        out.println("  1) รายชื่อผู้เข้าแข่งขัน");
        out.println("  2) ข้อมูลผู้เข้าแข่งขัน");
        out.println("  3) ให้ผลการแสดง");
        out.println("  4) ใช้ Golden Buzzer");
        out.println("  5) สรุปผล");
        out.println("  6) เปลี่ยนผู้ใช้งาน");
        out.println("  0) ออกจากโปรแกรม");
        out.print("เลือกเมนู: ");
    }

    public void displayDirectors(List<Director> directors) {
        out.println();
        out.println("รายชื่อกรรมการ");
        out.println("  " + pad("รหัส", 8) + pad("ชื่อ", 22) + "Golden Buzzer");
        for (Director director : directors) {
            out.println("  " + pad(director.getDirectorId(), 8)
                    + pad(director.getName(), 22)
                    + (director.hasGoldenBuzzer() ? "เหลือ 1 สิทธิ์" : "ใช้แล้ว"));
        }
    }

    public void displayContestants(List<Show.ContestantRow> rows) {
        out.println();
        out.println("รายชื่อผู้เข้าแข่งขัน");
        out.println("  " + pad("รหัส", 7) + pad("ชื่อ", 22) + "| การแสดง | สถานะ | ผลที่ได้รับ");
        for (Show.ContestantRow row : rows) {
            out.println("  " + pad(row.getContestantId(), 7)
                    + pad(row.getName(), 22)
                    + "| " + row.getPerformance()
                    + " | " + row.getStatus().getLabel()
                    + " | " + describeResult(row));
        }
    }

    public void displayContestantNames(List<Show.ContestantRow> rows) {
        out.println();
        out.println("รายชื่อผู้เข้าแข่งขัน");
        for (Show.ContestantRow row : rows) {
            out.println("  " + pad(row.getContestantId(), 7) + row.getName());
        }
    }

    public void displayContestantDetail(Show.ContestantRow row) {
        out.println();
        out.println("รายละเอียดผู้เข้าแข่งขัน");
        out.println("  รหัส            : " + row.getContestantId());
        out.println("  ชื่อ             : " + row.getName());
        out.println("  ประเภทการแสดง   : " + row.getPerformance());
        out.println("  สถานะ           : " + row.getStatus().getLabel());
        out.println("  ผลที่ได้รับ       : " + describeResult(row));
        if (row.isByGoldenBuzzer()) {
            out.println("  ผู้ใช้ Golden Buzzer : " + row.getGoldenBuzzerById() + " " + row.getGoldenBuzzerByName());
        }
    }

    public void displaySummary(Show.Summary summary) {
        out.println();
        out.println("==================================================");
        out.println("                   สรุปผล");
        out.println("==================================================");
        displayGroup("รอผล", summary.getWaiting());
        displayGroup("ผ่านเข้ารอบ", summary.getAdvanced());
        displayGroup("ไม่ผ่านเข้ารอบ", summary.getEliminated());
        out.println("--------------------------------------------------");
        out.println("รวม: รอผล " + summary.getWaiting().size()
                + " คน | ผ่านเข้ารอบ " + summary.getAdvanced().size()
                + " คน | ไม่ผ่านเข้ารอบ " + summary.getEliminated().size() + " คน");
    }

    private void displayGroup(String title, List<Show.ContestantRow> rows) {
        out.println();
        out.println("[ " + title + " ] " + rows.size() + " คน");
        if (rows.isEmpty()) {
            out.println("   (ไม่มี)");
            return;
        }
        for (Show.ContestantRow row : rows) {
            out.println("   " + pad(row.getContestantId(), 6)
                    + pad(row.getName(), 22)
                    + describeResult(row));
        }
    }

    public void displaySuccess(String message) {
        out.println(">> " + message);
    }
    public void displayError(String code, String message) {
        out.println("ไม่สามารถดำเนินการได้ : " + shortReason(code, message));
    }

    private String shortReason(String code, String message) {
        if (code == null) {
            return message;
        }
        switch (code) {
            case "E_DUPLICATE_VOTE":
                return "ให้ผลซ้ำไม่ได้";
            case "E_ALREADY_FINALIZED":
                return "สรุปผลไปแล้ว";
            case "E_BUZZER_ALREADY_USED":
                return "ใช้ Golden Buzzer ครบแล้ว";
            case "E_DIRECTOR_ALREADY_VOTED":
                return "เคยให้ผลปกติกับคนนี้แล้ว";
            case "E_CONTESTANT_NOT_FOUND":
                return "ไม่พบรหัสผู้เข้าแข่งขัน";
            case "E_DIRECTOR_NOT_FOUND":
                return "ไม่พบรหัสผู้ใช้งาน";
            case "E_INVALID_INPUT":
            case "E_INVALID_RESULT":
                return "ต้องเลือก 1 หรือ 2";
            case "E_NO_DIRECTOR":
                return "ยังไม่ได้เลือกผู้ใช้งาน";
            case "E_MENU":
                return "ไม่มีเมนูนี้";
            default:
                return message;
        }
    }

    public void displayGoodbye() {
        out.println();
        out.println("ปิดโปรแกรม");
    }

    public int askMenuChoice() {
        String line = readLine();
        try {
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public String askDirectorId() {
        out.print("พิมพ์รหัสกรรมการที่จะใช้งาน: ");
        return readLine();
    }

    public String askContestantId() {
        out.print("พิมพ์รหัสผู้เข้าแข่งขัน: ");
        return readLine();
    }

    public Vote.Result askVoteResult() {
        out.print("ให้ผล (1 = ผ่าน, 2 = ไม่ผ่าน): ");
        String line = readLine();
        if ("1".equals(line)) {
            return Vote.Result.PASS;
        }
        if ("2".equals(line)) {
            return Vote.Result.FAIL;
        }
        return null;
    }

    private String readLine() {
        if (!in.hasNextLine()) {
            return "0";
        }
        return in.nextLine().trim();
    }

    private String describeDirector(Director director) {
        if (director == null) {
            return "(ยังไม่ได้เลือก)";
        }
        return director.getDirectorId() + " " + director.getName()
                + (director.hasGoldenBuzzer() ? "  [Golden Buzzer เหลือ 1 สิทธิ์]" : "  [Golden Buzzer ใช้แล้ว]");
    }

    private String describeResult(Show.ContestantRow row) {
        if (row.isByGoldenBuzzer()) {
            return "ผ่านด้วย Golden Buzzer โดย " + row.getGoldenBuzzerById() + " " + row.getGoldenBuzzerByName();
        }
        String base = "ผ่าน " + row.getPassCount() + " / ไม่ผ่าน " + row.getFailCount();
        if (row.getPendingCount() > 0) {
            base = base + " (ยังรออีก " + row.getPendingCount() + " คน)";
        }
        return base;
    }

    private String pad(String value, int width) {
        String text = value == null ? "" : value;
        StringBuilder sb = new StringBuilder(text);
        while (sb.length() < width) {
            sb.append(' ');
        }
        return sb.toString();
    }
}
