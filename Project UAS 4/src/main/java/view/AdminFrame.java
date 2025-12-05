// ==================== view/AdminFrame.java ====================
package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;

import controller.DatabaseManager;
import model.Booking;
import model.BookingStatus;
import model.Room;
import model.RoomStatus;
import model.User;

public class AdminFrame extends JFrame {
    private User currentUser;
    private DenahPanel denahPanel;
    private DatePicker datePicker;
    private JTable bookingTable;
    private DefaultTableModel tableModel;
    private JLabel currentDateLabel;
    private JLabel pendingCountLabel;

    public AdminFrame(User user) {
        this.currentUser = user;
        
        setTitle("Booking Kelas FATISDA - Admin");
        setSize(UIConstants.WINDOW_WIDTH, UIConstants.WINDOW_HEIGHT);
        setMinimumSize(new Dimension(UIConstants.MIN_WIDTH, UIConstants.MIN_HEIGHT));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Modern Header
        JPanel headerPanel = createModernHeader();
        add(headerPanel, BorderLayout.NORTH);

        // Modern Tabbed Pane
        JTabbedPane tabbedPane = createModernTabbedPane();

        // Tab 1: Denah
        JPanel denahTab = createModernDenahTab();
        tabbedPane.addTab("  📋 Denah & Jadwal  ", denahTab);

        // Tab 2: Ajuan Peminjaman
        JPanel ajuanTab = createModernAjuanTab();
        tabbedPane.addTab("  📝 Ajuan Peminjaman  ", ajuanTab);

        add(tabbedPane, BorderLayout.CENTER);

        // Load initial data
        refreshBookingTable();
        updateDenah();
    }

    private JPanel createModernHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(15, 23, 42)); // slate-900
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        // Left side
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Admin Panel");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Kelola Jadwal & Persetujuan Peminjaman");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(148, 163, 184));

        leftPanel.add(titleLabel);
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(subtitleLabel);
        
        panel.add(leftPanel, BorderLayout.WEST);

        // Right side
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        rightPanel.setOpaque(false);

        // Admin badge
        JPanel adminBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        adminBadge.setBackground(new Color(30, 41, 59));
        adminBadge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
            new EmptyBorder(0, 8, 0, 8)
        ));
        
        JLabel userIcon = new JLabel("👨‍💼");
        userIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        
        JLabel userLabel = new JLabel(currentUser.getFullname());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(new Color(226, 232, 240));
        
        adminBadge.add(userIcon);
        adminBadge.add(userLabel);
        rightPanel.add(adminBadge);

        // Logout button
        JButton logoutButton = createModernButton("Logout", new Color(239, 68, 68), new Color(220, 38, 38));
        logoutButton.addActionListener(e -> handleLogout());
        rightPanel.add(logoutButton);

        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private JTabbedPane createModernTabbedPane() {
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(Color.WHITE);
        tabbedPane.setBorder(null);
        return tabbedPane;
    }

    private JPanel createModernDenahTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 250, 252));

        // Main panel without split pane
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(new Color(248, 250, 252));

        // Left: Denah
        JPanel denahContainer = createModernDenahPanel();
        mainPanel.add(denahContainer, BorderLayout.CENTER);

        // Right: Fixed Control Panel
        JPanel controlPanel = createModernDenahControlPanel();
        controlPanel.setPreferredSize(new Dimension(380, 0));
        mainPanel.add(controlPanel, BorderLayout.EAST);

        panel.add(mainPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createModernDenahPanel() {
        JPanel container = new JPanel(new BorderLayout(0, 15));
        container.setBackground(new Color(248, 250, 252));
        container.setBorder(new EmptyBorder(25, 25, 25, 10));

        // Header card
        JPanel headerCard = new JPanel(new BorderLayout(15, 0));
        headerCard.setBackground(Color.WHITE);
        headerCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            new EmptyBorder(15, 20, 15, 20)
        ));
        
        JLabel headerIcon = new JLabel("📅");
        headerIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        
        currentDateLabel = new JLabel("Denah Ruangan - " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));
        currentDateLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        currentDateLabel.setForeground(new Color(15, 23, 42));
        
        headerCard.add(headerIcon, BorderLayout.WEST);
        headerCard.add(currentDateLabel, BorderLayout.CENTER);
        
        container.add(headerCard, BorderLayout.NORTH);

        // Denah
        denahPanel = new DenahPanel();
        denahPanel.setRoomClickListener(this::handleAdminRoomClick);
        denahPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        
        JScrollPane denahScroll = new JScrollPane(denahPanel);
        denahScroll.setBorder(null);
        denahScroll.setBackground(Color.WHITE);
        
        container.add(denahScroll, BorderLayout.CENTER);

        return container;
    }

    private JPanel createModernDenahControlPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 15, 25, 25));

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);

        // Title
        JLabel titleLabel = new JLabel("Filter Denah");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(15, 23, 42));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(titleLabel);
        
        contentPanel.add(Box.createVerticalStrut(8));
        
        JLabel descLabel = new JLabel("Pilih tanggal untuk melihat jadwal");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        descLabel.setForeground(new Color(100, 116, 139));
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(descLabel);
        
        contentPanel.add(Box.createVerticalStrut(25));

        // Date picker card
        JPanel dateCard = createModernCard();
        dateCard.setLayout(new BorderLayout(10, 10));
        dateCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        
        JLabel dateIcon = new JLabel("📆");
        dateIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        
        DatePickerSettings dateSettings = new DatePickerSettings();
        dateSettings.setFormatForDatesCommonEra("dd MMMM yyyy");
        dateSettings.setAllowEmptyDates(false);
        datePicker = new DatePicker(dateSettings);
        datePicker.setDate(LocalDate.now());
        datePicker.getComponentDateTextField().setFont(new Font("Segoe UI", Font.PLAIN, 14));
        datePicker.getComponentDateTextField().setPreferredSize(new Dimension(200, 40));
        
        dateCard.add(dateIcon, BorderLayout.WEST);
        dateCard.add(datePicker, BorderLayout.CENTER);
        
        contentPanel.add(dateCard);
        contentPanel.add(Box.createVerticalStrut(20));

        // Update button
        JButton updateButton = createModernButton("Perbarui Denah", new Color(59, 130, 246), new Color(37, 99, 235));
        updateButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        updateButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        updateButton.addActionListener(e -> updateDenah());
        contentPanel.add(updateButton);

        contentPanel.add(Box.createVerticalStrut(25));

        // Info card
        JPanel infoCard = createModernCard();
        infoCard.setBackground(new Color(239, 246, 255));
        infoCard.setLayout(new BorderLayout(12, 0));
        infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        
        JLabel infoIcon = new JLabel("ℹ️");
        infoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        infoIcon.setVerticalAlignment(SwingConstants.TOP);
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        JLabel infoTitle = new JLabel("Kelola Jadwal");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoTitle.setForeground(new Color(30, 64, 175));
        
        String[] steps = {
            "• Klik ruangan untuk melihat jadwal",
            "• Pilih sesi yang tersedia",
            "• Input jadwal baru langsung",
            "• Jadwal otomatis disetujui"
        };
        
        textPanel.add(infoTitle);
        textPanel.add(Box.createVerticalStrut(10));
        
        for (String step : steps) {
            JLabel stepLabel = new JLabel(step);
            stepLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            stepLabel.setForeground(new Color(30, 58, 138));
            stepLabel.setBorder(new EmptyBorder(3, 0, 3, 0));
            textPanel.add(stepLabel);
        }
        
        infoCard.add(infoIcon, BorderLayout.WEST);
        infoCard.add(textPanel, BorderLayout.CENTER);
        
        contentPanel.add(infoCard);

        panel.add(contentPanel, BorderLayout.NORTH);

        return panel;
    }

    private JPanel createModernAjuanTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 250, 252));
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header with pending count
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            new EmptyBorder(20, 25, 20, 25)
        ));
        
        JLabel titleLabel = new JLabel("Ajuan Peminjaman");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(15, 23, 42));
        
        pendingCountLabel = new JLabel();
        pendingCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pendingCountLabel.setForeground(Color.WHITE);
        pendingCountLabel.setOpaque(true);
        pendingCountLabel.setBackground(new Color(234, 179, 8));
        pendingCountLabel.setBorder(new EmptyBorder(6, 12, 6, 12));
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(pendingCountLabel, BorderLayout.EAST);
        
        panel.add(headerPanel, BorderLayout.NORTH);

        // Table card
        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(Color.WHITE);
        tableCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));

        String[] columns = {"ID", "Ruangan", "Tanggal", "Jam", "Keperluan", "Peminjam", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookingTable = new JTable(tableModel);
        bookingTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bookingTable.setRowHeight(40);
        bookingTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        bookingTable.getTableHeader().setBackground(new Color(248, 250, 252));
        bookingTable.getTableHeader().setForeground(new Color(15, 23, 42));
        bookingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingTable.setSelectionBackground(new Color(219, 234, 254));
        bookingTable.setSelectionForeground(new Color(15, 23, 42));
        bookingTable.setShowVerticalLines(false);
        bookingTable.setIntercellSpacing(new Dimension(10, 10));

        JScrollPane scrollPane = new JScrollPane(bookingTable);
        scrollPane.setBorder(null);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        panel.add(tableCard, BorderLayout.CENTER);

        // Action buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 20));
        buttonPanel.setBackground(new Color(248, 250, 252));

        JButton refreshButton = createModernButton("🔄 Refresh", new Color(100, 116, 139), new Color(71, 85, 105));
        refreshButton.addActionListener(e -> refreshBookingTable());
        buttonPanel.add(refreshButton);

        JButton approveButton = createModernButton("✓ Setujui", new Color(34, 197, 94), new Color(22, 163, 74));
        approveButton.addActionListener(e -> handleApprove());
        buttonPanel.add(approveButton);

        JButton rejectButton = createModernButton("✕ Tolak", new Color(239, 68, 68), new Color(220, 38, 38));
        rejectButton.addActionListener(e -> handleReject());
        buttonPanel.add(rejectButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createModernCard() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        return card;
    }

    private JButton createModernButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(130, 40));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }

    private void updateDenah() {
        LocalDate date = datePicker.getDate();

        if (date == null) {
            showModernError("Tanggal harus diisi!");
            return;
        }

        currentDateLabel.setText("Denah Ruangan - " + date.format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));

        LocalTime startTime = LocalTime.of(7, 0);
        LocalTime endTime = LocalTime.of(18, 0);
        
        denahPanel.setDateTime(date, startTime, endTime);
    }

    private void handleAdminRoomClick(Room room, RoomStatus status) {
        LocalDate date = datePicker.getDate();

        if (date == null) {
            showModernInfo("Silakan pilih tanggal terlebih dahulu!");
            return;
        }

        LocalTime dummyStart = LocalTime.of(9, 0);
        LocalTime dummyEnd = LocalTime.of(10, 0);
        
        RoomScheduleDialog scheduleDialog = new RoomScheduleDialog(this, room, date, dummyStart, dummyEnd, true);
        scheduleDialog.setVisible(true);
        
        if (scheduleDialog.isScheduleSelected()) {
            LocalTime selectedStart = scheduleDialog.getSelectedStartTime();
            LocalTime selectedEnd = scheduleDialog.getSelectedEndTime();
            
            BookingFormDialog dialog = new BookingFormDialog(this, room, date, selectedStart, selectedEnd, true);
            dialog.setVisible(true);
            
            if (dialog.isSubmitted()) {
                updateDenah();
                refreshBookingTable();
            }
        }
    }

    private void refreshBookingTable() {
        tableModel.setRowCount(0);
        List<Booking> bookings = DatabaseManager.getPendingBookings();
        
        pendingCountLabel.setText("  " + bookings.size() + " Pending  ");
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        for (Booking booking : bookings) {
            String roomName = DatabaseManager.getRoomName(booking.getRoomId());
            String dateStr = booking.getDate().format(dateFormatter);
            String timeStr = booking.getStartTime().format(timeFormatter) + " - " + 
                           booking.getEndTime().format(timeFormatter);

            tableModel.addRow(new Object[]{
                booking.getId(),
                roomName,
                dateStr,
                timeStr,
                booking.getPurpose(),
                booking.getBorrower(),
                booking.getStatus().toString()
            });
        }
    }

    private void handleApprove() {
        int selectedRow = bookingTable.getSelectedRow();
        if (selectedRow == -1) {
            showModernInfo("Silakan pilih ajuan yang akan disetujui!");
            return;
        }

        int bookingId = (int) tableModel.getValueAt(selectedRow, 0);
        String roomName = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Setujui peminjaman untuk " + roomName + "?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            DatabaseManager.updateBookingStatus(bookingId, BookingStatus.APPROVED);
            showModernSuccess("Peminjaman berhasil disetujui!");
            refreshBookingTable();
            updateDenah();
        }
    }

    private void handleReject() {
        int selectedRow = bookingTable.getSelectedRow();
        if (selectedRow == -1) {
            showModernInfo("Silakan pilih ajuan yang akan ditolak!");
            return;
        }

        int bookingId = (int) tableModel.getValueAt(selectedRow, 0);
        String roomName = (String) tableModel.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Tolak peminjaman untuk " + roomName + "?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            DatabaseManager.updateBookingStatus(bookingId, BookingStatus.REJECTED);
            showModernSuccess("Peminjaman berhasil ditolak!");
            refreshBookingTable();
            updateDenah();
        }
    }

    private void showModernError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showModernInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showModernSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Sukses", JOptionPane.INFORMATION_MESSAGE);
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Apakah Anda yakin ingin logout?",
            "Konfirmasi Logout",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }
}