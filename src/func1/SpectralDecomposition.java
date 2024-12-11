package func1;

import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

import static mathops.MathOps.printMatrix;
import static mathops.MathOps.transposeMatrix;

import java.io.FileNotFoundException;

public class SpectralDecomposition {
    public static void main(String[] args) throws FileNotFoundException {
        // Create a RealMatrix from the symmetric matrix
        int[][] rawMainMatrix = SymmetricMatrixDecomposer.inputMatrix();
        if (rawMainMatrix == null) {
            System.out.println("Error: The input matrix is null. Please check the input file or format.");
            return;
        }

        // Convert the 2D array to a RealMatrix
        double[][] mainMatrix = convertToDoubleMatrix(rawMainMatrix);
        RealMatrix realMatrix = MatrixUtils.createRealMatrix(mainMatrix);

        // Perform eigen decomposition
        EigenDecomposition eigenDecomposition = new EigenDecomposition(realMatrix);

        //Creates all the matrices necessary for the spectral decomposition
        double[][] eigenvectorsArray = getEigenvectorsMatrix(eigenDecomposition);
        double[][] eigenvaluesArray = getEigenvaluesMatrix(eigenDecomposition);
        double[][] transposedP = getTransposedEigenvectorsMatrix(eigenDecomposition,eigenvectorsArray);

        //Prints the matrices and eigenvalues use ==> WILL BE REMOVED
        printResults(
                eigenvaluesArray, eigenvectorsArray, transposedP
        );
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

    public static double[][] getEigenvaluesMatrix(EigenDecomposition eigenDecomposition) {
        return eigenDecomposition.getD().getData();
    }

    public static double[][] getEigenvectorsMatrix(EigenDecomposition eigenDecomposition) {
        return eigenDecomposition.getV().getData();
    }

    public static double[][] getTransposedEigenvectorsMatrix(EigenDecomposition eigenDecomposition, double[][]eigenvectorsArray) {
        return transposeMatrix(eigenvectorsArray);
    }

    public static double[] getEigenValuesMatrix (EigenDecomposition eigenDecomposition, double[][] eigenvaluesMatrix){
        double[] eigenValuesArray = new double[eigenvaluesMatrix.length];
        for (int i = 0; i < eigenvaluesMatrix.length; i++) {
            eigenValuesArray[i] += eigenvaluesMatrix[i][i];
        }
        return eigenValuesArray;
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
}