package gui;


import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainContainer;

    public MainWindow() {
        setTitle("SLCAS - Smart Library Automation System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1024, 768);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // Initialization of Panels
        mainContainer.add(new ViewItemsPanel(), "VIEW_ITEMS");
        mainContainer.add(new BorrowPanel(), "BORROW");
        mainContainer.add(new AdminPanel(), "ADMIN");
        mainContainer.add(new SearchSortPanel(), "SEARCH_SORT");

        // Simple Sidebar Navigation using BorderLayout
        JPanel sidebar = new JPanel(new GridLayout(4, 1, 10, 10));
        JButton btnView = new JButton("Catalog");
        JButton btnBorrow = new JButton("Circulation");
        JButton btnAdmin = new JButton("Admin Panel");

        btnView.addActionListener(e -> cardLayout.show(mainContainer, "VIEW_ITEMS"));
        btnBorrow.addActionListener(e -> cardLayout.show(mainContainer, "BORROW"));
        btnAdmin.addActionListener(e -> cardLayout.show(mainContainer, "ADMIN"));

        sidebar.add(btnView);
        sidebar.add(btnBorrow);
        sidebar.add(btnAdmin);

        add(sidebar, BorderLayout.WEST);
        add(mainContainer, BorderLayout.CENTER);

        // Advanced GUI Technique: Status Bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.add(new JLabel("System Ready | Connected to Local File Storage"));
        add(statusBar, BorderLayout.SOUTH);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainWindow().setVisible(true));
    }
}