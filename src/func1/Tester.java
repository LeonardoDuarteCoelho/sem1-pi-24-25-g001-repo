package func1;

import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

import java.io.FileNotFoundException;
import java.util.Scanner;

import static mathops.MathOps.*;
import static mathops.MathOps.printMatrix;

public class Tester {
    public static void main(String[] args) throws FileNotFoundException {
        Scanner input = new Scanner(System.in);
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
        double[][] transposedEigenvectorsArray = getTransposedEigenvectorsMatrix(eigenDecomposition, eigenvectorsArray);
        int[] sortedIndices = getSortedIndicesByAbsoluteEigenvalues(eigenvaluesArray);

        // Prints the matrices and eigenvalues used ==> WILL BE REMOVED
        printResults(
                eigenvaluesArray, eigenvectorsArray, transposedEigenvectorsArray
        );


        int numberOfValues = getUserInput(mainMatrix[0].length);
        if (numberOfValues <= 0) {
            System.out.println("ERROR: Number of eigenvalues must be GREATER than 0 and LESS than the number of columns!");
        } else {
            reduceAndReconstructMatrix(
                    rawMainMatrix, eigenvectorsArray, eigenvaluesArray, numberOfValues, sortedIndices);
        }
    }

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

    public static double[][] getEigenvaluesMatrix(EigenDecomposition eigenDecomposition) {
        return eigenDecomposition.getD().getData();
    }

    public static double[][] getEigenvectorsMatrix(EigenDecomposition eigenDecomposition) {
        return eigenDecomposition.getV().getData();
    }

    public static double[][] getTransposedEigenvectorsMatrix(EigenDecomposition eigenDecomposition, double[][] eigenvectorsArray) {
        return transposeMatrix(eigenvectorsArray);
    }

    private static int[] getSortedIndicesByAbsoluteEigenvalues(double[][] eigenvaluesArray) {
        int size = eigenvaluesArray.length;
        double[] eigenvalues = new double[size];
        int[] indices = new int[size];
        // Extract eigenvalues and initialize indices
        for (int i = 0; i < size; i++) {
            eigenvalues[i] = Math.abs(eigenvaluesArray[i][i]);
            indices[i] = i;
        }
        // Sort indices using simple bubble sort (or any sorting algorithm)
        for (int i = 0; i < size - 1; i++) {
            for (int j = 0; j < size - i - 1; j++) {
                if (eigenvalues[indices[j]] < eigenvalues[indices[j + 1]]) {
                    // Swap indices
                    int temp = indices[j];
                    indices[j] = indices[j + 1];
                    indices[j + 1] = temp;
                }
            }
        }
        return indices;
    }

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

    private static double[][] selectEigenvaluesMatrix(double[][] eigenvaluesArray, int numberOfValues, int[] sortedIndices) {
        double[][] selectedMatrix = new double[numberOfValues][numberOfValues];
        for (int i = 0; i < numberOfValues; i++) {
            selectedMatrix[i][i] = eigenvaluesArray[sortedIndices[i]][sortedIndices[i]];
        }
        return selectedMatrix;
    }

    private static double[][] reduceMatrixP(double[][] eigenvectorsArray, int numberOfValues, int[] sortedIndices) {
        return selectTopK(eigenvectorsArray, numberOfValues, sortedIndices);
    }

    private static double[][] reduceMatrixD(double[][] eigenvaluesArray, int numberOfValues, int[] sortedIndices) {
        return selectEigenvaluesMatrix(eigenvaluesArray, numberOfValues, sortedIndices);
    }

    private static double[][] transposeReducedMatrixP(double[][] reducedEigenvectorsArray) {
        return transposeMatrix(reducedEigenvectorsArray);
    }

    private static double[][] approximationOfMainMatrix(double[][] reducedEigenvectorsArray, double[][] reducedEigenvaluesArray, double[][] transposeReducedMatrix) {
        double[][] temporaryMultiplication = multiplyMatrices(reducedEigenvectorsArray, reducedEigenvaluesArray);
        return multiplyMatrices(temporaryMultiplication, transposeReducedMatrix);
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

    // TODO: Printers ==> THIS PART WILL BE REMOVED/ JUST TO CONFIRM THE RESULTS
    private static void printResults(double[][] eigenvaluesMatrix, double[][] eigenvectorsMatrix, double[][] transposedEigenvectorsMatrix) {
        System.out.println("Eigenvalues matrix D:");
        printMatrix(eigenvaluesMatrix);

        System.out.println("Eigenvectors matrix P:");
        printMatrix(eigenvectorsMatrix);

        System.out.println("Transposed eigenvectors matrix P:");
        printMatrix(transposedEigenvectorsMatrix);

        System.out.println("Eigenvalues obtained:");
        for (int i = 0; i < eigenvaluesMatrix.length; i++) {
            System.out.printf("Eigenvalue %d : %.3f \n", i + 1, eigenvaluesMatrix[i][i]);
        }
    }

    // TODO: Prints matrix reduction and reconstruction ==> THIS WILL BE REMOVED/ JUST TO CONFIRM THE RESULTS
    private static void reduceAndReconstructMatrix(
            int[][] rawMainMatrix,
            double[][] eigenvectorsArray,
            double[][] eigenvaluesArray,
            int numberOfValues,
            int[] sortedIndices) {
        System.out.println("Reduction of Matrix P:");
        double[][] reducedEigenvectorsArray = selectTopK(eigenvectorsArray, numberOfValues, sortedIndices);
        printMatrix(reducedEigenvectorsArray);

        System.out.println("Reduction of Matrix D:");
        double[][] reducedEigenvaluesArray = selectEigenvaluesMatrix(eigenvaluesArray, numberOfValues, sortedIndices);
        printMatrix(reducedEigenvaluesArray);

        System.out.println("Reduction of Matrix P transposed:");
        double[][] transposeReducedMatrix = transposeMatrix(reducedEigenvectorsArray);
        printMatrix(transposeReducedMatrix);

        System.out.println("Reduced Main Matrix:");
        double[][] rebuiltMatrix = approximationOfMainMatrix(reducedEigenvectorsArray, reducedEigenvaluesArray, transposeReducedMatrix);
        printMatrix(rebuiltMatrix);

        // Mean Absolute Error (MAE) calculation
        double reducedMainMatrixQualityMetric = calculateMAE(rawMainMatrix, rebuiltMatrix);
        System.out.println("Reduced Main Matrix quality:");
        System.out.println(reducedMainMatrixQualityMetric);
        System.out.println();
    }
}
