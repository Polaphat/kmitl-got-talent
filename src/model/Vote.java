package model;

public class Vote {

    public enum Result {
        PASS("ผ่าน"),
        FAIL("ไม่ผ่าน");

        private final String label;

        Result(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private final Director director;
    private final Contestant contestant;
    private final Result result;

    public Vote(Director director, Contestant contestant, Result result) {
        this.director = director;
        this.contestant = contestant;
        this.result = result;
    }

    public Director getDirector() {
        return director;
    }

    public Contestant getContestant() {
        return contestant;
    }

    public Result getResult() {
        return result;
    }

    /** ใช้ตอนนับคะแนนเพื่อสรุปผลตาม R3 */
    public boolean isPass() {
        return result == Result.PASS;
    }
}
