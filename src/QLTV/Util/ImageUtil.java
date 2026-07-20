package QLTV.Util;

import java.awt.Image;
import java.io.*;
import java.nio.file.*;
import java.util.UUID; 
import javax.swing.ImageIcon;

public class ImageUtil {

    // Tạo đường dẫn tuyệt đối đến thư mục người dùng: C:\Users\Tên_User\QLTV_Images
    private static final String IMAGE_DIR = System.getProperty("user.home") + File.separator + "QLTV_Images";

    public static String saveImage(File sourceFile) {
        try {
            File dir = new File(IMAGE_DIR);

            if (!dir.exists()) {
                dir.mkdirs();
            }

            // Ví dụ: 550e8400-e29b-41d4-a716-446655440000_anhsach.jpg
            String uniquePrefix = UUID.randomUUID().toString();
            String fileName = uniquePrefix + "_" + sourceFile.getName();
            
            Path dest = Paths.get(IMAGE_DIR, fileName);

            Files.copy(
                    sourceFile.toPath(),
                    dest,
                    StandardCopyOption.REPLACE_EXISTING
            );

            return fileName;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public static ImageIcon readAndResizeImage(String imageName, int width, int height) {
        try {
            if (imageName == null || imageName.isEmpty()) {
                return null;
            }
            
            String actualPath = IMAGE_DIR + File.separator + imageName;
            
            File file = new File(actualPath);
            if (!file.exists()) {
                return null; 
            }
            
            ImageIcon icon = new ImageIcon(file.getAbsolutePath());
            Image img = icon.getImage();
            Image scaledImg = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            
            return new ImageIcon(scaledImg);
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}