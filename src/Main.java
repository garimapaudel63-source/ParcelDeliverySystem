import controller.AuthController;
import javax.swing.SwingUtilities;
import model.ParcelRepository;
import view.LoginFrame;
import view.UiTheme;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UiTheme.apply();
            ParcelRepository repository = new ParcelRepository();
            AuthController authController = new AuthController();
            LoginFrame loginFrame = new LoginFrame(authController, repository);
            loginFrame.setVisible(true);
        });
    }
}
