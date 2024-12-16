package func1;

import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

import java.io.FileNotFoundException;
import java.util.Scanner;

import static mathops.MathOps.*;

public class SpectralDecomposition {
    public static void main(String[] args) throws FileNotFoundException {
        // Pulling the 2D array data from the CSV file
        int[][] rawMainMatrix = SymmetricMatrixDecomposer.inputMatrix();

        // Convert the 2D array to a RealMatrix
        double[][] mainMatrix = convertToDoubleMatrix(rawMainMatrix); // Verified by the previous class once we join everything this will not be an error
        RealMatrix realMatrix = MatrixUtils.createRealMatrix(mainMatrix);

        // Perform eigen decomposition
        EigenDecomposition eigenDecomposition = new EigenDecomposition(realMatrix);

        // Creates all the matrices necessary for the spectral decomposition
        double[][] eigenvectorsArray = getEigenvectorsMatrix(eigenDecomposition);
        double[][] eigenvaluesArray = getEigenvaluesMatrix(eigenDecomposition);
        int[] sortedIndices = getSortedIndicesByAbsoluteEigenvalues(eigenvaluesArray);

        int numberOfValues = getUserInput(mainMatrix[0].length);
        if (numberOfValues <= 0) {
            throw new IllegalArgumentException ("ERROR: Number of eigenvalues must be GREATER than 0 and LESS OR EQUAL than the number of columns!");
        } else {
            double[][] rebuiltMatrix = performSpectralDecomposition(rawMainMatrix, numberOfValues);
            outputPrinter(numberOfValues,eigenvaluesArray,eigenvectorsArray,rawMainMatrix,rebuiltMatrix,sortedIndices);
        }
    }

    /// Converts an Integer Matrix into a Double Matrix
    private static double[][] convertToDoubleMatrix(int[][] rawMatrix) {
        int rows = rawMatrix.length;
        int columns = rawMatrix[0].length;
        double[][] doubleMatrix = new double[rows][columns];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                doubleMatrix[i][j] = rawMatrix[i][j];
            }
        }
        return doubleMatrix;
    }

    /// Gets valid user input for the number of eigenvalues
    private static int getUserInput(int maxEigenvalues) {
        Scanner input = new Scanner(System.in);
        System.out.println("Insert the number of Eigenvalues you want to use:");
        if (!input.hasNextInt()) {
            System.out.println("ERROR: Please enter a valid integer.");
            return -1;
        }

        int numberOfValues = input.nextInt();
        if (numberOfValues <= 0 || numberOfValues > maxEigenvalues) {
            return -1;
        }

        return numberOfValues;
    }

    /// Performs the Eigen Decomposition for the eigen values that compose the Matrix D
    public static double[][] getEigenvaluesMatrix(EigenDecomposition eigenDecomposition) {
        return eigenDecomposition.getD().getData();
    }

    /// Performs the Eigen Decomposition for the eigen vectors that compose the Matrix P
    public static double[][] getEigenvectorsMatrix(EigenDecomposition eigenDecomposition) {
        return eigenDecomposition.getV().getData();
    }

    /// Performs the transposition of the matrix P by a method develop on the MathOps class
    public static double[][] getTransposedEigenvectorsMatrix(EigenDecomposition eigenDecomposition, double[][] eigenvectorsArray) {
        return transposeMatrix(eigenvectorsArray);
    }

    ///  Computes the absolute value of each eigenvalue.
    /// Sorts the indices of the eigenvalues based on their absolute values in descending order.
    private static int[] getSortedIndicesByAbsoluteEigenvalues(double[][] eigenvaluesArray) {
        int size = eigenvaluesArray.length;
        double[] absoluteEigenvalues = new double[size];
        int[] indices = new int[size];
        // Extract eigenvalues and initialize indices
        for (int i = 0; i < size; i++) {
            absoluteEigenvalues[i] = Math.abs(eigenvaluesArray[i][i]);
            indices[i] = i;
        }
        for (int i = 0; i < size - 1; i++) {
            for (int j = 0; j < size - i - 1; j++) {
                if (absoluteEigenvalues[indices[j]] < absoluteEigenvalues[indices[j + 1]]) {
                    int temp = indices[j];
                    indices[j] = indices[j + 1];
                    indices[j + 1] = temp;
                }
            }
        }
        return indices;
    }

    /// The selectTopK method extracts the top numberOfValues columns from a 2D array based on the provided sortedIndices.
    /// It creates a new matrix containing these columns while preserving the row structure.
    private static double[][] selectTopK(double[][] array, int numberOfValues, int[] sortedIndices) {
        int rows = array.length;
        double[][] selectedMatrix = new double[rows][numberOfValues];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < numberOfValues; j++) {
                selectedMatrix[i][j] = array[i][sortedIndices[j]];
            }
        }
        return selectedMatrix;
    }

    /// The selectEigenvaluesMatrix method extracts the top numberOfValues eigenvalues from the provided eigenvaluesArray using the indices from sortedIndices.
    /// It constructs a new matrix with these selected eigenvalues on the diagonal, retaining their significance.
    private static double[][] selectEigenvaluesMatrix(double[][] eigenvaluesArray, int numberOfValues, int[] sortedIndices) {
        double[][] selectedMatrix = new double[numberOfValues][numberOfValues];
        for (int i = 0; i < numberOfValues; i++) {
            selectedMatrix[i][i] = eigenvaluesArray[sortedIndices[i]][sortedIndices[i]];
        }
        return selectedMatrix;
    }

    /// It first multiplies the reduced eigenvectors with their corresponding eigenvalues, then multiplies the resulting matrix with the transpose of the reduced eigenvectors to reconstruct the main matrix.
    private static double[][] approximationOfMainMatrix(double[][] reducedEigenvectorsArray, double[][] reducedEigenvaluesArray, double[][] transposeReducedMatrix) {
        double[][] temporaryMultiplication = multiplyMatrices(reducedEigenvectorsArray, reducedEigenvaluesArray);
        return multiplyMatrices(temporaryMultiplication, transposeReducedMatrix);
    }

    /// Perform all the steps of spectral decomposition and returns the reconstructed matrix.
    public static double[][] performSpectralDecomposition(int[][] mainMatrix, int numberOfValues) {
        double[][] mainMatrixDouble = convertToDoubleMatrix(mainMatrix);
        RealMatrix realMatrix = MatrixUtils.createRealMatrix(mainMatrixDouble);

        EigenDecomposition eigenDecomposition = new EigenDecomposition(realMatrix);
        double[][] eigenvectorsArray = getEigenvectorsMatrix(eigenDecomposition);
        double[][] eigenvaluesArray = getEigenvaluesMatrix(eigenDecomposition);

        // Get sorted indices by absolute eigenvalues
        int[] sortedIndices = getSortedIndicesByAbsoluteEigenvalues(eigenvaluesArray);

        // Select top K eigenvalues and corresponding eigenvectors
        double[][] reducedEigenvectorsArray = selectTopK(eigenvectorsArray, numberOfValues, sortedIndices);
        double[][] reducedEigenvaluesArray = selectEigenvaluesMatrix(eigenvaluesArray, numberOfValues, sortedIndices);
        double[][] transposeReducedMatrix = transposeMatrix(reducedEigenvectorsArray);

        return approximationOfMainMatrix(reducedEigenvectorsArray, reducedEigenvaluesArray, transposeReducedMatrix);
    }

    /// This method calculate the Mean Absolute Error (MAE) by getting the original matrix and
    /// its reduced form and ascertain, by returning a double-type value, the quality of the
    /// reconstructed matrix. The lower the decimal value, the higher the fidelity of reconstruction.
    public static double calculateMAE(int[][] originalMatrix, double[][] rebuiltMatrix) {
        double errorMetric = 0;
        int rows = originalMatrix.length;
        int columns = originalMatrix[0].length;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                errorMetric += Math.abs(originalMatrix[i][j] - rebuiltMatrix[i][j]);
            }
        }
        return errorMetric / (rows * columns);
    }

    /// Printer with the output that need to be shown in the command line.
    private static void outputPrinter(
            int numberOfValues,
            double[][] eigenvaluesArray,
            double[][] eigenvectorsArray,
            int[][] rawMainMatrix,
            double[][] rebuiltMatrix,
            int[] sortedIndices) {

        System.out.println("Spectral Decomposition Results:");
        System.out.println("----------------------------------------");
        System.out.printf("Number of Eigenvalues Used: %d%n", numberOfValues);

        System.out.println("\nTop Eigenvalues:");
        for (int i = 0; i < numberOfValues; i++) {
            System.out.printf("Eigenvalue %d: %.3f%n", i + 1, eigenvaluesArray[i][i]);
        }

        System.out.println("\nCorresponding Eigenvectors:");
        printMatrix(selectTopK(eigenvectorsArray, numberOfValues,sortedIndices));

        double EAM = calculateMAE(rawMainMatrix, rebuiltMatrix);
        System.out.printf("Mean Absolute Error (MAE): %.3f%n", EAM);

        System.out.println("\nReconstructed Matrix:");
        printMatrix(rebuiltMatrix);
    }
}