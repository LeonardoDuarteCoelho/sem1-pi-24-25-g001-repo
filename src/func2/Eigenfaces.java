package func2;

import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

import java.io.FileNotFoundException;
import java.util.Scanner;

public class Eigenfaces {
    public static void main(String[] args) throws FileNotFoundException {
        // Example, replace with a method to bring in the array of already defined images
        float[][] images = MainFunc2.allMatrixToVector(); // Image 3

        // Get the number of eigenfaces from the user
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter the number of eigenfaces: ");
        int numberEigenfaces = scanner.nextInt();

        // 1) Calculate mean face
        float[] meanFace = calculateMeanFace(images);

        // 2) Center images, subtracting mean face
        float[][] centeredImages = calculateCenteredImages(images, meanFace);

        // 3) Calculate the Covariance Matrix
        float[][] covarianceMatrix = calculateCovarianceMatrix(centeredImages);

        // 4) Do eigen decomposition
        double[][] eigenfaces = performEigenDecomposition(covarianceMatrix);

        // 5) Select the top eigenfaces based on user input
        float[][] selectedEigenfaces = selectTopKEigenfaces(eigenfaces, numberEigenfaces);

        // 6) Project the centered images onto selected eigenfaces
        float[][] projections = projectEigenfaces(centeredImages, selectedEigenfaces);

    }

    private static float[] calculateMeanFace(float[][] images) {
        int numImages = images.length;
        int imageSize = images[0].length;

        float[] meanFace = new float[imageSize];

        // Sum of the pixel values
        for (float[] image : images) {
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

    private static float[][] calculateCenteredImages(float[][] images, float[] meanFace) {
        int numImages = images.length;
        int imageSize = images[0].length;

        float[][] centeredImages = new float[numImages][imageSize];

        // Subtract mean face from every image
        for (int i = 0; i < numImages; i++) {
            for (int j = 0; j < imageSize; j++) {
                centeredImages[i][j] = images[i][j] - meanFace[j];
            }
        }

        return centeredImages;
    }

    private static float[][] calculateCovarianceMatrix(float[][] centeredImages) {
        int numImages = centeredImages.length;
        int imageSize = centeredImages[0].length;

        float[][] covarianceMatrix = new float[imageSize][imageSize];

        // Calculating the covariance using the method C = (X * X^T) / N
        for (int i = 0; i < imageSize; i++) {
            for (int j = 0; j < imageSize; j++) {
                float sum = 0.0F;
                for (int k = 0; k < numImages; k++) {
                    sum += centeredImages[k][i] * centeredImages[k][j];
                }
                covarianceMatrix[i][j] = sum / numImages;
            }
        }

        return covarianceMatrix;
    }

    private static double[][] performEigenDecomposition(float[][] covarianceMatrix) {
        int rows = covarianceMatrix.length;
        int cols = covarianceMatrix[0].length;
        double[][] doubleCovarianceMatrix = new double[rows][cols];

        // Convert each element from float to double
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                doubleCovarianceMatrix[i][j] = covarianceMatrix[i][j];
            }
        }

        // Using the library by converting into RealMatrix
        RealMatrix realCovarianceMatrix = MatrixUtils.createRealMatrix(doubleCovarianceMatrix);

        // Perform eigen decomposition using the library
        EigenDecomposition eigenDecomposition = new EigenDecomposition(realCovarianceMatrix);

        // Extract eigen vectors (eigenfaces)
        return eigenDecomposition.getV().getData();
    }

    private static float[][] selectTopKEigenfaces(double[][] eigenfaces, int k) {
        int numEigenfaces = eigenfaces[0].length;

        // Verifies that k is within the valid range
        if (k > numEigenfaces) {
            k = numEigenfaces;
        }

        // Select the top k eigenfaces (eigenvectors)
        float[][] selectedEigenfaces = new float[eigenfaces.length][k];
        for (int i = 0; i < eigenfaces.length; i++) {
            for (int j = 0; j < k; j++) {
                selectedEigenfaces[i][j] = (float) eigenfaces[i][j];
            }
        }

        return selectedEigenfaces;
    }

    private static float[][] projectEigenfaces(float[][] centeredImages, float[][] selectedEigenfaces) {
        int numImages = centeredImages.length;
        int numEigenfaces = selectedEigenfaces[0].length;

        float[][] projections = new float[numImages][numEigenfaces];

        // Project each centered image onto the selected eigenfaces
        for (int i = 0; i < numImages; i++) {         // Loop over images
            for (int j = 0; j < numEigenfaces; j++) { // Loop over eigenfaces
                projections[i][j] = 0.0F;             // Initialize weight
                for (int k = 0; k < centeredImages[0].length; k++) { // Dot product
                    projections[i][j] += centeredImages[i][k] * selectedEigenfaces[k][j];
                }
            }
        }

        return projections;
    }
}