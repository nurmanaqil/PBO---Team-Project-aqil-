// ==================== view/MahasiswaFrame.java ====================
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

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;

import model.Room;
import model.RoomStatus;
import model.User;

public class MahasiswaFrame extends JFrame {
    private User currentUser;
    private DenahPanel denahPanel;
    private DatePicker datePicker;
    private JLabel currentDateLabel;

    public MahasiswaFrame(User user) {
        this.currentUser = user;
        
        setTitle("Booking Kelas FATISDA");
        setSize(UIConstants.WINDOW_WIDTH, UIConstants.WINDOW_HEIGHT);
        setMinimumSize(new Dimension(UIConstants.MIN_WIDTH, UIConstants.MIN_HEIGHT));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Header with gradient effect
        JPanel headerPanel = createModernHeader();
        add(headerPanel, BorderLayout.NORTH);

        // Main Content - Fixed Layout (No Split Pane)
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(new Color(248, 250, 252));

        // Left: Denah (takes most space)
        JPanel denahContainer = createModernDenahPanel();
        mainPanel.add(denahContainer, BorderLayout.CENTER);

        // Right: Fixed Control Panel (always visible)
        JPanel controlPanel = createModernControlPanel();
        controlPanel.setPreferredSize(new Dimension(380, 0)); // Fixed width
        mainPanel.add(controlPanel, BorderLayout.EAST);

        add(mainPanel, BorderLayout.CENTER);
        
        // Initialize with today's date
        updateDenah();
    }

    private JPanel createModernHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(15, 23, 42)); // slate-900
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));

        // Left side - Title and subtitle
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Booking Ruangan");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Sistem Peminjaman Kelas FATISDA");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(148, 163, 184)); // slate-400

        leftPanel.add(titleLabel);
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(subtitleLabel);
        
        panel.add(leftPanel, BorderLayout.WEST);

        // Right side - User info and logout
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        rightPanel.setOpaque(false);

        // User badge
        JPanel userBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        userBadge.setBackground(new Color(30, 41, 59)); // slate-800
        userBadge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
            new EmptyBorder(0, 8, 0, 8)
        ));
        
        JLabel userIcon = new JLabel("👤");
        userIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        
        JLabel userLabel = new JLabel(currentUser.getFullname());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(new Color(226, 232, 240)); // slate-200
        
        userBadge.add(userIcon);
        userBadge.add(userLabel);
        rightPanel.add(userBadge);

        // Modern logout button
        JButton logoutButton = createModernButton("Logout", new Color(239, 68, 68), new Color(220, 38, 38));
        logoutButton.addActionListener(e -> handleLogout());
        rightPanel.add(logoutButton);

        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private JPanel createModernDenahPanel() {
        JPanel container = new JPanel(new BorderLayout(0, 15));
        container.setBackground(new Color(248, 250, 252)); // slate-50
        container.setBorder(new EmptyBorder(25, 25, 25, 10));

        // Card header with date info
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

        // Denah panel with shadow effect
        denahPanel = new DenahPanel();
        denahPanel.setRoomClickListener(this::handleRoomClick);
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

    private JPanel createModernControlPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(25, 15, 25, 25));

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(Color.WHITE);

        // Title section
        JLabel titleLabel = new JLabel("Pilih Tanggal");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(15, 23, 42));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(titleLabel);
        
        contentPanel.add(Box.createVerticalStrut(8));
        
        JLabel descLabel = new JLabel("Pilih tanggal untuk melihat ketersediaan ruangan");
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

        // Instructions card
        JPanel instructionsCard = createModernCard();
        instructionsCard.setBackground(new Color(239, 246, 255)); // blue-50
        instructionsCard.setLayout(new BorderLayout(12, 0));
        instructionsCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        instructionsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        
        JLabel infoIcon = new JLabel("💡");
        infoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        infoIcon.setVerticalAlignment(SwingConstants.TOP);
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        
        JLabel infoTitle = new JLabel("Cara Peminjaman");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        infoTitle.setForeground(new Color(30, 64, 175)); // blue-800
        
        String[] steps = {
            "1. Pilih tanggal peminjaman",
            "2. Klik tombol 'Perbarui Denah'",
            "3. Pilih ruangan yang diinginkan",
            "4. Klik sesi hijau yang tersedia",
            "5. Isi form peminjaman"
        };
        
        textPanel.add(infoTitle);
        textPanel.add(Box.createVerticalStrut(10));
        
        for (String step : steps) {
            JLabel stepLabel = new JLabel(step);
            stepLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            stepLabel.setForeground(new Color(30, 58, 138)); // blue-900
            stepLabel.setBorder(new EmptyBorder(3, 0, 3, 0));
            textPanel.add(stepLabel);
        }
        
        instructionsCard.add(infoIcon, BorderLayout.WEST);
        instructionsCard.add(textPanel, BorderLayout.CENTER);
        
        contentPanel.add(instructionsCard);
        contentPanel.add(Box.createVerticalStrut(20));

        // Status info card
        JPanel statusCard = createModernCard();
        statusCard.setBackground(new Color(254, 252, 232)); // yellow-50
        statusCard.setLayout(new BorderLayout(12, 0));
        statusCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        
        JLabel statusIcon = new JLabel("ℹ️");
        statusIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        
        JPanel statusTextPanel = new JPanel();
        statusTextPanel.setLayout(new BoxLayout(statusTextPanel, BoxLayout.Y_AXIS));
        statusTextPanel.setOpaque(false);
        
        JLabel statusTitle = new JLabel("Keterangan Warna");
        statusTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusTitle.setForeground(new Color(113, 63, 18));
        statusTextPanel.add(statusTitle);
        statusTextPanel.add(Box.createVerticalStrut(8));
        
        addStatusItem(statusTextPanel, "🟢", "Hijau: Tersedia");
        addStatusItem(statusTextPanel, "🟡", "Kuning: Menunggu persetujuan");
        addStatusItem(statusTextPanel, "🔴", "Merah: Sudah terjadwal");
        
        statusCard.add(statusIcon, BorderLayout.WEST);
        statusCard.add(statusTextPanel, BorderLayout.CENTER);
        
        contentPanel.add(statusCard);

        panel.add(contentPanel, BorderLayout.NORTH);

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
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(120, 40));
        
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

    private void addStatusItem(JPanel panel, String emoji, String text) {
        JPanel itemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        itemPanel.setOpaque(false);
        
        JLabel emojiLabel = new JLabel(emoji);
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        
        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        textLabel.setForeground(new Color(120, 113, 108));
        
        itemPanel.add(emojiLabel);
        itemPanel.add(textLabel);
        panel.add(itemPanel);
    }

    private void updateDenah() {
        LocalDate date = datePicker.getDate();

        if (date == null) {
            showModernError("Tanggal harus diisi!");
            return;
        }

        if (date.isBefore(LocalDate.now())) {
            showModernError("Tanggal tidak boleh di masa lalu!");
            return;
        }

        // Update date label
        currentDateLabel.setText("Denah Ruangan - " + date.format(DateTimeFormatter.ofPattern("dd MMMM yyyy")));

        LocalTime startTime = LocalTime.of(7, 0);
        LocalTime endTime = LocalTime.of(18, 0);
        
        denahPanel.setDateTime(date, startTime, endTime);
    }

    private void handleRoomClick(Room room, RoomStatus status) {
        LocalDate date = datePicker.getDate();

        if (date == null) {
            showModernInfo("Silakan pilih tanggal terlebih dahulu!");
            return;
        }

        LocalTime dummyStart = LocalTime.of(9, 0);
        LocalTime dummyEnd = LocalTime.of(10, 0);
        
        RoomScheduleDialog scheduleDialog = new RoomScheduleDialog(this, room, date, dummyStart, dummyEnd, false);
        scheduleDialog.setVisible(true);

        if (scheduleDialog.isScheduleSelected()) {
            LocalTime selectedStart = scheduleDialog.getSelectedStartTime();
            LocalTime selectedEnd = scheduleDialog.getSelectedEndTime();
            
            BookingFormDialog dialog = new BookingFormDialog(this, room, date, selectedStart, selectedEnd, false);
            dialog.setVisible(true);

            if (dialog.isSubmitted()) {
                updateDenah();
            }
        }
    }

    private void showModernError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showModernInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Informasi", JOptionPane.INFORMATION_MESSAGE);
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