import java.io.IOException;
import java.util.Scanner;

public class GrayscaleArray {
    public static void arrayToJPG(int[][] greyscaleData,String dirPath,String fileName) {

        ImageWriter imageWriter = new ImageWriter();

        try {
            imageWriter.writeArrayAsImage(greyscaleData, dirPath, fileName);
            System.out.println("Image successfully written to: " + dirPath + "/" + fileName);
        } catch (IOException e) {
            System.err.println("Failed to write the image: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid pixel values in the array: " + e.getMessage());
        }
    }
}