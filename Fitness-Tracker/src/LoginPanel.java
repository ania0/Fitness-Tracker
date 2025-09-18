import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class LoginPanel extends JPanel {
    private FitnessTrackerDatabase database;
    private FitnessTrackerGUI mainApp;

    public LoginPanel(FitnessTrackerDatabase database, FitnessTrackerGUI mainApp) {
        this.database = database;
        this.mainApp = mainApp;
        initialize();
    }

    private void initialize() {
        setLayout(new GridLayout(3, 2));

        JLabel lblUsername = new JLabel("Nazwa użytkownika:");
        JTextField txtUsername = new JTextField();
        JLabel lblEmail = new JLabel("Adres email:");
        JTextField txtEmail = new JTextField();

        JButton btnLogin = new JButton("Zaloguj się");
        JButton btnCreateAccount = new JButton("Stwórz konto");

        btnLogin.addActionListener((ActionEvent e) -> {
            String username = txtUsername.getText();
            String email = txtEmail.getText();
            if (database.loginUser(username,email)) {
                mainApp.setLoggedInUser(username);
            } else {
                JOptionPane.showMessageDialog(this, "Nie udało się zalogować");
            }
        });

        btnCreateAccount.addActionListener((ActionEvent e) -> {
            String username = txtUsername.getText();
            String email = txtEmail.getText();
            if (database.createUser(username,email)) {
                JOptionPane.showMessageDialog(this, "Stworzono konto. Zaloguj się");
            } else {
                JOptionPane.showMessageDialog(this, "Nie udalo się stworyć konta");
            }
        });

        add(lblUsername);
        add(txtUsername);
        add(lblEmail);
        add(txtEmail);
        add(btnLogin);
        add(btnCreateAccount);
    }
}
