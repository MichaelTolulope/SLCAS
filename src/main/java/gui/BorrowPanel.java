package gui;


import controller.BorrowController;
import model.UserAccount;
import javax.swing.*;
import java.awt.*;

public class BorrowPanel extends JPanel {
    private final JTextField txtUserId, txtItemId, txtDays;
    private final JTextArea txtOutputConsole;
    private final BorrowController borrowController = new BorrowController();

    public BorrowPanel() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Circulation Transactions"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("User ID:"), gbc);
        gbc.gridx = 1; txtUserId = new JTextField(15); formPanel.add(txtUserId, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Item ID:"), gbc);
        gbc.gridx = 1; txtItemId = new JTextField(15); formPanel.add(txtItemId, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Days Kept (Returns Only):"), gbc);
        gbc.gridx = 1; txtDays = new JTextField("14", 15); formPanel.add(txtDays, gbc);

        JPanel btnActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnBorrow = new JButton("Checkout Item");
        JButton btnReturn = new JButton("Process Return");
        btnActions.add(btnBorrow);
        btnActions.add(btnReturn);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        formPanel.add(btnActions, gbc);
        add(formPanel, BorderLayout.NORTH);

        txtOutputConsole = new JTextArea();
        txtOutputConsole.setEditable(false);
        txtOutputConsole.setBackground(new Color(245, 245, 245));
        add(new JScrollPane(txtOutputConsole), BorderLayout.CENTER);

        // Operational Actions Wireframes
        btnBorrow.addActionListener(e -> executeBorrowTransaction());
        btnReturn.addActionListener(e -> executeReturnTransaction());
    }

    private void executeBorrowTransaction() {
        String uid = txtUserId.getText().trim();
        String iid = txtItemId.getText().trim();

        if (uid.isEmpty() || iid.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fields cannot be blank.", "Input Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        UserAccount user = new UserAccount(uid, "Student Profile: " + uid, "student@university.edu");
        String outputMessage = borrowController.processBorrow(user, iid);
        txtOutputConsole.append("[BORROW LOG] " + outputMessage + "\n");
    }

    private void executeReturnTransaction() {
        String uid = txtUserId.getText().trim();
        String iid = txtItemId.getText().trim();
        int days;

        try {
            days = Integer.parseInt(txtDays.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Days metric must contain whole numerical digits.", "Parsing Defect", JOptionPane.ERROR_MESSAGE);
            return;
        }

        UserAccount user = new UserAccount(uid, "Student Profile: " + uid, "student@university.edu");
        String outputMessage = borrowController.processReturn(user, iid, days);
        txtOutputConsole.append("[RETURN LOG] " + outputMessage + "\n");
    }
}