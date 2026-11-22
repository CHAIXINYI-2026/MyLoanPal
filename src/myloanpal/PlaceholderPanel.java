package myloanpal;

import java.awt.BorderLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * A temporary page for features that are still being built.
 */
public class PlaceholderPanel extends JPanel {

    public PlaceholderPanel(String feature, String owner) {
        setLayout(new BorderLayout());
        JLabel label = new JLabel("<html><div style='text-align:center'>" + feature
                + "<br>coming soon<br><small>(" + owner + ")</small></div></html>",
                SwingConstants.CENTER);
        add(label, BorderLayout.CENTER);
    }
}