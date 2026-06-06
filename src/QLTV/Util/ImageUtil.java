package QLTV.Util;

import java.awt.Image;
import java.io.*;
import java.nio.file.*;
import javax.swing.ImageIcon;

public class ImageUtil {

    // Tạo đường dẫn tuyệt đối đến thư mục người dùng: C:\Users\Tên_User\QLTV_Images
    private static final String IMAGE_DIR = System.getProperty("user.home") + File.separator + "QLTV_Images";

    public static String saveImage(File sourceFile) {
        try {
            File dir = new File(IMAGE_DIR);

            // Nếu ổ cứng chưa có thư mục này thì tự động tạo mới
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // Đặt tên file 
            String fileName = sourceFile.getName();
            Path dest = Paths.get(IMAGE_DIR, fileName);

            // Copy file từ nơi chọn vào ổ lưu trữ
            Files.copy(
                    sourceFile.toPath(),
                    dest,
                    StandardCopyOption.REPLACE_EXISTING
            );

            // Chỉ cần trả về tên file để lưu vào Database 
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
            
            // Lấy lại ảnh từ đường dẫn tuyệt đối trên ổ cứng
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