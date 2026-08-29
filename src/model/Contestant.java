package model;

public class Contestant {
    public enum Status {
        WAITING("รอผล"),
        ADVANCED("ผ่านเข้ารอบ"),
        ELIMINATED("ไม่ผ่านเข้ารอบ");
        private final String label;
        Status(String label) {
            this.label = label;
        }
        public String getLabel() {
            return label;
        }
    }

    public enum Reason {
        NONE("-"),
        BY_VOTE("ผลปกติจากกรรมการ"),
        BY_GOLDEN_BUZZER("Golden Buzzer");
        private final String label;

        Reason(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final String contestantId;
    private final String name;
    private final String performance;

    private Status status = Status.WAITING;
    private Reason reason = Reason.NONE;
    private Director goldenBuzzerBy = null;

    public Contestant(String contestantId, String name, String performance) {
        this.contestantId = contestantId;
        this.name = name;
        this.performance = performance;
    }

    public String getContestantId() {
        return contestantId;
    }

    public String getName() {
        return name;
    }

    public String getPerformance() {
        return performance;
    }

    public Status getStatus() {
        return status;
    }

    public Reason getReason() {
        return reason;
    }

    public Director getGoldenBuzzerBy() {
        return goldenBuzzerBy;
    }

    public boolean isWaiting() {
        return status == Status.WAITING;
    }

    public boolean isFinalized() {
        return !isWaiting();
    }

    public void advanceByVote() {
        this.status = Status.ADVANCED;
        this.reason = Reason.BY_VOTE;
    }

    public void eliminate() {
        this.status = Status.ELIMINATED;
        this.reason = Reason.BY_VOTE;
    }

    public void advanceByGoldenBuzzer(Director director) {
        this.status = Status.ADVANCED;
        this.reason = Reason.BY_GOLDEN_BUZZER;
        this.goldenBuzzerBy = director;
    }
}
