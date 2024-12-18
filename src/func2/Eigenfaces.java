package func2;

import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;
import java.util.Scanner;

public class Eigenfaces {
    public static void main(String[] args) {
        // Example, replace with a method to bring in the array of already defined images
        double[][] images = {
                {255, 255, 255, 0, 0, 0, 255, 255, 255},  // Image 1
                {0, 0, 0, 255, 255, 255, 0, 0, 0},        // Image 2
                {255, 0, 0, 0, 255, 0, 0, 0, 255}         // Image 3
        };

        // Get the number of eigenfaces from the user
        Scanner scanner = new Scanner(System.in);
        System.out.print("Number of eigenfaces to use: ");
        int numberEigenfaces = scanner.nextInt();

        //1) Calculate mean face
        double[] meanFace = calculateMeanFace(images);

        //2) Center images, subtracting mean face
        double[][] centeredImages = calculateCenteredImages(images, meanFace);

        //3) Calculate the Covariance Matrix
        double[][] covarianceMatrix = calculateCovarianceMatrix(centeredImages);

        //4) Do eigen decomposition
        double[][] eigenfaces = performEigenDecomposition(covarianceMatrix);

        //5) Select the top eigenfaces based on user input
        double[][] selectedEigenfaces = selectTopKEigenfaces(eigenfaces, numberEigenfaces);

        //6) Project the centered images onto selected eigenfaces
        double[][] projections = projectEigenfaces(centeredImages, selectedEigenfaces);

        // Optional: print projections (if needed)
        System.out.println("Projections onto the selected eigenfaces:");
        for (double[] projection : projections) {
            for (double value : projection) {
                System.out.printf("%.2f ", value);
            }
            System.out.println();
        }
    }

    private static double[] calculateMeanFace(double[][] images) {
        int numImages = images.length;
        int imageSize = images[0].length;

        double[] meanFace = new double[imageSize];

        // Sum of the pixel values
        for (double[] image : images) {
            for (int i = 0; i < imageSize; i++) {
                meanFace[i] += image[i];
            }
        }

        // Divide by the number of images
        for (int i = 0; i < imageSize; i++) {
            meanFace[i] /= numImages;
        }

        return meanFace;
    }

    private static double[][] calculateCenteredImages(double[][] images, double[] meanFace) {
        int numImages = images.length;
        int imageSize = images[0].length;

        double[][] centeredImages = new double[numImages][imageSize];

        // Subtract mean face from every image
        for (int i = 0; i < numImages; i++) {
            for (int j = 0; j < imageSize; j++) {
                centeredImages[i][j] = images[i][j] - meanFace[j];
            }
        }

        return centeredImages;
    }

    private static double[][] calculateCovarianceMatrix(double[][] centeredImages) {
        int numImages = centeredImages.length;
        int imageSize = centeredImages[0].length;

        double[][] covarianceMatrix = new double[imageSize][imageSize];

        // Calculating the covariance using the method C = (X^T * X) / N
        for (int i = 0; i < imageSize; i++) {
            for (int j = 0; j < imageSize; j++) {
                double sum = 0.0;
                for (int k = 0; k < numImages; k++) {
                    sum += centeredImages[k][i] * centeredImages[k][j];
                }
                covarianceMatrix[i][j] = sum / numImages;
            }
        }

        return covarianceMatrix;
    }

    private static double[][] performEigenDecomposition(double[][] covarianceMatrix) {
        // Using the library by converting into RealMatrix
        RealMatrix realCovarianceMatrix = MatrixUtils.createRealMatrix(covarianceMatrix);

        // Perform eigen decomposition using the library
        EigenDecomposition eigenDecomposition = new EigenDecomposition(realCovarianceMatrix);

        // Extract eigen vectors (eigenfaces)
        return eigenDecomposition.getV().getData();
    }

    private static double[][] selectTopKEigenfaces(double[][] eigenfaces, int k) {
        int numEigenfaces = eigenfaces[0].length;

        // Verifies that k is within the valid range
        if (k > numEigenfaces) {
            k = numEigenfaces;
        }

        // Select the top k eigenfaces (eigenvectors)
        double[][] selectedEigenfaces = new double[eigenfaces.length][k];
        for (int i = 0; i < eigenfaces.length; i++) {
            for (int j = 0; j < k; j++) {
                selectedEigenfaces[i][j] = eigenfaces[i][j];
            }
        }

        return selectedEigenfaces;
    }

    private static double[][] projectEigenfaces(double[][] centeredImages, double[][] selectedEigenfaces) {
        int numImages = centeredImages.length;
        int numEigenfaces = selectedEigenfaces[0].length;

        double[][] projections = new double[numImages][numEigenfaces];

        // Project each centered image onto the selected eigenfaces
        for (int i = 0; i < numImages; i++) {
            for (int j = 0; j < numEigenfaces; j++) {
                projections[i][j] = 0.0;
                for (int k = 0; k < centeredImages[0].length; k++) {
                    projections[i][j] += centeredImages[i][k] * selectedEigenfaces[k][j];
                }
            }
        }

        return projections;
    }
}