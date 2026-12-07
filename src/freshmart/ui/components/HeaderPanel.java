package freshmart.ui.components;

import freshmart.ui.common.UIConstants;
import java.awt.Component;
import java.awt.Dimension;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;


public class HeaderPanel extends JPanel {

    public HeaderPanel() {
        this("Grocery Delivery System");
    }

    public HeaderPanel(String subtitle) {
        setBackground(UIConstants.PRIMARY_COLOR);
        setPreferredSize(new Dimension(UIConstants.WINDOW_WIDTH, UIConstants.HEADER_HEIGHT));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("FreshMart");
        titleLabel.setFont(UIConstants.TITLE_FONT);
        titleLabel.setForeground(UIConstants.WHITE_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(UIConstants.SUBTITLE_FONT);
        subtitleLabel.setForeground(UIConstants.WHITE_COLOR);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(Box.createVerticalStrut(24));
        add(titleLabel);
        add(Box.createVerticalStrut(6));
        add(subtitleLabel);
    }
}
