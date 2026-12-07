package freshmart;

import freshmart.ui.login.LoginFrame;
import javax.swing.SwingUtilities;


public class FreshMartGroceryDeliverySystem {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
