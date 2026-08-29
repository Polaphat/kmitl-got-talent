package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Show {
    public static final int PASS_THRESHOLD = 3;
    public static class RuleViolation extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private final String code;

        public RuleViolation(String code, String message) {
            super(message);
            this.code = code;
        }

        public String getCode() {
            return code;
        }
    }
    public static class ContestantRow {

        private final String contestantId;
        private final String name;
        private final String performance;
        private final Contestant.Status status;
        private final Contestant.Reason reason;
        private final int passCount;
        private final int failCount;
        private final String goldenBuzzerById;
        private final String goldenBuzzerByName;
        private final int totalDirectors;

        ContestantRow(String contestantId, String name, String performance,
                      Contestant.Status status, Contestant.Reason reason,
                      int passCount, int failCount,
                      String goldenBuzzerById, String goldenBuzzerByName,
                      int totalDirectors) {
            this.contestantId = contestantId;
            this.name = name;
            this.performance = performance;
            this.status = status;
            this.reason = reason;
            this.passCount = passCount;
            this.failCount = failCount;
            this.goldenBuzzerById = goldenBuzzerById;
            this.goldenBuzzerByName = goldenBuzzerByName;
            this.totalDirectors = totalDirectors;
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

        public Contestant.Status getStatus() {
            return status;
        }

        public Contestant.Reason getReason() {
            return reason;
        }

        public int getPassCount() {
            return passCount;
        }

        public int getFailCount() {
            return failCount;
        }

        public int getVoteCount() {
            return passCount + failCount;
        }

        public int getPendingCount() {
            return totalDirectors - getVoteCount();
        }

        public boolean isByGoldenBuzzer() {
            return reason == Contestant.Reason.BY_GOLDEN_BUZZER;
        }

        public String getGoldenBuzzerById() {
            return goldenBuzzerById;
        }

        public String getGoldenBuzzerByName() {
            return goldenBuzzerByName;
        }
    }
    public static class Summary {

        private final List<ContestantRow> waiting = new ArrayList<ContestantRow>();
        private final List<ContestantRow> advanced = new ArrayList<ContestantRow>();
        private final List<ContestantRow> eliminated = new ArrayList<ContestantRow>();

        void add(ContestantRow row) {
            switch (row.getStatus()) {
                case WAITING:
                    waiting.add(row);
                    break;
                case ADVANCED:
                    advanced.add(row);
                    break;
                case ELIMINATED:
                    eliminated.add(row);
                    break;
                default:
                    break;
            }
        }

        public List<ContestantRow> getWaiting() {
            return Collections.unmodifiableList(waiting);
        }

        public List<ContestantRow> getAdvanced() {
            return Collections.unmodifiableList(advanced);
        }

        public List<ContestantRow> getEliminated() {
            return Collections.unmodifiableList(eliminated);
        }
    }
    private final Map<String, Director> directors = new LinkedHashMap<String, Director>();
    private final Map<String, Contestant> contestants = new LinkedHashMap<String, Contestant>();
    private final List<Vote> votes = new ArrayList<Vote>();

    public void addDirector(Director director) {
        directors.put(director.getDirectorId(), director);
    }

    public void addContestant(Contestant contestant) {
        contestants.put(contestant.getContestantId(), contestant);
    }

    public int getTotalDirectors() {
        return directors.size();
    }

    public List<Director> getDirectors() {
        return new ArrayList<Director>(directors.values());
    }

    public List<ContestantRow> getContestants() {
        List<ContestantRow> rows = new ArrayList<ContestantRow>();
        for (Contestant contestant : contestants.values()) {
            rows.add(toRow(contestant));
        }
        return rows;
    }

    public ContestantRow getContestantRow(String contestantId) {
        return toRow(findContestant(contestantId));
    }
    public ContestantRow vote(String directorId, String contestantId, Vote.Result result) {
        Director director = findDirector(directorId);
        Contestant contestant = findContestant(contestantId);

        if (result == null) {
            throw new RuleViolation("E_INVALID_RESULT",
                    "ต้องระบุผลเป็น \"ผ่าน\" หรือ \"ไม่ผ่าน\" เท่านั้น");
        }

        if (contestant.isFinalized()) {
            throw new RuleViolation("E_ALREADY_FINALIZED",
                    "ผู้เข้าแข่งขัน " + contestant.getContestantId() + " " + contestant.getName()
                            + " สรุปผลเป็น \"" + contestant.getStatus().getLabel() + "\" ไปแล้ว จึงให้ผลเพิ่มไม่ได้");
        }

        if (hasVoted(director, contestant)) {
            throw new RuleViolation("E_DUPLICATE_VOTE",
                    "กรรมการ " + director.getDirectorId() + " " + director.getName()
                            + " ให้ผลปกติแก่ " + contestant.getContestantId() + " ไปแล้ว ให้ซ้ำไม่ได้");
        }

        votes.add(new Vote(director, contestant, result));
        finalizeIfComplete(contestant);
        return toRow(contestant);
    }
    public ContestantRow goldenBuzzer(String directorId, String contestantId) {
        Director director = findDirector(directorId);
        Contestant contestant = findContestant(contestantId);

        if (!director.hasGoldenBuzzer()) {
            Contestant target = director.getGoldenBuzzerTarget();
            throw new RuleViolation("E_BUZZER_ALREADY_USED",
                    "กรรมการ " + director.getDirectorId() + " " + director.getName()
                            + " ใช้ Golden Buzzer ไปแล้วกับ "
                            + (target == null ? "ผู้เข้าแข่งขันคนอื่น" : target.getContestantId() + " " + target.getName())
                            + " (ใช้ได้คนละ 1 ครั้ง)");
        }

        if (contestant.isFinalized()) {
            throw new RuleViolation("E_ALREADY_FINALIZED",
                    "ผู้เข้าแข่งขัน " + contestant.getContestantId() + " " + contestant.getName()
                            + " สรุปผลเป็น \"" + contestant.getStatus().getLabel() + "\" ไปแล้ว จึงใช้ Golden Buzzer ไม่ได้");
        }

        if (hasVoted(director, contestant)) {
            throw new RuleViolation("E_DIRECTOR_ALREADY_VOTED",
                    "กรรมการ " + director.getDirectorId() + " " + director.getName()
                            + " ให้ผลปกติแก่ " + contestant.getContestantId()
                            + " ไปแล้ว จึงใช้ Golden Buzzer กับคนนี้ไม่ได้");
        }

        director.useGoldenBuzzer(contestant);
        contestant.advanceByGoldenBuzzer(director);
        return toRow(contestant);
    }
    public Summary getSummary() {
        Summary summary = new Summary();
        for (Contestant contestant : contestants.values()) {
            summary.add(toRow(contestant));
        }
        return summary;
    }
    private void finalizeIfComplete(Contestant contestant) {
        List<Vote> given = votesOf(contestant);
        if (given.size() < getTotalDirectors()) {
            return;
        }
        if (countPass(given) >= PASS_THRESHOLD) {
            contestant.advanceByVote();
        } else {
            contestant.eliminate();
        }
    }

    public boolean hasVoted(Director director, Contestant contestant) {
        for (Vote vote : votes) {
            if (vote.getDirector() == director && vote.getContestant() == contestant) {
                return true;
            }
        }
        return false;
    }

    public List<Vote> votesOf(Contestant contestant) {
        List<Vote> given = new ArrayList<Vote>();
        for (Vote vote : votes) {
            if (vote.getContestant() == contestant) {
                given.add(vote);
            }
        }
        return given;
    }

    private int countPass(List<Vote> given) {
        int count = 0;
        for (Vote vote : given) {
            if (vote.isPass()) {
                count++;
            }
        }
        return count;
    }

    public Director findDirector(String directorId) {
        Director director = directors.get(normalize(directorId));
        if (director == null) {
            throw new RuleViolation("E_DIRECTOR_NOT_FOUND",
                    "ไม่พบกรรมการรหัส \"" + directorId + "\"");
        }
        return director;
    }

    public Contestant findContestant(String contestantId) {
        Contestant contestant = contestants.get(normalize(contestantId));
        if (contestant == null) {
            throw new RuleViolation("E_CONTESTANT_NOT_FOUND",
                    "ไม่พบผู้เข้าแข่งขันรหัส \"" + contestantId + "\"");
        }
        return contestant;
    }

    private String normalize(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }

    private ContestantRow toRow(Contestant contestant) {
        List<Vote> given = votesOf(contestant);
        int pass = countPass(given);
        int fail = given.size() - pass;
        Director buzzer = contestant.getGoldenBuzzerBy();
        return new ContestantRow(
                contestant.getContestantId(),
                contestant.getName(),
                contestant.getPerformance(),
                contestant.getStatus(),
                contestant.getReason(),
                pass,
                fail,
                buzzer == null ? null : buzzer.getDirectorId(),
                buzzer == null ? null : buzzer.getName(),
                getTotalDirectors());
    }
}
