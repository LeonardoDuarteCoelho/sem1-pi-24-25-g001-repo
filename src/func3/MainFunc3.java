package func3;

import func2.Eigenfaces;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Scanner;

import static mathOps.MathOps.*;

public class MainFunc3 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Step 1: Get directories and parameters
        System.out.print("Enter the path to the directory containing the database images: ");
        String databaseDirPath = scanner.nextLine();
        System.out.print("Enter the path to the target image: ");
        String targetImagePath = scanner.nextLine();
        System.out.print("Enter the number of eigenfaces to use: ");
        int numEigenfaces = scanner.nextInt();

        // Step 2: Load images from the database
        File[] imageFiles = getImageFiles(databaseDirPath);
        if (imageFiles == null || imageFiles.length == 0) {
            System.err.println("No images found in the database directory.");
            return;
        }
        double[][] databaseImages = loadImagesFromFiles(imageFiles);

        // Step 3: Compute mean face and eigenfaces
        double[][] transposedDatabaseImages = transposeMatrix(databaseImages);
        double[] meanFace = Eigenfaces.calculateMeanFace(transposedDatabaseImages);
        double[][] centeredImages = Eigenfaces.calculateCenteredImages(transposedDatabaseImages, meanFace);
        double[][] covarianceMatrix = Eigenfaces.calculateSmallCovarianceMatrix(centeredImages);
        double[][] eigenfaces = Eigenfaces.calculateEigenfaces(centeredImages, Eigenfaces.performEigenDecomposition(covarianceMatrix));
        double[][] selectedEigenfaces = Eigenfaces.selectTopKEigenfaces(eigenfaces, numEigenfaces);

        // Step 4: Process target image
        double[] targetImage = loadPngAsGrayscale(targetImagePath);
        if (targetImage == null) {
            System.err.println("Failed to load the target image. Exiting.");
            return;
        }
        if (targetImage.length != meanFace.length) {
            System.err.println("Error: Target image resolution does not match the database images.");
            return;
        }
        double[] targetCentered = centerImage(targetImage, meanFace);
        double[] targetWeights = projectImage(targetCentered, selectedEigenfaces);

        // Step 5: Compute weights for database images
        double[][] databaseWeights = computeWeightsForDatabase(centeredImages, selectedEigenfaces);

        // TODO: Print weights are for debugging. Remove later!
        System.out.print("\nTarget Weights: ");
        printVector(targetWeights);
        System.out.println("\n\nDatabase Weights:");
        for (int i = 0; i < databaseWeights.length; i++) {
            System.out.printf("Image %d: ", i + 1);
            printVector(databaseWeights[i]);
            System.out.println();
        }
        // ----------------------------------------------------

        // Step 6: Find the closest image
        int closestIndex = findClosestImage(targetWeights, databaseWeights);

        // Step 7: Output results
        System.out.println("\nNumber of eigenfaces used: " + numEigenfaces);
        System.out.print("Weights of the target image (Ωnova): ");
        printVector(targetWeights);
        System.out.println();
        System.out.println("\nDistances to database images:");
        for (int i = 0; i < databaseWeights.length; i++) {
            double distance = EuclideanDistance.calculateEuclideanDistance(targetWeights, databaseWeights[i]);
            System.out.printf("Image %d: Distance = %.2f\n", i + 1, distance);
        }
        System.out.printf("\nClosest image index: Image %d\n", (closestIndex + 1));
    }

    /// Helper to get image files from a directory
    private static File[] getImageFiles(String dirPath) {
        File dir = new File(dirPath);
        if (!dir.exists() || !dir.isDirectory()) {
            return null;
        }
        return dir.listFiles((file, name) -> name.toLowerCase().endsWith(".png"));
    }

    /// Helper to load images as vectors from PNG files
    private static double[][] loadImagesFromFiles(File[] imageFiles) {
        double[][] images = new double[imageFiles.length][];
        for (int i = 0; i < imageFiles.length; i++) {
            images[i] = loadPngAsGrayscale(imageFiles[i].getAbsolutePath());
        }
        return images;
    }

    /// Helper to load a grayscale image from a PNG file
    private static double[] loadPngAsGrayscale(String imagePath) {
        try {
            BufferedImage img = ImageIO.read(new File(imagePath));
            if (img == null) {
                throw new IOException("The provided file is not a valid PNG image.");
            }

            int width = img.getWidth();
            int height = img.getHeight();
            double[] vectorizedImage = new double[width * height];

            // Convert each pixel to grayscale intensity
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int rgb = img.getRGB(x, y);
                    int red = (rgb >> 16) & 0xFF;
                    int green = (rgb >> 8) & 0xFF;
                    int blue = rgb & 0xFF;

                    // Average RGB values to compute grayscale intensity
                    vectorizedImage[y * width + x] = (red + green + blue) / 3.0;
                }
            }
            return vectorizedImage;
        } catch (IOException e) {
            System.err.println("Error loading PNG image: " + imagePath + ". " + e.getMessage());
            return null;
        }
    }

    /// Helper to center a single image
    private static double[] centerImage(double[] image, double[] meanFace) {
        double[] centered = new double[image.length];
        for (int i = 0; i < image.length; i++) {
            centered[i] = image[i] - meanFace[i];
        }
        return centered;
    }

    /// Helper to project a single image onto eigenfaces
    private static double[] projectImage(double[] centeredImage, double[][] selectedEigenfaces) {
        return Eigenfaces.projectImage(centeredImage, selectedEigenfaces);
    }

    /// Helper to compute weights for all database images
    private static double[][] computeWeightsForDatabase(double[][] centeredImages, double[][] selectedEigenfaces) {
        int numImages = centeredImages[0].length; // Number of images
        int numEigenfaces = selectedEigenfaces.length; // Number of eigenfaces

        double[][] weights = new double[numImages][numEigenfaces];
        for (int i = 0; i < numImages; i++) {
            double[] centeredImage = new double[centeredImages.length];
            for (int j = 0; j < centeredImages.length; j++) {
                centeredImage[j] = centeredImages[j][i];
            }
            weights[i] = Eigenfaces.projectImage(centeredImage, selectedEigenfaces);
        }
        return weights;
    }

    /// Based on the weight of the images, find the lowest weight and return the index
    /// of this minimum value inside the array
    public static int findClosestImage(double[] targetWeights, double[][] baseWeights) {
        int closestIndex = 0;
        double minDistance = EuclideanDistance.calculateEuclideanDistance(targetWeights, baseWeights[0]);

        for (int i = 1; i < baseWeights.length; i++) {
            double distance = EuclideanDistance.calculateEuclideanDistance(targetWeights, baseWeights[i]);
            if (distance < minDistance) {
                minDistance = distance;
                closestIndex = i;
            }
        }
        return closestIndex;
    }
}
