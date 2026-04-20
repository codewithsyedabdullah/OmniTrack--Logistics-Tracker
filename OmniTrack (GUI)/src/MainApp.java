import gui.MainWindow;
import javax.swing.*;

// ============================================================
// CONCEPT: PROGRAM ENTRY POINT for the GUI version
// SwingUtilities.invokeLater() ensures the entire GUI is created
// on the Event Dispatch Thread (EDT) -- the ONE thread Swing uses.
// Creating Swing components off the EDT causes random visual bugs.
//
// CONCEPT: LOOK AND FEEL (LAF)
// Java Swing lets you change the visual style of ALL components
// at once using UIManager.setLookAndFeel(). "Nimbus" is a modern
// built-in theme that looks much better than the old gray "Metal" default.
// We loop through installed themes to find Nimbus; if not found,
// we silently fall back to the system default.
// ============================================================
public class MainApp {

    public static void main(String[] args) {

        // CONCEPT: TRY-CATCH -- Nimbus might not be installed on every JRE
        try {
            // CONCEPT: FOR-EACH LOOP -- iterate all installed Look & Feels
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break; // Found it -- stop looping
                }
            }
        } catch (Exception e) {
            // Fall back to system default silently -- not a fatal error
            System.out.println("[Info] Nimbus LAF not found, using system default.");
        }

        // CONCEPT: LAMBDA EXPRESSION used with Runnable interface
        // invokeLater takes a Runnable; we provide it as a lambda.
        // () -> { ... } is equivalent to: new Runnable() { public void run() { ... } }
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true); // Make the JFrame appear on screen
        });
    }
}
