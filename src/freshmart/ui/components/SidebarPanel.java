package freshmart.ui.components;

import freshmart.ui.common.UIConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

public class SidebarPanel extends JPanel {

    private final JPanel menuPanel = new JPanel();

    public SidebarPanel() {
        setLayout(new BorderLayout());
        setBackground(UIConstants.PRIMARY_COLOR);
        setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 0));
        setBorder(new EmptyBorder(20, 12, 20, 12));

        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(menuPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void addMenuItem(String text, Consumer<Void> onClick) {
        JButton button = new JButton(text);
        button.setFont(UIConstants.BUTTON_FONT);
        button.setBackground(UIConstants.WHITE_COLOR);
        button.setForeground(UIConstants.PRIMARY_COLOR);
        button.setFocusPainted(false);
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH - 40, 48));
        button.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        button.addActionListener(e -> onClick.accept(null));

        menuPanel.add(button);
        menuPanel.add(Box.createVerticalStrut(10));
    }
}
