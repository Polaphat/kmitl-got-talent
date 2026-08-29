package controller;
import model.Director;
import model.Show;
import model.Vote;
import view.ShowDisplay;

public class ShowControl {
    private final Show show;
    private final ShowDisplay display;
    private Director currentDirector;

    public ShowControl(Show show, ShowDisplay display) {
        this.show = show;
        this.display = display;
    }

    public void run() {
        display.displayWelcome(show.getTotalDirectors(), Show.PASS_THRESHOLD);
        selectDirector();
        boolean running = true;
        while (running) {
            display.displayMainMenu(currentDirector);
            int choice = display.askMenuChoice();
            switch (choice) {
                case 1:
                    showContestants();
                    break;
                case 2:
                    showContestantDetail();
                    break;
                case 3:
                    doVote();
                    break;
                case 4:
                    doGoldenBuzzer();
                    break;
                case 5:
                    showSummary();
                    break;
                case 6:
                    selectDirector();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    display.displayError("E_MENU", "ไม่มีเมนูหมายเลขนี้ กรุณาเลือกใหม่");
            }
        }
        display.displayGoodbye();
    }

    public void selectDirector() {
        display.displayDirectors(show.getDirectors());
        String directorId = display.askDirectorId();
        try {
            currentDirector = show.findDirector(directorId);
            display.displaySuccess("ใช้งานในฐานะกรรมการ " + currentDirector.getDirectorId()
                    + " " + currentDirector.getName());
        } catch (Show.RuleViolation e) {
            display.displayError(e.getCode(), e.getMessage());
        }
    }

    public void showContestants() {
        display.displayContestants(show.getContestants());
    }

    public void showContestantDetail() {
        display.displayContestants(show.getContestants());
        String contestantId = display.askContestantId();
        try {
            display.displayContestantDetail(show.getContestantRow(contestantId));
        } catch (Show.RuleViolation e) {
            display.displayError(e.getCode(), e.getMessage());
        }
    }

    public void doVote() {
        if (!requireDirector()) {
            return;
        }
        display.displayContestantNames(show.getContestants());
        String contestantId = display.askContestantId();
        Vote.Result result = display.askVoteResult();
        if (result == null) {
            display.displayError("E_INVALID_INPUT", "เลือก 1 (ผ่าน) หรือ 2 (ไม่ผ่าน) เท่านั้น");
            return;
        }
        try {
            show.vote(currentDirector.getDirectorId(), contestantId, result);
            display.displaySuccess("บันทึกสำเร็จ");
        } catch (Show.RuleViolation e) {
            display.displayError(e.getCode(), e.getMessage());
        }
    }

    public void doGoldenBuzzer() {
        if (!requireDirector()) {
            return;
        }
        display.displayContestants(show.getContestants());
        String contestantId = display.askContestantId();
        try {
            Show.ContestantRow row = show.goldenBuzzer(currentDirector.getDirectorId(), contestantId);
            display.displaySuccess("Golden Buzzer! " + row.getContestantId() + " " + row.getName()+ " ผ่านเข้ารอบทันที");
            display.displayContestantDetail(row);
        } catch (Show.RuleViolation e) {
            display.displayError(e.getCode(), e.getMessage());
        }
    }

    public void showSummary() {
        display.displaySummary(show.getSummary());
    }

    private boolean requireDirector() {
        if (currentDirector == null) {
            display.displayError("E_NO_DIRECTOR", "ยังไม่ได้เลือกกรรมการที่ใช้งาน กรุณาเลือกที่เมนู 6");
            return false;
        }
        return true;
    }
}
