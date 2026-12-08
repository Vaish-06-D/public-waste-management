import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.io.*;
import java.net.URI;
import java.net.URLEncoder;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.net.InetSocketAddress;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import javax.imageio.ImageIO;
import javax.swing.filechooser.FileNameExtensionFilter;

public class Main {

    static JFrame frame;
    static CardLayout layout;
    static JPanel pages;

    static Webcam webcam;
    static WebcamPanel webcamPanel;
    static JPanel cameraPreview;

    static ArrayList<Complaint> complaints = new ArrayList<>();
    static int nextId = 101;
    static String currentCitizenMobile = "";

    static JLabel totalLabel, pendingLabel;
    static JLabel assignedLabel, completedLabel;
    static JTextArea citizenOutput;

    static final Color GREEN = new Color(25, 125, 85);
    static final Color DARK_GREEN = new Color(18, 65, 50);
    static final Color BACKGROUND = new Color(245, 248, 246);
    static final Color WHITE = Color.WHITE;

    public static void main(String[] args) {
        loadData();

        SwingUtilities.invokeLater(() -> {
            frame = new JFrame(
                "EcoTrack - Public Waste Collection Monitoring System");

            frame.setSize(1100, 720);
            frame.setMinimumSize(new Dimension(950, 650));
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);

            layout = new CardLayout();
            pages = new JPanel(layout);
            pages.setBackground(BACKGROUND);

            pages.add(homePage(), "home");

            frame.add(pages);
            frame.setVisible(true);
        });
    }

    static void showPage(String name) {
        layout.show(pages, name);
    }

    static JButton button(String name) {
        JButton b = new JButton(name);
        b.setBackground(GREEN);
        b.setForeground(WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        return b;
    }

    static JPanel whitePanel() {
        JPanel p = new JPanel();
        p.setBackground(WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(215, 230, 220)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        return p;
    }

    static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Arial", Font.BOLD, 27));
        l.setForeground(DARK_GREEN);
        return l;
    }

    // A consistent header keeps notifications outside the dashboard content area.
    static JPanel dashboardHeader(JButton back, String title,
                                  String role, String worker) {
        JPanel top = new JPanel(new BorderLayout(15, 10));
        top.setBackground(BACKGROUND);
        top.setPreferredSize(new Dimension(1000, 55));
        top.add(back, BorderLayout.WEST);
        top.add(heading(title), BorderLayout.CENTER);
        top.add(notificationButton(role, worker), BorderLayout.EAST);
        return top;
    }

    static JPanel homePage() {

    JPanel page = new JPanel(new BorderLayout(25, 25));
    page.setBackground(BACKGROUND);
    page.setBorder(BorderFactory.createEmptyBorder(40, 45, 35, 45));

    // Header
    JPanel header = new JPanel();
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
    header.setBackground(BACKGROUND);

    JLabel title = new JLabel("ECOTRACK");
    title.setFont(new Font("Arial", Font.BOLD, 36));
    title.setForeground(DARK_GREEN);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel subtitle = new JLabel(
        "PUBLIC WASTE MANAGEMENT MONITORING SYSTEM");
    subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
    subtitle.setForeground(GREEN);
    subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel tagline = new JLabel(
        "Building cleaner communities, one step at a time");
    tagline.setFont(new Font("Arial", Font.ITALIC, 14));
    tagline.setForeground(Color.DARK_GRAY);
    tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

    header.add(title);
    header.add(Box.createVerticalStrut(12));
    header.add(subtitle);
    header.add(Box.createVerticalStrut(8));
    header.add(tagline);
    JPanel welcomeBanner = new JPanel(new BorderLayout());
    welcomeBanner.setBackground(DARK_GREEN);
    welcomeBanner.setBorder(
    BorderFactory.createEmptyBorder(18, 20, 18, 20)
    );

    JLabel welcomeText = new JLabel(
    "WELCOME TO ECOTRACK  |  LET'S BUILD A CLEANER TOMORROW"
   );
   welcomeText.setFont(new Font("Arial", Font.BOLD, 16));
   welcomeText.setForeground(Color.WHITE);

  welcomeBanner.add(welcomeText, BorderLayout.CENTER);
 header.add(Box.createVerticalStrut(25));
  header.add(welcomeBanner);

    // Portal cards
    JPanel cards = new JPanel(new GridLayout(1, 3, 22, 22));
    cards.setBackground(BACKGROUND);

    cards.add(homeCard(
        "CITIZEN PORTAL",
        "Report waste problems",
        () -> citizenAuthPage()
    ));

    cards.add(homeCard(
        "ADMIN PORTAL",
        "Manage complaints",
        () -> adminLogin()
    ));

    cards.add(homeCard(
        "WORKER PORTAL",
        "View assigned work",
        () -> workerLogin()
    ));

    // Footer
    JLabel footer = new JLabel(
        "CLEANER COMMUNITIES  |  SMARTER WASTE MONITORING",
        SwingConstants.CENTER
    );
    footer.setFont(new Font("Arial", Font.BOLD, 13));
    footer.setForeground(DARK_GREEN);

    page.add(header, BorderLayout.NORTH);
    page.add(cards, BorderLayout.CENTER);
    page.add(footer, BorderLayout.SOUTH);

    return page;
}

    static JPanel homeCard(String title, String description,
                       Runnable action) {

    JPanel card = new JPanel(new BorderLayout());
    card.setBackground(Color.WHITE);
    card.setBorder(BorderFactory.createLineBorder(
        new Color(215, 230, 220), 2, true
    ));

    Color accent;
    String icon;

    if (title.contains("CITIZEN")) {
        accent = new Color(25, 125, 85);
        icon = "♻";
    } else if (title.contains("ADMIN")) {
        accent = new Color(35, 105, 135);
        icon = "⚙";
    } else {
        accent = new Color(190, 125, 45);
        icon = "✓";
    }

    JPanel banner = new JPanel();
    banner.setBackground(accent);
    banner.setBorder(
        BorderFactory.createEmptyBorder(22, 10, 22, 10)
    );

    JLabel badge = new JLabel(
        icon + "   " + title,
        SwingConstants.CENTER
    );
    badge.setFont(new Font("Arial", Font.BOLD, 19));
    badge.setForeground(Color.WHITE);
    banner.add(badge);

    JPanel content = new JPanel();
    content.setBackground(Color.WHITE);
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
    content.setBorder(
        BorderFactory.createEmptyBorder(30, 15, 25, 15)
    );

    JLabel desc = new JLabel(description);
    desc.setFont(new Font("Arial", Font.PLAIN, 15));
    desc.setForeground(Color.DARK_GRAY);
    desc.setAlignmentX(Component.CENTER_ALIGNMENT);

    JLabel info = new JLabel("SMART WASTE MANAGEMENT");
    info.setFont(new Font("Arial", Font.BOLD, 11));
    info.setForeground(accent);
    info.setAlignmentX(Component.CENTER_ALIGNMENT);

    JButton open = button("OPEN PORTAL");
    open.setBackground(accent);
    open.setAlignmentX(Component.CENTER_ALIGNMENT);
    open.setMaximumSize(new Dimension(220, 50));
    open.addActionListener(e -> action.run());

    content.add(Box.createVerticalStrut(15));
    content.add(desc);
    content.add(Box.createVerticalStrut(25));
    content.add(info);
    content.add(Box.createVerticalStrut(30));
    content.add(open);

    // Citizen-only quick tracking option, directly below OPEN PORTAL.
    if (title.contains("CITIZEN")) {
        JButton trackStatus = button("TRACK STATUS");
        trackStatus.setBackground(new Color(235, 245, 239));
        trackStatus.setForeground(accent);
        trackStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        trackStatus.setMaximumSize(new Dimension(220, 45));
        trackStatus.setBorder(BorderFactory.createLineBorder(accent));
        trackStatus.addActionListener(e -> trackStatusByMobilePrompt());
        content.add(Box.createVerticalStrut(12));
        content.add(trackStatus);
    }

    card.add(banner, BorderLayout.NORTH);
    card.add(content, BorderLayout.CENTER);

    return card;
}
    // CITIZEN LOGIN AND SIGN UP WITH DEMO SMS OTP
    static void citizenAuthPage() {

        String[] options = {"SIGN UP", "LOGIN"};

        int choice = JOptionPane.showOptionDialog(
            frame,
            "Welcome to EcoTrack Citizen Portal",
            "Citizen Authentication",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.INFORMATION_MESSAGE,
            null,
            options,
            options[0]
        );

        if (choice == -1) return;

        String mobile = JOptionPane.showInputDialog(
            frame, "Enter your 10-digit mobile number:");

        if (mobile == null) return;

        mobile = mobile.replaceAll("\\D", "");

        if (mobile.length() == 12 && mobile.startsWith("91")) {
            mobile = mobile.substring(2);
        }

        if (!mobile.matches("[6-9][0-9]{9}")) {
            JOptionPane.showMessageDialog(
                frame, "Enter a valid 10-digit mobile number.");
            return;
        }

        if (choice == 0) {
            String name = JOptionPane.showInputDialog(
                frame, "Enter your full name:");

            if (name == null || name.trim().isEmpty()) {
                return;
            }
        }

        String demoOTP = "123456";

        JOptionPane.showMessageDialog(
            frame,
            "DEMO SMS OTP\n\nYour OTP is: " + demoOTP
            + "\n\nUse this OTP to verify your mobile number."
        );

        String enteredOTP = JOptionPane.showInputDialog(
            frame, "Enter 6-digit OTP:");

        if (demoOTP.equals(enteredOTP)) {

            JOptionPane.showMessageDialog(
                frame,
                "Mobile Verification Successful!\n"
                + "Welcome to EcoTrack."
            );

            currentCitizenMobile = mobile;
            citizenPage();

        } else {
            JOptionPane.showMessageDialog(
                frame, "Invalid OTP. Please try again.");
        }
    }

    // Quick tracking from the home screen without opening or logging into the portal.
    static void trackStatusByMobilePrompt() {
        String mobile = JOptionPane.showInputDialog(
            frame, "Enter your registered 10-digit mobile number:",
            "Track Complaint Status", JOptionPane.QUESTION_MESSAGE);
        if (mobile == null) return;

        mobile = mobile.replaceAll("\\D", "");
        if (mobile.length() == 12 && mobile.startsWith("91")) {
            mobile = mobile.substring(2);
        }
        if (!mobile.matches("[6-9][0-9]{9}")) {
            JOptionPane.showMessageDialog(frame,
                "Enter a valid 10-digit mobile number.");
            return;
        }
        showComplaintStatusByMobile(mobile);
    }

    // Displays all complaints linked to a mobile number before dashboard login.
    static void showComplaintStatusByMobile(String mobile) {
        StringBuilder result = new StringBuilder();
        int count = 0;

        for (Complaint c : complaints) {
            if (c.mobile != null && c.mobile.equals(mobile)) {
                count++;
                result.append("Complaint ID: C").append(c.id)
                    .append("\nProblem: ").append(c.problem)
                    .append("\nLocation: ").append(c.location)
                    .append("\nStatus: ").append(c.status)
                    .append("\nSubmitted: ")
                    .append(c.submittedAt == null ? "Not available" : c.submittedAt)
                    .append("\nWorker: ")
                    .append(c.worker == null ? "Not assigned" : c.worker)
                    .append("\n------------------------------\n");
            }
        }

        if (count == 0) {
            result.append("No complaints were found for this mobile number.");
        } else {
            result.insert(0, "YOUR COMPLAINT STATUS (" + count + ")\n\n");
        }

        JTextArea output = new JTextArea(result.toString(), 14, 38);
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(frame, new JScrollPane(output),
            "Track Complaint Status", JOptionPane.INFORMATION_MESSAGE);
    }

    static void citizenPage() {
        JPanel page = new JPanel(new BorderLayout(15, 15));
        page.setBackground(BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JButton back = button("← Back to Home");
        back.addActionListener(e -> {
            stopCamera();
            showPage("home");
        });

        JPanel top = dashboardHeader(back, "Citizen Portal", "citizen", null);

JPanel form = whitePanel();
form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
form.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

JTextField name = new JTextField(20);
JTextField location = new JTextField(20);
JTextField problem = new JTextField(20);

name.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
location.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
problem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        form.add(new JLabel("Citizen Name"));
        form.add(name);
        form.add(new JLabel("Location"));

        JPanel locationPanel = new JPanel(new BorderLayout(8, 0));
        locationPanel.setBackground(WHITE);
        location.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        JButton chooseLocation = button("Select on Map");
        locationPanel.add(location, BorderLayout.CENTER);
        locationPanel.add(chooseLocation, BorderLayout.EAST);
        locationPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        chooseLocation.addActionListener(e -> chooseLocationOnMap(location));
        form.add(locationPanel);

        form.add(new JLabel("Waste Problem"));
        form.add(problem);

        cameraPreview = new JPanel(new BorderLayout());
        cameraPreview.setBackground(Color.BLACK);
        cameraPreview.setPreferredSize(new Dimension(320, 200));
        cameraPreview.add(new JLabel("Camera preview",
            SwingConstants.CENTER), BorderLayout.CENTER);

        JButton openCamera = button("Open Camera");
        JButton capture = button("Capture Photo");
        JButton uploadPhoto = button("Upload Photo");
        JButton submit = button("Submit Complaint");
        name.addActionListener(e -> location.requestFocusInWindow());
location.addActionListener(e -> problem.requestFocusInWindow());
problem.addActionListener(e -> submit.requestFocusInWindow());

        final String[] photoPath = {null};
        final String[] photoLocation = {null};

        openCamera.addActionListener(e -> startCamera());

        capture.addActionListener(e -> {
            if (webcam == null || !webcam.isOpen()) {
                JOptionPane.showMessageDialog(frame,
                    "Please open the laptop camera first.");
                return;
            }

            int allow = JOptionPane.showConfirmDialog(frame,
                "EcoTrack needs your laptop's location before taking the photo.\n"
                + "A browser page will open. Allow location access there.\n\n"
                + "Note: many laptops do not have GPS; accuracy depends on\n"
                + "your laptop, Wi-Fi and browser location services.",
                "Enable Photo Geotag", JOptionPane.OK_CANCEL_OPTION);
            if (allow != JOptionPane.OK_OPTION) return;

            photoLocation[0] = getPreciseDeviceLocation();
            if (photoLocation[0] == null
                    || !photoLocation[0].startsWith("Latitude:")) {
                JOptionPane.showMessageDialog(frame,
                    "No device location was received, so EcoTrack did not take\n"
                    + "the photo. Enable location permission and try again.\n\n"
                    + photoLocation[0], "Location Required",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            photoPath[0] = capturePhoto(photoLocation[0]);
            if (photoPath[0] != null) {
                boolean embedded = embedGpsXmpInJpeg(
                    photoPath[0], photoLocation[0]);
                writePhotoGeotag(photoPath[0], photoLocation[0]);
                JOptionPane.showMessageDialog(frame,
                    "Geotagged photo captured successfully!\n\n"
                    + photoLocation[0] + "\n\n"
                    + (embedded
                        ? "GPS coordinates embedded in the JPEG photo and saved in its geotag file."
                        : "Coordinates saved in the separate geotag file; JPEG metadata could not be embedded."));
            }
        });

        uploadPhoto.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Choose a Waste Photo");
            chooser.setFileFilter(new FileNameExtensionFilter(
                "Image Files (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));

            int result = chooser.showOpenDialog(frame);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = chooser.getSelectedFile();
                try {
                    File folder = new File("waste_photos");
                    folder.mkdirs();
                    String extension = "jpg";
                    String fileName = selectedFile.getName();
                    int dot = fileName.lastIndexOf('.');
                    if (dot >= 0 && dot < fileName.length() - 1) {
                        extension = fileName.substring(dot + 1);
                    }
                    File savedPhoto = new File(folder,
                        "uploaded_" + System.currentTimeMillis() + "." + extension);
                    java.nio.file.Files.copy(selectedFile.toPath(),
                        savedPhoto.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    photoPath[0] = savedPhoto.getAbsolutePath();
                    photoLocation[0] = getPreciseDeviceLocation();
                    writePhotoGeotag(photoPath[0], photoLocation[0]);
                } catch (Exception copyError) {
                    JOptionPane.showMessageDialog(frame,
                        "Could not save uploaded photo: " + copyError.getMessage());
                    return;
                }

                ImageIcon original = new ImageIcon(photoPath[0]);
                Image scaled = original.getImage().getScaledInstance(
                    300, 170, Image.SCALE_SMOOTH);
                cameraPreview.removeAll();
                cameraPreview.add(new JLabel(new ImageIcon(scaled)),
                    BorderLayout.CENTER);
                cameraPreview.revalidate();
                cameraPreview.repaint();

                JOptionPane.showMessageDialog(frame,
                    "Photo uploaded successfully!\n\nPhoto location: "
                    + photoLocation[0]);
            }
        });

        JPanel cameraButtons = new JPanel(new GridLayout(1, 3, 8, 8));
        cameraButtons.add(openCamera);
        cameraButtons.add(capture);
        cameraButtons.add(uploadPhoto);

        form.add(new JLabel("Waste Photo (Capture or Upload)"));
        form.add(cameraPreview);
        form.add(cameraButtons);
        form.add(submit);

        citizenOutput = new JTextArea(6, 30);
        citizenOutput.setEditable(false);
        citizenOutput.setFont(new Font("Arial", Font.PLAIN, 14));

        submit.addActionListener(e -> {
            if (name.getText().trim().isEmpty()
                || location.getText().trim().isEmpty()
                || problem.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(frame,
                    "Please fill all details.");
                return;
            }

            if (photoPath[0] == null) {
                JOptionPane.showMessageDialog(frame,
                    "Please capture or upload a waste photo first.");
                return;
            }

            Complaint c = new Complaint();
            c.id = nextId++;
            c.name = name.getText().trim();
            c.mobile = currentCitizenMobile;
            c.location = location.getText().trim();
            c.problem = problem.getText().trim();
            c.photoPath = photoPath[0];
            c.photoLocation = photoLocation[0];
            c.worker = "Not Assigned";
            c.status = "Pending";
            c.priority="High";
            c.submittedAt = new java.text.SimpleDateFormat(
                "dd-MM-yyyy HH:mm").format(new java.util.Date());

            // Persist complaints and stop the webcam in the background. Both can
            // block for a moment; doing this on Swing's event thread freezes the UI.
            complaints.add(c);
            submit.setEnabled(false);
            citizenOutput.setText("Submitting your complaint... Please wait.");

            new SwingWorker<Void, Void>() {
                private Exception failure;

                @Override
                protected Void doInBackground() {
                    try {
                        saveDataToDisk();
                        stopCamera();
                    } catch (Exception ex) {
                        failure = ex;
                    }
                    return null;
                }

                @Override
                protected void done() {
                    submit.setEnabled(true);
                    if (failure != null) {
                        complaints.remove(c);
                        citizenOutput.setText("Complaint could not be saved: " + failure.getMessage());
                        JOptionPane.showMessageDialog(frame,
                            "Complaint could not be saved. Please try again.\n" + failure.getMessage(),
                            "Submission Failed", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    citizenOutput.setText(
                        "COMPLAINT SUBMITTED SUCCESSFULLY!\n\n"
                        + "Complaint ID: C" + c.id
                        + "\nLocation: " + c.location
                        + "\nProblem: " + c.problem
                        + "\nPhoto GPS/Area: " + c.photoLocation
                        + "\nStatus: " + c.status);

                    name.setText("");
                    location.setText("");
                    problem.setText("");
                    photoPath[0] = null;
                    photoLocation[0] = null;

                    cameraPreview.removeAll();
                    cameraPreview.add(new JLabel("Camera preview",
                        SwingConstants.CENTER), BorderLayout.CENTER);
                    cameraPreview.revalidate();
                    cameraPreview.repaint();
                }
            }.execute();
        });

        JPanel bottom = whitePanel();
        bottom.setLayout(new BorderLayout(8, 8));

        JTextField trackId = new JTextField();
        JButton track = button("Track Complaint");
        JButton myComplaintsButton = button("My Complaints");

        track.addActionListener(e -> {
            try {
                int id = Integer.parseInt(
                    trackId.getText().trim().toUpperCase().replace("C", ""));

                Complaint c = findComplaint(id);

                if (c == null) {
                    citizenOutput.setText("Complaint not found.");
                } else {
                    citizenOutput.setText(
                        "COMPLAINT DETAILS\n\n"
                        + "Complaint ID: C" + c.id
                        + "\nCitizen: " + c.name
                        + "\nLocation: " + c.location
                        + "\nProblem: " + c.problem
                        + "\nPhoto GPS/Area: " + c.photoLocation
                        + "\nWorker: " + c.worker
                        + "\nStatus: " + c.status);
                }

            } catch (Exception ex) {
                citizenOutput.setText("Enter a valid complaint ID.");
            }
        });

        bottom.add(new JLabel("Enter Complaint ID to track"),
            BorderLayout.NORTH);
        bottom.add(trackId, BorderLayout.CENTER);

        JPanel trackingActions = new JPanel(new GridLayout(1, 2, 6, 6));
        trackingActions.setBackground(WHITE);
        trackingActions.add(track);
        trackingActions.add(myComplaintsButton);
        bottom.add(trackingActions, BorderLayout.SOUTH);

        myComplaintsButton.addActionListener(e -> showMyComplaints());

        JPanel right = new JPanel(new BorderLayout(8, 8));
        right.setBackground(BACKGROUND);
        right.add(bottom, BorderLayout.NORTH);
        right.add(new JScrollPane(citizenOutput), BorderLayout.CENTER);

        page.add(top, BorderLayout.NORTH);
        JScrollPane formScroll = new JScrollPane(form);
formScroll.setBorder(null);
formScroll.getVerticalScrollBar().setUnitIncrement(16);
page.add(formScroll, BorderLayout.CENTER);
        page.add(right, BorderLayout.EAST);

        pages.add(page, "citizen");
        showPage("citizen");
    }

    // Safely display date fields from older saved complaint records.
    static String safeText(String value) {
        return (value == null || value.trim().isEmpty())
            ? "Not available" : value;
    }

    // Shows only complaints belonging to the currently logged-in citizen.
    static void showMyComplaints() {
        String[] columns = {
            "Complaint ID", "Submitted", "Location",
            "Problem", "Assigned Worker", "Status", "Completed"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Complaint c : complaints) {
            if (currentCitizenMobile != null
                && currentCitizenMobile.equals(c.mobile)) {
                model.addRow(new Object[] {
                    "C" + c.id,
                    safeText(c.submittedAt),
                    c.location,
                    c.problem,
                    safeText(c.worker),
                    safeText(c.status),
                    safeText(c.completedAt)
                });
            }
        }

        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(DARK_GREEN);
        table.getTableHeader().setForeground(WHITE);
        table.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(850, 300));

        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(frame,
                "You have not submitted any complaints yet.",
                "My Complaints", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(frame, scroll,
            "My Complaints - Tracking History",
            JOptionPane.INFORMATION_MESSAGE);
    }

    // SHOW COMPLETION NOTIFICATIONS TO THE MATCHING CITIZEN
    static void showCitizenNotifications() {
        if (currentCitizenMobile == null || currentCitizenMobile.trim().isEmpty()) {
            return;
        }

        StringBuilder messages = new StringBuilder();
        boolean hasNewNotification = false;

        for (Complaint c : complaints) {
            if (currentCitizenMobile.equals(c.mobile)
                && "Completed".equalsIgnoreCase(c.status)
                && !c.completionNotificationSeen) {

                hasNewNotification = true;
                messages.append("Complaint C").append(c.id)
                    .append(" has been completed!\n")
                    .append("Problem: ").append(c.problem)
                    .append("\nLocation: ").append(c.location)
                    .append("\nWorker: ").append(c.worker)
                    .append("\n\n");

                c.completionNotificationSeen = true;
            }
        }

        if (hasNewNotification) {
            saveData();
            JOptionPane.showMessageDialog(
                frame,
                messages.toString(),
                "EcoTrack - Work Completion Notification",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Opens an interactive map in the browser and lets the citizen paste
    // the selected place or coordinates back into the complaint form.
    static void chooseLocationOnMap(JTextField locationField) {
        try {
            String query = locationField.getText().trim();
            String encoded = URLEncoder.encode(
                query.isEmpty() ? "Mysuru" : query,
                StandardCharsets.UTF_8);
            Desktop.getDesktop().browse(new URI(
                "https://www.google.com/maps/search/?api=1&query=" + encoded));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame,
                "Could not open the map. Please check your internet connection.");
            return;
        }

        String selected = JOptionPane.showInputDialog(frame,
            "Choose the exact point in Google Maps.\n"
            + "Right-click the point (or long-press on mobile), copy the\n"
            + "latitude and longitude, then paste them here.\n\n"
            + "You can also enter the selected place/address:",
            "Set Complaint Location",
            JOptionPane.QUESTION_MESSAGE);

        if (selected != null && !selected.trim().isEmpty()) {
            locationField.setText(selected.trim());
        }
    }

    // Requests location from the device/browser Geolocation API.
    // The browser asks the user for permission; accuracy depends on the device
    // (GPS-capable phones can be much more accurate than desktop computers).
    static String getPreciseDeviceLocation() {
        HttpServer server = null;
        try {
            CountDownLatch received = new CountDownLatch(1);
            AtomicReference<String> result = new AtomicReference<>(null);
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);

            server.createContext("/", exchange -> {
                String html = "<!doctype html><html><head><meta charset='utf-8'>"
                    + "<title>EcoTrack Location</title></head><body style='font-family:Arial;padding:35px'>"
                    + "<h2>EcoTrack - Get Photo Location</h2>"
                    + "<p>Allow location access in your browser to attach the device's coordinates to this photo.</p>"
                    + "<p id='status'>Requesting your location...</p>"
                    + "<script>"
                    + "const statusEl=document.getElementById('status');"
                    + "if(!navigator.geolocation){statusEl.textContent='Geolocation is not supported by this browser.';}"
                    + "else{navigator.geolocation.getCurrentPosition(async p=>{"
                    + "statusEl.textContent='Location received. You can return to EcoTrack.';"
                    + "await fetch('/location',{method:'POST',headers:{'Content-Type':'text/plain'},"
                    + "body:[p.coords.latitude,p.coords.longitude,p.coords.accuracy].join(',')});"
                    + "},e=>{statusEl.textContent='Location unavailable: '+e.message+'. Return to EcoTrack and try again.';},"
                    + "{enableHighAccuracy:true,timeout:30000,maximumAge:0});}"
                    + "</script></body></html>";
                byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream out = exchange.getResponseBody()) { out.write(bytes); }
            });

            server.createContext("/location", exchange -> {
                if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    String body;
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                            exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                        body = reader.readLine();
                    }
                    if (body != null) result.set(body.trim());
                    byte[] reply = "Location received. Return to EcoTrack.".getBytes(StandardCharsets.UTF_8);
                    exchange.sendResponseHeaders(200, reply.length);
                    try (OutputStream out = exchange.getResponseBody()) { out.write(reply); }
                    received.countDown();
                } else {
                    exchange.sendResponseHeaders(405, -1);
                }
            });

            server.start();
            int port = server.getAddress().getPort();
            if (!Desktop.isDesktopSupported()) {
                return "Unavailable (desktop browser is not supported)";
            }
            Desktop.getDesktop().browse(new URI("http://127.0.0.1:" + port + "/"));
            JOptionPane.showMessageDialog(frame,
                "A browser page has opened. Allow location access there.\n"
                + "EcoTrack will attach the coordinates and reported accuracy to the photo.",
                "Allow Device Location", JOptionPane.INFORMATION_MESSAGE);

            if (!received.await(45, TimeUnit.SECONDS) || result.get() == null) {
                return "Unavailable (location permission denied, timed out, or device location unavailable)";
            }
            String[] parts = result.get().split(",");
            if (parts.length < 3) return "Unavailable (invalid location response)";
            double latitude = Double.parseDouble(parts[0]);
            double longitude = Double.parseDouble(parts[1]);
            double accuracy = Double.parseDouble(parts[2]);
            String placeName = reverseGeocodeLocation(latitude, longitude);
            return String.format(java.util.Locale.US,
                "Latitude: %.7f | Longitude: %.7f | Reported accuracy: ±%.1f metres | Location: %s",
                latitude, longitude, accuracy,
                placeName.isEmpty() ? "Address unavailable" : placeName);
        } catch (Exception ex) {
            return "Unavailable (" + ex.getMessage() + ")";
        } finally {
            if (server != null) server.stop(0);
        }
    }

    // Converts device coordinates into a readable place/address using OpenStreetMap Nominatim.
    static String reverseGeocodeLocation(double latitude, double longitude) {
        try {
            String url = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat="
                + latitude + "&lon=" + longitude + "&zoom=18&addressdetails=1";
            java.net.HttpURLConnection connection = (java.net.HttpURLConnection)
                new java.net.URL(url).openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "EcoTrackCommunityProject/1.0");
            connection.setConnectTimeout(7000);
            connection.setReadTimeout(7000);
            try (InputStream in = connection.getInputStream();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
                String json = new String(out.toByteArray(), StandardCharsets.UTF_8);
                java.util.regex.Matcher m = java.util.regex.Pattern
                    .compile("\"display_name\"\\s*:\\s*\"([^\"]+)\"")
                    .matcher(json);
                if (m.find()) return m.group(1);
            } finally {
                connection.disconnect();
            }
        } catch (Exception ex) {
            System.out.println("Reverse geocoding unavailable: " + ex.getMessage());
        }
        return "";
    }

    // Embeds GPS coordinates in the JPEG as standard XMP metadata.
    // This makes the captured image itself carry its location metadata.
    static boolean embedGpsXmpInJpeg(String photoPath, String location) {
        try {
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile(
                "Latitude: ([+-]?[0-9.]+) \\| Longitude: ([+-]?[0-9.]+) \\| Reported accuracy: ±([0-9.]+) metres")
                .matcher(location);
            if (!matcher.find()) return false;

            double lat = Double.parseDouble(matcher.group(1));
            double lon = Double.parseDouble(matcher.group(2));
            double accuracy = Double.parseDouble(matcher.group(3));
            String latXmp = toXmpGpsCoordinate(lat, true);
            String lonXmp = toXmpGpsCoordinate(lon, false);

            String xml = "<?xpacket begin='﻿' id='W5M0MpCehiHzreSzNTczkc9d'?>"
                + "<x:xmpmeta xmlns:x='adobe:ns:meta/'>"
                + "<rdf:RDF xmlns:rdf='http://www.w3.org/1999/02/22-rdf-syntax-ns#'>"
                + "<rdf:Description rdf:about='' xmlns:exif='http://ns.adobe.com/exif/1.0/' "
                + "exif:GPSLatitude='" + latXmp + "' "
                + "exif:GPSLongitude='" + lonXmp + "' "
                + "exif:GPSHPositioningError='" + String.format(java.util.Locale.US, "%.1f", accuracy) + "'/>"
                + "</rdf:RDF></x:xmpmeta><?xpacket end='w'?>";
            byte[] xmlBytes = xml.getBytes(StandardCharsets.UTF_8);
            byte[] header = "http://ns.adobe.com/xap/1.0/\0".getBytes(StandardCharsets.UTF_8);
            int payloadLength = header.length + xmlBytes.length;
            int segmentLength = payloadLength + 2;
            if (segmentLength > 65535) return false;

            File original = new File(photoPath);
            byte[] jpeg = java.nio.file.Files.readAllBytes(original.toPath());
            if (jpeg.length < 4 || (jpeg[0] & 0xFF) != 0xFF
                    || (jpeg[1] & 0xFF) != 0xD8) return false;

            java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
            output.write(jpeg, 0, 2); // JPEG SOI
            output.write(0xFF);
            output.write(0xE1); // APP1 marker
            output.write((segmentLength >> 8) & 0xFF);
            output.write(segmentLength & 0xFF);
            output.write(header);
            output.write(xmlBytes);
            output.write(jpeg, 2, jpeg.length - 2);

            File temp = new File(photoPath + ".tmp");
            java.nio.file.Files.write(temp.toPath(), output.toByteArray());
            try {
                java.nio.file.Files.move(temp.toPath(), original.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                java.nio.file.Files.move(temp.toPath(), original.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (Exception ex) {
            System.out.println("Could not embed JPEG GPS metadata: " + ex.getMessage());
            return false;
        }
    }

    static String toXmpGpsCoordinate(double coordinate, boolean latitude) {
        double absolute = Math.abs(coordinate);
        int degrees = (int) absolute;
        double minutesValue = (absolute - degrees) * 60.0;
        String hemisphere = latitude
            ? (coordinate >= 0 ? "N" : "S")
            : (coordinate >= 0 ? "E" : "W");
        return String.format(java.util.Locale.US, "%d,%.6f%s",
            degrees, minutesValue, hemisphere);
    }

    // Stores a readable backup geotag beside the image in a .txt sidecar file.
    static void writePhotoGeotag(String photoPath, String location) {
        if (photoPath == null || location == null) return;
        try {
            File photo = new File(photoPath);
            String baseName = photo.getName();
            int dot = baseName.lastIndexOf('.');
            if (dot > 0) baseName = baseName.substring(0, dot);
            File tagFile = new File(photo.getParentFile(), baseName + "_geotag.txt");
            try (PrintWriter writer = new PrintWriter(
                    new OutputStreamWriter(new FileOutputStream(tagFile),
                        StandardCharsets.UTF_8))) {
                writer.println("EcoTrack Photo Geotag");
                writer.println("Location: " + location);
                writer.println("Captured/Uploaded: " + new java.util.Date());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame,
                "Photo saved, but geotag file could not be created: "
                + ex.getMessage());
        }
    }

    static void startCamera() {
        try {
            stopCamera();

            webcam = Webcam.getDefault();

            if (webcam == null) {
                JOptionPane.showMessageDialog(frame,
                    "No camera detected.");
                return;
            }

            webcam.open();

            webcamPanel = new WebcamPanel(webcam);
            webcamPanel.setFPSDisplayed(true);

            cameraPreview.removeAll();
            cameraPreview.add(webcamPanel, BorderLayout.CENTER);
            cameraPreview.revalidate();
            cameraPreview.repaint();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame,
                "Camera error: " + e.getMessage());
        }
    }

    static String capturePhoto(String geoTag) {
        try {
            if (webcam == null || !webcam.isOpen()) {
                JOptionPane.showMessageDialog(frame,
                    "Please open the camera first.");
                return null;
            }

            // The Capture Photo button already obtained the location. Reuse it here
            // instead of opening a second browser permission request.
            if (geoTag == null || !geoTag.startsWith("Latitude:")) {
                throw new IOException("Photo location is missing. Please allow location and try again.");
            }

            File folder = new File("waste_photos");
            if (!folder.exists() && !folder.mkdirs()) {
                throw new IOException("Could not create waste_photos folder.");
            }

            File photo = new File(folder,
                "waste_" + System.currentTimeMillis() + ".jpg");
            java.awt.image.BufferedImage captured = webcam.getImage();
            if (captured == null) throw new IOException("The webcam returned no image.");

            // Burn the GPS details visibly onto the photo, like a GPS camera watermark.
            java.awt.image.BufferedImage stamped = stampPhotoWithGeotag(captured, geoTag);
            ImageIO.write(stamped, "jpg", photo);

            // Also store machine-readable GPS metadata and a readable backup.
            embedGpsXmpInJpeg(photo.getAbsolutePath(), geoTag);
            writePhotoGeotag(photo.getAbsolutePath(), geoTag);

            JOptionPane.showMessageDialog(frame,
                "Geotagged photo captured successfully!\n"
                + "GPS coordinates are visible on the image and saved in its metadata.",
                "EcoTrack GPS Camera", JOptionPane.INFORMATION_MESSAGE);
            return photo.getAbsolutePath();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame,
                "Could not capture geotagged photo: " + e.getMessage());
            return null;
        }
    }

    static java.awt.image.BufferedImage stampPhotoWithGeotag(
            java.awt.image.BufferedImage source, String geoTag) {
        // Preserve the complete original frame: draw at native dimensions, without cropping or zooming.
        java.awt.image.BufferedImage result = new java.awt.image.BufferedImage(
            source.getWidth(), source.getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(source, 0, 0, source.getWidth(), source.getHeight(), null);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = result.getWidth();
        int height = result.getHeight();
        int fontSize = Math.max(10, Math.min(18, width / 65));
        int lineHeight = fontSize + 5;
        String[] parts = geoTag.split("\\s*\\|\\s*");
        String coords = parts.length > 0 ? parts[0] + "  " + (parts.length > 1 ? parts[1] : "") : geoTag;
        String accuracy = parts.length > 2 ? parts[2] : "";
        String place = "Location: Address unavailable";
        for (String part : parts) if (part.startsWith("Location:")) place = part;
        String captured = "Captured: " + new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a")
            .format(new java.util.Date());

        int panelHeight = lineHeight * 4 + 20; // compact footer; most of the photo remains unobstructed
        int panelY = Math.max(0, height - panelHeight);
        g.setColor(new Color(0, 0, 0, 155));
        g.fillRect(0, panelY, width, panelHeight);
        g.setFont(new Font("Arial", Font.BOLD, fontSize));
        g.setColor(Color.WHITE);
        int x = Math.max(8, width / 45);
        int y = panelY + lineHeight;
        g.drawString("EcoTrack GPS Camera", x, y);
        g.setFont(new Font("Arial", Font.PLAIN, fontSize));
        y += lineHeight;
        g.drawString(coords, x, y);
        y += lineHeight;
        // Trim long address to the image width rather than enlarging or cropping the photo.
        java.awt.FontMetrics fm = g.getFontMetrics();
        String shownPlace = place;
        int maxTextWidth = width - x * 2;
        while (shownPlace.length() > 8 && fm.stringWidth(shownPlace) > maxTextWidth)
            shownPlace = shownPlace.substring(0, shownPlace.length() - 4) + "...";
        g.drawString(shownPlace, x, y);
        y += lineHeight;
        g.drawString(accuracy + "  |  " + captured, x, y);
        g.dispose();
        return result;
    }

    static void stopCamera() {
        try {
            if (webcamPanel != null) {
                webcamPanel.stop();
                webcamPanel = null;
            }

            if (webcam != null && webcam.isOpen()) {
                webcam.close();
            }

            webcam = null;

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    static Complaint findComplaint(int id) {
        for (Complaint c : complaints) {
            if (c.id == id) return c;
        }
        return null;
    }
    static void adminLogin() {
        JTextField user = new JTextField();
        JPasswordField pass = new JPasswordField();

        Object[] fields = {
            "Username:", user,
            "Password:", pass
        };

        int result = JOptionPane.showConfirmDialog(frame,
            fields, "Admin Login",
            JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            if (user.getText().equals("admin")
                && new String(pass.getPassword()).equals("admin123")) {
                adminPage();
            } else {
                JOptionPane.showMessageDialog(frame,
                    "Invalid username or password.");
            }
        }
    }

    static void adminPage() {
JPanel page = new JPanel(new BorderLayout(8, 8));
        page.setBackground(BACKGROUND);
       page.setBorder(BorderFactory.createEmptyBorder(15,20,15,20));
        JButton back = button("← Back to Home");
        back.setPreferredSize(new Dimension(170, 42));
        back.addActionListener(e -> showPage("home"));

        JPanel top = dashboardHeader(back, "ADMIN DASHBOARD", "admin", null);

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 12));
        stats.setBackground(BACKGROUND);
        stats.setPreferredSize(new Dimension(1000, 105));

        totalLabel = new JLabel("0");
        pendingLabel = new JLabel("0");
        assignedLabel = new JLabel("0");
        completedLabel = new JLabel("0");

        stats.add(statCard("TOTAL COMPLAINTS", totalLabel));
        stats.add(statCard("PENDING", pendingLabel));
        stats.add(statCard("ASSIGNED", assignedLabel));
        stats.add(statCard("COMPLETED", completedLabel));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(BACKGROUND);

        top.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(top);
        header.add(Box.createVerticalStrut(12));
        header.add(stats);

        String[] columns = {
            "ID", "Citizen", "Location", "Problem",
            "Worker", "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(DARK_GREEN);
        table.getTableHeader().setForeground(WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        Runnable refresh = () -> {
            model.setRowCount(0);

            for (Complaint c : complaints) {
                model.addRow(new Object[] {
                    "C" + c.id,
                    c.name,
                    c.location,
                    c.problem,
                    c.worker,
                    c.status
                });
            }

            updateStats();
        };

        JButton refreshButton = button("Refresh");
        JButton assignButton = button("Assign Worker");
        JButton editButton = button("Edit Complaint");
        JButton deleteButton = button("Delete Complaint");
        JButton reportButton = button("Collection Report");
        JButton mapButton = button("Google Maps");
        JButton photoButton = button("View Waste Photo");
        JButton analyticsButton = button("Analytics Dashboard");

        refreshButton.addActionListener(e -> refresh.run());

        assignButton.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row < 0) {
                JOptionPane.showMessageDialog(frame,
                    "Select a complaint first.");
                return;
            }

            int id = Integer.parseInt(
                model.getValueAt(row, 0).toString().replace("C", ""));

            Complaint c = findComplaint(id);

            String worker = JOptionPane.showInputDialog(frame,
                "Enter worker name:");

            if (c != null && worker != null
                && !worker.trim().isEmpty()) {

                c.worker = worker.trim();
                c.status = "Assigned";
                c.collectorAssignmentSeen = false;

                saveData();
                refresh.run();

                JOptionPane.showMessageDialog(frame,
                    "Worker assigned successfully!");
            }
        });

        editButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(frame, "Select a complaint first.");
                return;
            }

            int id = Integer.parseInt(model.getValueAt(row, 0).toString().substring(1));
            Complaint c = findComplaint(id);
            if (c == null) return;

            JTextField citizenField = new JTextField(c.name == null ? "" : c.name, 20);
            JTextField locationField = new JTextField(c.location == null ? "" : c.location, 20);
            JTextField problemField = new JTextField(c.problem == null ? "" : c.problem, 20);
            JTextField workerField = new JTextField(c.worker == null ? "" : c.worker, 20);
            JComboBox<String> statusField = new JComboBox<>(
                new String[] {"Pending", "Assigned", "Completed"});
            statusField.setSelectedItem(c.status == null ? "Pending" : c.status);

            JPanel editForm = new JPanel(new GridLayout(0, 2, 8, 8));
            editForm.add(new JLabel("Citizen:")); editForm.add(citizenField);
            editForm.add(new JLabel("Location:")); editForm.add(locationField);
            editForm.add(new JLabel("Problem:")); editForm.add(problemField);
            editForm.add(new JLabel("Worker:")); editForm.add(workerField);
            editForm.add(new JLabel("Status:")); editForm.add(statusField);

            int result = JOptionPane.showConfirmDialog(frame, editForm,
                "Edit Complaint C" + c.id, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                if (citizenField.getText().trim().isEmpty()
                    || locationField.getText().trim().isEmpty()
                    || problemField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(frame,
                        "Citizen, location and problem cannot be empty.");
                    return;
                }

                String oldWorker = c.worker;
                c.name = citizenField.getText().trim();
                c.location = locationField.getText().trim();
                c.problem = problemField.getText().trim();
                c.worker = workerField.getText().trim();
                c.status = statusField.getSelectedItem().toString();
                if (oldWorker == null || !oldWorker.equalsIgnoreCase(c.worker)) {
                    c.collectorAssignmentSeen = false;
                }
                if ("Completed".equalsIgnoreCase(c.status)) {
                    if (c.completedAt == null || c.completedAt.isEmpty()) {
                        c.completedAt = new java.text.SimpleDateFormat(
                            "dd-MM-yyyy HH:mm").format(new java.util.Date());
                    }
                    c.adminCompletionSeen = false;
                } else {
                    c.completedAt = "";
                }
                saveData();
                refresh.run();
            }
        });

        deleteButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(frame, "Select a complaint first.");
                return;
            }

            int id = Integer.parseInt(model.getValueAt(row, 0).toString().substring(1));
            int confirm = JOptionPane.showConfirmDialog(frame,
                "Are you sure you want to delete complaint C" + id + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                complaints.removeIf(c -> c.id == id);
                saveData();
                refresh.run();
                JOptionPane.showMessageDialog(frame, "Complaint deleted successfully.");
            }
        });

        reportButton.addActionListener(e -> {
            int done = 0;

            for (Complaint c : complaints) {
                if (c.status.equals("Completed")) done++;
            }

            JOptionPane.showMessageDialog(frame,
                "COLLECTION REPORT\n\n"
                + "Total Complaints: " + complaints.size()
                + "\nCompleted: " + done
                + "\nRemaining: " + (complaints.size() - done));
        });

        mapButton.addActionListener(e -> openMap());

        photoButton.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row < 0) {
                JOptionPane.showMessageDialog(frame,
                    "Select a complaint first.");
                return;
            }

            int id = Integer.parseInt(
                model.getValueAt(row, 0).toString().replace("C", ""));

            Complaint c = findComplaint(id);

            if (c != null) openPhoto(c.photoPath);
        });

        analyticsButton.addActionListener(e -> showAnalytics());

        JPanel actions = new JPanel(new FlowLayout(
            FlowLayout.CENTER, 10, 8));
        actions.setBackground(BACKGROUND);

        actions.add(refreshButton);
        actions.add(assignButton);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(reportButton);
        actions.add(mapButton);
        actions.add(photoButton);
        actions.add(analyticsButton);

        page.add(header, BorderLayout.NORTH);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        page.add(actions, BorderLayout.SOUTH);

        pages.add(page, "admin");
        refresh.run();
        showPage("admin");
    }

    // Show new complaint and completed-work alerts to the administrator.
    static void showAdminNotifications() {
        StringBuilder message = new StringBuilder();
        int count = 0;

        for (Complaint c : complaints) {
            if (!c.adminNewComplaintSeen) {
                message.append("New complaint received: C")
                    .append(c.id).append(" - ")
                    .append(c.problem).append("\n");
                c.adminNewComplaintSeen = true;
                count++;
            }

            if ("Completed".equalsIgnoreCase(c.status)
                && !c.adminCompletionSeen) {
                message.append("Work completed: C")
                    .append(c.id).append(" - ")
                    .append(c.location).append("\n");
                c.adminCompletionSeen = true;
                count++;
            }
        }

        if (count > 0) {
            saveData();
            JOptionPane.showMessageDialog(frame, message.toString(),
                "Admin Notifications (" + count + ")",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Notification bell shared by citizen, admin and collector dashboards.
    static JButton notificationButton(String role, String worker) {
        JButton bell = button("\uD83D\uDD14 Notifications (" + notificationCount(role, worker) + ")");
        bell.addActionListener(e -> {
            showNotificationCenter(role, worker);
            bell.setText("\uD83D\uDD14 Notifications (" + notificationCount(role, worker) + ")");
        });
        return bell;
    }

    static int notificationCount(String role, String worker) {
        int count = 0;
        for (Complaint c : complaints) {
            if ("citizen".equals(role)
                && currentCitizenMobile != null
                && currentCitizenMobile.equals(c.mobile)
                && "Completed".equalsIgnoreCase(c.status)
                && !c.completionNotificationSeen) count++;

            if ("admin".equals(role)) {
                if (!c.adminNewComplaintSeen) count++;
                if ("Completed".equalsIgnoreCase(c.status)
                    && !c.adminCompletionSeen) count++;
            }

            if ("collector".equals(role)
                && worker != null && c.worker != null
                && c.worker.equalsIgnoreCase(worker)
                && !c.collectorAssignmentSeen) count++;
        }
        return count;
    }

    static void showNotificationCenter(String role, String worker) {
        StringBuilder messages = new StringBuilder();
        int unread = 0;

        for (Complaint c : complaints) {
            if ("citizen".equals(role)
                && currentCitizenMobile != null
                && currentCitizenMobile.equals(c.mobile)
                && "Completed".equalsIgnoreCase(c.status)) {
                boolean isNew = !c.completionNotificationSeen;
                messages.append(isNew ? "[NEW] " : "[READ] ")
                    .append("Complaint C").append(c.id)
                    .append(" has been completed\nProblem: ").append(safeText(c.problem))
                    .append("\nLocation: ").append(safeText(c.location))
                    .append("\nWorker: ").append(safeText(c.worker)).append("\n\n");
                if (isNew) { c.completionNotificationSeen = true; unread++; }
            }

            if ("admin".equals(role)) {
                boolean isNewComplaint = !c.adminNewComplaintSeen;
                messages.append(isNewComplaint ? "[NEW] " : "[READ] ")
                    .append("Complaint C").append(c.id).append(" received\nCitizen: ")
                    .append(safeText(c.name)).append("\nProblem: ").append(safeText(c.problem))
                    .append("\nLocation: ").append(safeText(c.location)).append("\n\n");
                if (isNewComplaint) { c.adminNewComplaintSeen = true; unread++; }

                if ("Completed".equalsIgnoreCase(c.status)) {
                    boolean isNewCompletion = !c.adminCompletionSeen;
                    messages.append(isNewCompletion ? "[NEW] " : "[READ] ")
                        .append("Work completed for complaint C").append(c.id)
                        .append("\nLocation: ").append(safeText(c.location))
                        .append("\nCollector: ").append(safeText(c.worker)).append("\n\n");
                    if (isNewCompletion) { c.adminCompletionSeen = true; unread++; }
                }
            }

            if ("collector".equals(role) && worker != null
                && c.worker != null && c.worker.equalsIgnoreCase(worker)
                && !"Not Assigned".equalsIgnoreCase(c.worker)) {
                boolean isNewAssignment = !c.collectorAssignmentSeen;
                messages.append(isNewAssignment ? "[NEW] " : "[READ] ")
                    .append("Work assigned - C").append(c.id)
                    .append("\nLocation: ").append(safeText(c.location))
                    .append("\nProblem: ").append(safeText(c.problem)).append("\n\n");
                if (isNewAssignment) { c.collectorAssignmentSeen = true; unread++; }
            }
        }

        if (unread > 0) saveData();
        if (messages.length() == 0) messages.append("No notifications yet.");
        else messages.insert(0, "Unread notifications: " + unread + "\n\n");

        JTextArea area = new JTextArea(messages.toString(), 14, 46);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Arial", Font.PLAIN, 14));
        JScrollPane scroll = new JScrollPane(area);
        JOptionPane.showMessageDialog(frame, scroll,
            "Notifications - " + role.substring(0, 1).toUpperCase() + role.substring(1),
            JOptionPane.INFORMATION_MESSAGE);
    }

    static JPanel statCard(String title, JLabel value) {
        JPanel p = whitePanel();
        p.setLayout(new GridLayout(2, 1, 5, 5));

        JLabel name = new JLabel(title);
        name.setFont(new Font("Arial", Font.BOLD, 12));
        name.setForeground(DARK_GREEN);

        value.setFont(new Font("Arial", Font.BOLD, 27));
        value.setForeground(GREEN);

        p.add(name);
        p.add(value);

        return p;
    }

    static void updateStats() {
        if (totalLabel == null) return;

        int pending = 0;
        int assigned = 0;
        int completed = 0;

        for (Complaint c : complaints) {
            if (c.status.equals("Pending")) pending++;
            else if (c.status.equals("Assigned")) assigned++;
            else if (c.status.equals("Completed")) completed++;
        }

        totalLabel.setText("" + complaints.size());
        pendingLabel.setText("" + pending);
        assignedLabel.setText("" + assigned);
        completedLabel.setText("" + completed);
    }
    // ANALYTICS DASHBOARD
    static void showAnalytics() {

        int total = complaints.size();
        int pending = 0;
        int assigned = 0;
        int completed = 0;

        for (Complaint c : complaints) {
            if (c.status.equalsIgnoreCase("Pending")) {
                pending++;
            } else if (c.status.equalsIgnoreCase("Assigned")) {
                assigned++;
            } else if (c.status.equalsIgnoreCase("Completed")) {
                completed++;
            }
        }

        double completionRate =
            total == 0 ? 0 : completed * 100.0 / total;

        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(
            20, 20, 20, 20));

        JLabel title = heading("ECOTRACK ANALYTICS");
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel cards = new JPanel(new GridLayout(2, 2, 15, 15));
        cards.setBackground(BACKGROUND);

        cards.add(statCard("TOTAL COMPLAINTS",
            new JLabel(String.valueOf(total))));

        cards.add(statCard("PENDING COMPLAINTS",
            new JLabel(String.valueOf(pending))));

        cards.add(statCard("ASSIGNED COMPLAINTS",
            new JLabel(String.valueOf(assigned))));

        cards.add(statCard("COMPLETED COMPLAINTS",
            new JLabel(String.valueOf(completed))));

        JPanel progressPanel = whitePanel();
        progressPanel.setLayout(new GridLayout(0, 1, 10, 10));

        JLabel statusHeading = new JLabel("COMPLAINT STATUS");
        statusHeading.setFont(new Font("Arial", Font.BOLD, 17));
        statusHeading.setForeground(DARK_GREEN);

        JProgressBar pendingBar = new JProgressBar(0, 100);
        JProgressBar assignedBar = new JProgressBar(0, 100);
        JProgressBar completedBar = new JProgressBar(0, 100);

        pendingBar.setValue(total == 0 ? 0 :
            (int) (pending * 100.0 / total));

        assignedBar.setValue(total == 0 ? 0 :
            (int) (assigned * 100.0 / total));

        completedBar.setValue(total == 0 ? 0 :
            (int) (completed * 100.0 / total));

        pendingBar.setStringPainted(true);
        assignedBar.setStringPainted(true);
        completedBar.setStringPainted(true);

        pendingBar.setString("Pending: " + pending);
        assignedBar.setString("Assigned: " + assigned);
        completedBar.setString("Completed: " + completed);

        completedBar.setForeground(GREEN);

        JLabel rateLabel = new JLabel(
            "Completion Rate: "
            + String.format("%.1f", completionRate) + "%");

        rateLabel.setFont(new Font("Arial", Font.BOLD, 20));
        rateLabel.setForeground(DARK_GREEN);

        progressPanel.add(statusHeading);
        progressPanel.add(pendingBar);
        progressPanel.add(assignedBar);
        progressPanel.add(completedBar);
        progressPanel.add(rateLabel);

        JButton closeButton = button("Close Dashboard");
        closeButton.addActionListener(e -> {
            showPage("admin");
        });

        JPanel bottom = new JPanel();
        bottom.setBackground(BACKGROUND);
        bottom.add(closeButton);

        panel.add(title, BorderLayout.NORTH);
        panel.add(cards, BorderLayout.CENTER);
        panel.add(progressPanel, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BACKGROUND);
        wrapper.add(panel, BorderLayout.CENTER);
        wrapper.add(bottom, BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(frame,
            wrapper,
            "Analytics Dashboard",
            JOptionPane.PLAIN_MESSAGE);
    }

    // WORKER LOGIN
    static void workerLogin() {
        String name = JOptionPane.showInputDialog(frame,
            "Enter your worker name:");

        if (name != null && !name.trim().isEmpty()) {
            workerPage(name.trim());
        }
    }

    // WORKER DASHBOARD
    static void workerPage(String worker) {
        JPanel page = new JPanel(new BorderLayout(10,10));
        page.setBackground(BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(
            15,20,15,20));

        JButton back = button("← Back to Home");
        back.addActionListener(e -> showPage("home"));

        JPanel top = dashboardHeader(back, "WORKER DASHBOARD - " + worker,
            "collector", worker);

        String[] columns = {
            "ID", "Location", "Problem", "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(model);
        table.setRowHeight(32);
table.setFont(new Font("Arial", Font.PLAIN, 14));
table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
table.getTableHeader().setBackground(DARK_GREEN);
table.getTableHeader().setForeground(Color.WHITE);
        table.setRowHeight(32);

        Runnable refresh = () -> {
            model.setRowCount(0);

            for (Complaint c : complaints) {
                if (c.worker.equalsIgnoreCase(worker)) {
                    model.addRow(new Object[] {
                        "C" + c.id,
                        c.location,
                        c.problem,
                        c.status
                    });
                }
            }
        };

        JButton refreshButton = button("Refresh Work");
        JButton completeButton = button("Mark Completed");
        JButton photoButton = button("View Waste Photo");
        JButton locationButton = button("View Location on Map");

        refreshButton.addActionListener(e -> refresh.run());

        completeButton.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row < 0) {
                JOptionPane.showMessageDialog(frame,
                    "Select your assigned work.");
                return;
            }

            int id = Integer.parseInt(
                model.getValueAt(row, 0).toString().replace("C", ""));

            Complaint c = findComplaint(id);

            if (c != null) {
                c.status = "Completed";
                c.adminCompletionSeen = false;
                c.completedAt = new java.text.SimpleDateFormat(
                    "dd-MM-yyyy HH:mm").format(new java.util.Date());
                saveData();
                refresh.run();

                JOptionPane.showMessageDialog(frame,
                    "Work marked as completed!");
            }
        });

        photoButton.addActionListener(e -> {
            int row = table.getSelectedRow();

            if (row >= 0) {
                int id = Integer.parseInt(
                    model.getValueAt(row, 0).toString().replace("C", ""));

                Complaint c = findComplaint(id);

                if (c != null) openPhoto(c.photoPath);

            } else {
                JOptionPane.showMessageDialog(frame,
                    "Select a complaint first.");
            }
        });

        locationButton.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(frame,
                    "Select an assigned complaint to view its location.");
                return;
            }

            int id = Integer.parseInt(
                model.getValueAt(row, 0).toString().replace("C", ""));
            Complaint c = findComplaint(id);
            if (c != null) openComplaintLocation(c);
        });

        JPanel actions = new JPanel(new FlowLayout());
        actions.setBackground(BACKGROUND);
        actions.add(refreshButton);
        actions.add(completeButton);
        actions.add(photoButton);
        actions.add(locationButton);

        page.add(top, BorderLayout.NORTH);
        page.add(new JScrollPane(table), BorderLayout.CENTER);
        page.add(actions, BorderLayout.SOUTH);

        pages.add(page, "worker");
        refresh.run();
        showPage("worker");
    }

    // Show new work assignments to the matching collector.
    static void showCollectorNotifications(String worker) {
        StringBuilder message = new StringBuilder();
        int count = 0;

        for (Complaint c : complaints) {
            if (c.worker != null
                && c.worker.equalsIgnoreCase(worker)
                && !c.collectorAssignmentSeen) {
                message.append("New work assigned: C")
                    .append(c.id).append("\n")
                    .append("Location: ").append(c.location).append("\n")
                    .append("Problem: ").append(c.problem).append("\n\n");
                c.collectorAssignmentSeen = true;
                count++;
            }
        }

        if (count > 0) {
            saveData();
            JOptionPane.showMessageDialog(frame, message.toString(),
                "Collector Notifications (" + count + ")",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // COMPLAINT DATA CLASS
    static class Complaint implements Serializable {
        private static final long serialVersionUID = 1L;

        int id;
        String priority = "Medium";
        String name;
        String location;
        String problem;
        String worker;
        String status;
        String photoPath;
        String photoLocation;
        String mobile;
        String submittedAt;
        String completedAt;
        boolean completionNotificationSeen;
        boolean adminNewComplaintSeen;
        boolean adminCompletionSeen;
        boolean collectorAssignmentSeen;
    }

    // SAVE DATA
    static void saveData() {
        try {
            saveDataToDisk();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame,
                "Could not save data: " + e.getMessage());
        }
    }

    // Throws on failure so complaint submission can show an accurate result.
    static void saveDataToDisk() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(
            new FileOutputStream("complaints.dat"))) {
            out.writeObject(complaints);
            out.writeInt(nextId);
        }
    }

    // LOAD DATA
    @SuppressWarnings("unchecked")
    static void loadData() {
        File file = new File("complaints.dat");

        if (!file.exists()) return;

        try (ObjectInputStream in = new ObjectInputStream(
            new FileInputStream(file))) {

            complaints = (ArrayList<Complaint>) in.readObject();
            nextId = in.readInt();

        } catch (Exception e) {
            System.out.println("Could not load previous data: "
                + e.getMessage());
        }
    }

    // Open the selected complaint's location directly in Google Maps.
    static void openComplaintLocation(Complaint complaint) {
        if (complaint == null || complaint.location == null
            || complaint.location.trim().isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                "No location is saved for this complaint.");
            return;
        }

        try {
            String location = URLEncoder.encode(
                complaint.location, StandardCharsets.UTF_8);
            Desktop.getDesktop().browse(new URI(
                "https://www.google.com/maps/search/?api=1&query=" + location));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame,
                "Unable to open Google Maps: " + e.getMessage());
        }
    }

    // GOOGLE MAPS
    static void openMap() {
        if (complaints.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                "No complaint locations available.");
            return;
        }

        String[] locations = new String[complaints.size()];

        for (int i = 0; i < complaints.size(); i++) {
            locations[i] = "C" + complaints.get(i).id
                + " - " + complaints.get(i).location;
        }

        String selected = (String) JOptionPane.showInputDialog(
            frame,
            "Select a complaint location:",
            "Google Maps",
            JOptionPane.QUESTION_MESSAGE,
            null,
            locations,
            locations[0]);

        if (selected == null) return;

        for (Complaint c : complaints) {
            if (selected.startsWith("C" + c.id + " -")) {
                try {
                    String location = URLEncoder.encode(
                        c.location, StandardCharsets.UTF_8);

                    Desktop.getDesktop().browse(new URI(
                        "https://www.google.com/maps/search/?api=1&query="
                        + location));

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(frame,
                        "Unable to open Google Maps.");
                }

                return;
            }
        }
    }

    // VIEW WASTE PHOTO
    static void openPhoto(String path) {
        if (path == null || path.isEmpty()) {
            JOptionPane.showMessageDialog(frame,
                "No photo available.");
            return;
        }

        try {
            File photo = new File(path);

            if (!photo.exists()) {
                JOptionPane.showMessageDialog(frame,
                    "Photo not found.");
                return;
            }

            java.awt.image.BufferedImage original = ImageIO.read(photo);
            if (original == null) throw new IOException("Unsupported image format.");
            int maxWidth = 900, maxHeight = 650;
            double scale = Math.min(1.0, Math.min(
                maxWidth / (double) original.getWidth(),
                maxHeight / (double) original.getHeight()));
            int displayWidth = Math.max(1, (int) Math.round(original.getWidth() * scale));
            int displayHeight = Math.max(1, (int) Math.round(original.getHeight() * scale));
            Image image = original.getScaledInstance(displayWidth, displayHeight, Image.SCALE_SMOOTH);
            JLabel label = new JLabel(new ImageIcon(image));

            JOptionPane.showMessageDialog(frame,
                label, "Waste Photo", JOptionPane.PLAIN_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(frame,
                "Unable to open photo.");
        }
    }
}
