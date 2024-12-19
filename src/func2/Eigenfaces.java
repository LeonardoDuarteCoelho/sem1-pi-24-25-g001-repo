package func2;

import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

import java.io.FileNotFoundException;

public class Eigenfaces {
    public static void main(String[] args) throws FileNotFoundException {
        // Example, replace with a method to bring in the array of already defined images
        float[][] images = MainFunc2.allMatrixToVector(); // Image 3

        // Define the number of eigenfaces to use
        int numImages = images[0].length; // Number of images (columns)
        int numPixels = images.length;   // Number of pixels per image (rows)
        int numberEigenfaces = Math.min(numImages, numPixels);

        // 1) Calculate mean face
        float[] meanFace = calculateMeanFace(images);

        // 2) Center images, subtracting mean face
        float[][] centeredImages = calculateCenteredImages(images, meanFace);

        // 3) Calculate the Covariance Matrix (X^T X / N)
        double[][] covarianceMatrix = calculateSmallCovarianceMatrix(centeredImages);

        // 4) Perform eigen decomposition on the smaller covariance matrix
        EigenDecomposition eigenDecomposition = performEigenDecomposition(covarianceMatrix);

        // 5) Calculate the eigenfaces from the eigenvectors of the smaller covariance matrix
        float[][] eigenfaces = calculateEigenfaces(centeredImages, eigenDecomposition);

        // 6) Select the top k eigenfaces
        float[][] selectedEigenfaces = selectTopKEigenfaces(eigenfaces, numberEigenfaces);

        // Example of projecting a single image onto the eigenfaces
        float[] singleImage = centeredImages[0]; // MUDAR PARA A IMAGEM DADA NO INPUT
        float[] projectedWeights = projectImage(singleImage, selectedEigenfaces);

        // Print the projected weights for the image
        System.out.println("Projected Weights: ");
        for (int i = 1; i < projectedWeights.length+1; i++) {
            System.out.print("Image "+i+": ");
            System.out.print(projectedWeights[i-1]); //Prints the result rounded at 0.00
            System.out.println();
        }
    }

    public static double[] calculateMeanFace(double[][] matrixAllImages) {
        int numImages = matrixAllImages[0].length;
        int imageVetorSize = matrixAllImages.length;

        float[] meanFace = new float[imageVetorSize]; // It becomes a horizontal array of the vertical values

        // Media of the pixel values
        for (int i = 0; i < imageVetorSize; i++) {
            for (int j = 0; j < numImages; j++) {
                meanFace[i]+=matrixAllImages[i][j]/(float) numImages;
            }
        }

        return meanFace;
    }

    private static float[][] calculateCenteredImages(float[][] images, float[] meanFace) {
        int numImages = images[0].length; // Number of images (columns)
        int imageSize = images.length;    // Number of pixels per image (rows)

        float[][] centeredImages = new float[imageSize][numImages];

        // Subtract the mean face from each image (column-wise operation)
        for (int i = 0; i < numImages; i++) {
            for (int j = 0; j < imageSize; j++) {
                centeredImages[j][i] = images[j][i] - meanFace[j];
            }
        }

        return centeredImages;
    }

    private static double[][] calculateSmallCovarianceMatrix(float[][] centeredImages) {
        int numImages = centeredImages[0].length; // Number of images (columns)
        double[][] smallCovarianceMatrix = new double[numImages][numImages];

        // Calculate C' = X^T X / N
        for (int i = 0; i < numImages; i++) {
            for (int j = 0; j < numImages; j++) {
                double sum = 0.0;
                for (int k = 0; k < centeredImages.length; k++) {
                    sum += centeredImages[k][i] * centeredImages[k][j];
                }
                smallCovarianceMatrix[i][j] = sum / numImages;
            }
        }

        return smallCovarianceMatrix;
    }

    private static EigenDecomposition performEigenDecomposition(double[][] covarianceMatrix) {
        RealMatrix realCovarianceMatrix = MatrixUtils.createRealMatrix(covarianceMatrix);
        return new EigenDecomposition(realCovarianceMatrix);
    }

    private static float[][] calculateEigenfaces(float[][] centeredImages, EigenDecomposition eigenDecomposition) {
        double[] eigenvalues = eigenDecomposition.getRealEigenvalues();
        RealMatrix eigenvectors = eigenDecomposition.getV();

        int numImages = centeredImages[0].length;
        int numPixels = centeredImages.length;

        float[][] eigenfaces = new float[numPixels][numImages];

        for (int i = 0; i < numImages; i++) {
            double eigenvalue = eigenvalues[i];
            if (eigenvalue > 0) {
                double normalizationFactor = Math.sqrt(eigenvalue);
                for (int j = 0; j < numPixels; j++) {
                    eigenfaces[j][i] = (float) (centeredImages[j][i] / normalizationFactor);
                }
            }
        }

        return eigenfaces;
    }

    private static float[][] selectTopKEigenfaces(float[][] eigenfaces, int k) {
        int numEigenfaces = eigenfaces[0].length;

        // Verifies that k is within the valid range
        if (k > numEigenfaces) {
            k = numEigenfaces;
        }

        // Select the top k eigenfaces (eigenvectors)
        float[][] selectedEigenfaces = new float[eigenfaces.length][k];
        for (int i = 0; i < eigenfaces.length; i++) {
            for (int j = 0; j < k; j++) {
                selectedEigenfaces[i][j] = eigenfaces[i][j];
            }
        }

        return selectedEigenfaces;
    }

    private static float[] projectImage(float[] centeredImage, float[][] selectedEigenfaces) {
        int numEigenfaces = selectedEigenfaces[0].length;
        float[] projections = new float[numEigenfaces];

        // Project the centered image onto the eigenfaces
        for (int j = 0; j < numEigenfaces; j++) {
            for (int i = 0; i < centeredImage.length; i++) {
                projections[j] += centeredImage[i] * selectedEigenfaces[i][j];
            }
        }

        return projections;
    }
}