import controller.ShowControl;
import model.SeedLoader;
import model.Show;
import view.ShowDisplay;

public class Main {
    public static void main(String[] args) {
        String seedPath = args.length > 0 ? args[0] : "seed_data.json";
        try {
            Show show = SeedLoader.load(seedPath);
            ShowDisplay display = new ShowDisplay();
            ShowControl control = new ShowControl(show, display);
            control.run();
        } catch (RuntimeException e) {
            System.err.println("เริ่มโปรแกรมไม่สำเร็จ: " + e.getMessage());
            System.exit(1);
        }
    }
}
