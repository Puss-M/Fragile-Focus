import com.glassheart.fragilefocus.monitoring.ForegroundObservation;
import java.util.Objects;
public class ForegroundObservationCheck {
    private static void check(String expected, String actual) {
        if (!Objects.equals(expected, actual)) throw new AssertionError(expected + " != " + actual);
    }
    public static void main(String[] args) {
        check("focus", ForegroundObservation.transition(null, "focus", true));
        check("video", ForegroundObservation.transition("focus", "video", true));
        check("video", ForegroundObservation.transition("video", "focus", false));
        check(null, ForegroundObservation.transition("video", "video", false));
        check(null, ForegroundObservation.transition(null, "video", false));
        System.out.println("5 foreground transition cases passed");
    }
}
