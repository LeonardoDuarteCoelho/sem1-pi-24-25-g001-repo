package func2;

import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

import java.io.File;
import java.io.FileNotFoundException;

public class Eigenfaces {
    public static void main(String[] args) throws FileNotFoundException {
        // Example, replace with a method to bring in the array of already defined images
        double[][] images = MainFunc2.directoryToMatrixOfFiles(new File("examples\\exemploMatrizesImagensCSVFuncionalidades2e3")); // Image

        // Define the number of eigenfaces to use
        int numImages = images[0].length; // Number of images (columns)
        int numPixels = images.length;   // Number of pixels per image (rows)
        int numberEigenfaces = Math.min(numImages, numPixels);

        // 1) Calculate mean face
        double[] meanFace = calculateMeanFace(images);

        // 2) Center images, subtracting mean face
        double[][] centeredImages = calculateCenteredImages(images, meanFace);

        // 3) Calculate the Covariance Matrix (X^T X / N)
        double[][] covarianceMatrix = calculateSmallCovarianceMatrix(centeredImages);

        // 4) Perform eigen decomposition on the smaller covariance matrix
        EigenDecomposition eigenDecomposition = performEigenDecomposition(covarianceMatrix);

        // 5) Calculate the eigenfaces from the eigenvectors of the smaller covariance matrix
        double[][] eigenfaces = calculateEigenfaces(centeredImages, eigenDecomposition);

        // 6) Select the top k eigenfaces
        double[][] selectedEigenfaces = selectTopKEigenfaces(eigenfaces, numberEigenfaces);

        // Example of projecting a single image onto the eigenfaces
        double[] singleImage = centeredImages[0]; // MUDAR PARA A IMAGEM DADA NO INPUT
        double[] projectedWeights = projectImage(singleImage, selectedEigenfaces);

        // Print the projected weights for the image
        System.out.println("Projected Weights: ");
        for (int i = 0; i < projectedWeights.length; i++) {
            System.out.printf("Image %2d: ", i+1);
            System.out.printf("% .2f",(Math.round(projectedWeights[i]*100)/100.0)); //Prints the result rounded at 0.00
            System.out.println();
        }
    }

    public static double[] calculateMeanFace(double[][] matrixAllImages) {
        int numImages = matrixAllImages[0].length;
        int imageVetorSize = matrixAllImages.length;

        double[] meanFace = new double[imageVetorSize]; // It becomes a horizontal array of the vertical values

        // Media of the pixel values
        for (int i = 0; i < imageVetorSize; i++) {
            for (int j = 0; j < numImages; j++) {
                meanFace[i]+=matrixAllImages[i][j]/(double) numImages;
            }
        }

        return meanFace;
    }

    public static double[][] calculateCenteredImages(double[][] images, double[] meanFace) {
        int numImages = images[0].length; // Number of images (columns)
        int imageSize = images.length;    // Number of pixels per image (rows)

        double[][] centeredImages = new double[imageSize][numImages];

        // Subtract the mean face from each image (column-wise operation)
        for (int i = 0; i < numImages; i++) {
            for (int j = 0; j < imageSize; j++) {
                centeredImages[j][i] = images[j][i] - meanFace[j];
            }
        }

        return centeredImages;
    }

    public static double[][] calculateSmallCovarianceMatrix(double[][] centeredImages) {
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

    public static EigenDecomposition performEigenDecomposition(double[][] covarianceMatrix) {
        RealMatrix realCovarianceMatrix = MatrixUtils.createRealMatrix(covarianceMatrix);
        return new EigenDecomposition(realCovarianceMatrix);
    }

    public static double[][] calculateEigenfaces(double[][] centeredImages, EigenDecomposition eigenDecomposition) {
        double[] eigenvalues = eigenDecomposition.getRealEigenvalues();
        RealMatrix eigenvectors = eigenDecomposition.getV();

        int numImages = centeredImages[0].length;
        int numPixels = centeredImages.length;

        double[][] eigenfaces = new double[numPixels][numImages];

        for (int i = 0; i < numImages; i++) {
            double eigenvalue = eigenvalues[i];
            if (eigenvalue > 0) {
                double normalizationFactor = Math.sqrt(eigenvalue);
                for (int j = 0; j < numPixels; j++) {
                    eigenfaces[j][i] = (centeredImages[j][i] / normalizationFactor);
                }
            }
        }

        return eigenfaces;
    }

    public static double[][] selectTopKEigenfaces(double[][] eigenfaces, int k) {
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

    public static double[] projectImage(double[] centeredImage, double[][] selectedEigenfaces) {
        int numEigenfaces = selectedEigenfaces[0].length;
        double[] projections = new double[numEigenfaces];

        // Project the centered image onto the eigenfaces
        for (int j = 0; j < numEigenfaces; j++) {
            for (int i = 0; i < centeredImage.length; i++) {
                projections[j] += centeredImage[i] * selectedEigenfaces[i][j];
            }
        }

        return projections;
    }
}