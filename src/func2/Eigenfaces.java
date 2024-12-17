package func2;

import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

public class Eigenfaces {
    public static void main(String[] args) {
        // Example, replace with a method to bring in the array of already defined images
        double[][] images = {
                {255, 255, 255, 0, 0, 0, 255, 255, 255},  // Image 1
                {0, 0, 0, 255, 255, 255, 0, 0, 0},        // Image 2
                {255, 0, 0, 0, 255, 0, 0, 0, 255}         // Image 3
        };

        //1) Calculate mean face
        double[] meanFace = calculateMeanFace(images);

        //2) Center images, subtracting mean face
        double[][] centeredImages = calculateCenteredImages(images, meanFace);

        //3) Calculate the Covariance Matrix
        double[][] covarianceMatrix = calculateCovarianceMatrix(centeredImages);

        //4) Do eigen decomposition
        double[][] eigenfaces = performEigenDecomposition(covarianceMatrix);

        //5) Project the centered images onto eignevectors
        double[][] projections = projetctEigenfaces(centeredImages, eigenfaces);

    }

    private static double[] calculateMeanFace(double[][] images) {
        int numImages = images.length;
        int imageSize = images[0].length;

        double[] meanFace = new double[imageSize];

        //Sum of the pixel values
        for (double[] image : images) {
            for (int i = 0; i < imageSize; i++) {
                meanFace[i] += image[i];
            }
        }

        //Divide by the number of images
        for (int i = 0; i < imageSize; i++) {
            meanFace[i] /= numImages;
        }

        return meanFace;
    }

    private static double[][] calculateCenteredImages(double[][] images, double[] meanFace) {
        int numImages = images.length;
        int imageSize = images[0].length;

        double[][] centeredImages = new double[numImages][imageSize];

        //Subtract mean face to every image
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

        //Calculating the covariance using the method C = (X^T * X) / N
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

        // Extract eigen vectors
        return eigenDecomposition.getV().getData();
    }

    private static double[][] projetctEigenfaces(double[][] centeredImages, double[][] eigenfaces) {
        int numImages = centeredImages.length;
        int numEigenfaces = eigenfaces[0].length;

        double[][] projections = new double[numImages][numEigenfaces];

        // Project each centered image onto the eigenfaces
        for (int i = 0; i < numImages; i++) {
            for (int j = 0; j < numEigenfaces; j++) {
                projections[i][j] = 0.0;
                for (int k = 0; k < centeredImages[0].length; k++) {
                    projections[i][j] += centeredImages[i][k] * eigenfaces[k][j];
                }
            }
        }

        return projections;
    }

}
