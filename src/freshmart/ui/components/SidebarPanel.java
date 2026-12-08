package freshmart.ui.components;

import freshmart.ui.common.UIConstants;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;


public class SidebarPanel extends JPanel {

    public SidebarPanel() {
        setLayout(new GridLayout(0, 1, 0, 10));
        setBackground(UIConstants.PRIMARY_COLOR);
        setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 0));
        setBorder(new EmptyBorder(20, 15, 20, 15));
    }

    public void addMenuItem(String text, Consumer<Void> onClick) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.BUTTON_FONT);
        button.setBackground(UIConstants.WHITE_COLOR);
        button.setForeground(UIConstants.PRIMARY_COLOR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        button.addActionListener(e -> onClick.accept(null));
        add(button);
    }
}
