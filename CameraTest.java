import com.github.sarxos.webcam.Webcam;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import javax.imageio.ImageIO;

public class CameraTest {
    public static void main(String[] args) {
        Webcam webcam = Webcam.getDefault();

        if (webcam == null) {
            JOptionPane.showMessageDialog(null, "Camera not found!");
            return;
        }

        webcam.setViewSize(new Dimension(640, 480));
        webcam.open();

        JFrame frame = new JFrame("Smart Waste Camera");
        frame.setSize(700, 550);
        frame.setLayout(new BorderLayout());

        JLabel cameraLabel = new JLabel();
        JButton captureButton = new JButton("CAPTURE PHOTO");

        frame.add(cameraLabel, BorderLayout.CENTER);
        frame.add(captureButton, BorderLayout.SOUTH);

        Timer timer = new Timer(100, e ->
            cameraLabel.setIcon(new ImageIcon(webcam.getImage()))
        );
        timer.start();

        captureButton.addActionListener(e -> {
            try {
                File folder = new File("waste_photos");
                folder.mkdirs();

                File photo = new File(folder, "detected_waste.jpg");
                ImageIO.write(webcam.getImage(), "JPG", photo);

                JOptionPane.showMessageDialog(frame,
                    "Photo saved successfully!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame,
                    "Capture failed: " + ex.getMessage());
            }
        });

        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosed(java.awt.event.WindowEvent e) {
                timer.stop();
                webcam.close();
            }
        });

        frame.setVisible(true);
    }
}
