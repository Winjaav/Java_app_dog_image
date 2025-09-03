import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.*;

public class DogImageViewerApp {

    private JFrame frame;
    private JLabel imageLabel;
    private  JButton fetchButton;


    public DogImageViewerApp(){
        frame = new JFrame("Dog Image Viewer");
        imageLabel = new JLabel("", SwingConstants.CENTER);
        fetchButton = new JButton("Get a Dog Image");

        initializeUI();
    }           

    private void initializeUI(){
        frame.setSize(300, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setLayout(new BorderLayout());
        frame.add(imageLabel, BorderLayout.CENTER);
        fetchButton.addActionListener(new FetchImageListener());
        fetchButton.setFont(new Font("Arial", Font.BOLD, 16));
        frame.add(fetchButton, BorderLayout.SOUTH);

        frame.setVisible(true);
    }


    public static void main(String[] args){
        SwingUtilities.invokeLater(DogImageViewerApp::new);


    }

    private class FetchImageListener implements ActionListener{
        @Override
        public void actionPerformed(ActionEvent e){
            try{
                URL url = new URL("https://dog.ceo/api/breeds/image/random");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                InputStream inputStream = conn.getInputStream();
                StringBuilder content = new StringBuilder();
                int ch;
                while ((ch = inputStream.read())!=-1){
                    content.append((char) ch);
                }
                inputStream.close();
                conn.disconnect();
                String imageUrl = extractImageUrlFromJson(content.toString());
                displayImage(imageUrl);


            }catch (Exception ex){
                JOptionPane.showMessageDialog(frame, "Ошибка получения картинки собаки.");
            }

        }

        private String extractImageUrlFromJson(String jsonResponse){
            Pattern pattern = Pattern.compile("\"message\":\"(.*?)\"");
            Matcher matcher = pattern.matcher(jsonResponse);
            if (matcher.find()) {
                return matcher.group(1).replace("\\","");
            }
            throw new IllegalArgumentException("Invalid JSON response");
        }

        private void displayImage(String imageUrl){
            try{
                URL url = new URL(imageUrl);
                ImageIcon imageIcon = new ImageIcon(url);
                Image image = imageIcon.getImage();

                Image scaledImage = image.getScaledInstance(frame.getWidth(), frame.getHeight(), Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImage));
                imageLabel.repaint();

            }catch (Exception e){
                 JOptionPane.showMessageDialog(frame, "Ошибка при отображении картинки собаки.");
            }

        }
    }

}
