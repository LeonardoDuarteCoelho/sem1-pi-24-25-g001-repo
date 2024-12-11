package func3;

import java.io.IOException;
import java.util.Scanner;

public class GrayscaleArray {
    public static void main(String[] args) {
        int[][] greyscaleData = {
                {0, 50, 100, 150, 200, 255},
                {255, 200, 150, 100, 50, 0},
                {128, 128, 128, 128, 128, 128},
                {255, 0, 255, 0, 255, 0},
                {0, 255, 0, 255, 0, 255}
        };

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