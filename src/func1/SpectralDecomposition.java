package func1;

import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

import java.io.FileNotFoundException;
import java.util.Scanner;

import static mathops.MathOps.*;

// TODO: SEE ALL THE EXCEPTIONS THAT CAN HAPPEN; CORRECT THE OUTPUT - PUT ONLY THE NECESSARY INFORMATION; CHECK IF THE EIGENVALUES USED ARE THE BIGGEST; REVIEW THIS PART THOROUGHLY;

public class SpectralDecomposition {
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

        // Prints the matrices and eigenvalues used ==> WILL BE REMOVED
        printResults(
            eigenvaluesArray, eigenvectorsArray, transposedEigenvectorsArray
        );

        // TODO: THIS PART WILL BE REMOVED
        System.out.println();
        System.out.println("Insert the numbers of Eigenvalues you want to use:");
        int numberOfValues = input.nextInt();
        if (!isValidNumberOfEigenvalues(mainMatrix, numberOfValues)) {
            throw new IllegalArgumentException ("The number of eigenvalues must be GREATER than 0 and LESS than the number of columns.");
        } else {
            System.out.println("Reduction of Matrix P:");
            double[][] reducedEigenvectorsArray = selectTopK(eigenvectorsArray, numberOfValues);
            printMatrix(reducedEigenvectorsArray);
            System.out.println("Reduction of Matrix D:");
            double[][] reducedEigenvaluesArray = selectEigenvaluesMatrix(eigenvaluesArray, numberOfValues);
            printMatrix(reducedEigenvaluesArray);
            System.out.println("Reduction of Matrix P transposed:");
            double[][] transposeReducedMatrix = transposeMatrix(reducedEigenvectorsArray);
            printMatrix(transposeReducedMatrix);
            System.out.println("Reduced Main Matrix:");
            double[][] rebuiltMatrix = approximationOfMainMatrix(reducedEigenvectorsArray, reducedEigenvaluesArray, transposeReducedMatrix);
            printMatrix(rebuiltMatrix);
            // Mean Absolute Error (MAE/EAM) calculation:
            double reducedMainMatrixQualityMetric = calculateMAE(rawMainMatrix, rebuiltMatrix);
            System.out.println("Reduced Main Matrix quality:");
            System.out.println(reducedMainMatrixQualityMetric);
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

    private static boolean isValidNumberOfEigenvalues(double[][] mainMatrix, int numberOfValues) {
        int numColumns = mainMatrix[0].length;
        return numberOfValues > 0 && numberOfValues < numColumns;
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

    public static double[] getEigenValuesMatrix(EigenDecomposition eigenDecomposition, double[][] eigenvaluesMatrix) {
        int row = eigenvaluesMatrix.length;
        double[] eigenValuesArray = new double[row];
        for (int i = 0; i < eigenvaluesMatrix.length; i++) {
            eigenValuesArray[i] += eigenvaluesMatrix[i][i];
        }
        return eigenValuesArray;
    }

    private static boolean isValidNumberOfValues(double[][] mainMatrix, int numberOfValues) {
        return numberOfValues <= mainMatrix[0].length;
    }

    private static double[][] selectTopK(double[][] array, int numberOfValues) {
        int rows = array.length;
        double[][] selectedMatrix = new double[rows][numberOfValues];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < numberOfValues; j++) {
                selectedMatrix[i][j] = array[i][j];
            }
        }
        return selectedMatrix;
    }

    private static double[][] selectEigenvaluesMatrix(double[][] eigenvaluesArray, int numberOfValues) {
        double[][] selectedMatrix = new double[numberOfValues][numberOfValues];
        for (int i = 0; i < numberOfValues; i++) {
            for (int j = 0; j < numberOfValues; j++) {
                selectedMatrix[i][j] = eigenvaluesArray[i][j];
            }
        }
        return selectedMatrix;
    }

    private static double[][] approximationOfMainMatrix(double[][] reducedEigenvectorsArray, double[][] reducedEigenvaluesArray, double[][] transposeReducedMatrix) {
        double[][] temporaryMultiplication = multiplyMatrices(reducedEigenvectorsArray, reducedEigenvaluesArray);
        return multiplyMatrices(temporaryMultiplication, transposeReducedMatrix);
    }

    // Printers ==> THIS PART WILL BE REMOVED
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

        double[][] reducedEigenvectorsArray = selectTopK(eigenvectorsArray, numberOfValues);
        double[][] reducedEigenvaluesArray = selectEigenvaluesMatrix(eigenvaluesArray, numberOfValues);
        double[][] transposeReducedMatrix = transposeMatrix(reducedEigenvectorsArray);

        return approximationOfMainMatrix(reducedEigenvectorsArray, reducedEigenvaluesArray, transposeReducedMatrix);
    }

}