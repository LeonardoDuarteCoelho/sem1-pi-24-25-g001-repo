import java.io.IOException;
import java.util.Scanner;

public class GrayscaleArray {
    public static void arrayToJPG(int[][] greyscaleData) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter the directory where the image should be saved: ");
        String dirPath = scanner.nextLine();

        System.out.print("Enter the file name (e.g., output_image.jpg): ");
        String fileName = scanner.nextLine();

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