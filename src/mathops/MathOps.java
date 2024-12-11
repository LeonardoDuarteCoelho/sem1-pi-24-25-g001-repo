package mathops;

/// Math methods that will be used in all steps of the project. This class contain the following methods:
/// <br>
/// `.transposeMatrix()` - Receive a matrix and return the transposed matrix of said matrix
/// <br>
/// `.transposeVector()` - Receive a vector and return the transposed vector of said vector
public class MathOps {
    public static void main(String[] args) {
        int[] testVector = {1, 2, 3};
        int[][] testM1 = {
            {1, 5, 2, 2, 0},
        };
        int[][] testM2 = {
            {1, 2, 3},
            {0, 4, 5},
            {8, 9, 0},
            {0, 2, 0},
            {3, 1, 7}
        };
        printMatrix(multiplyMatrices(testM1, testM2));
    }

    /// Receive a matrix as a parameter and returns the transposed matrix.
    public static int[][] transposeMatrix(int[][] matrix) {
        int rows = matrix.length;
        int cols = matrix[0].length;
        int[][] transposedMatrix = new int[cols][rows]; //

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                transposedMatrix[j][i] = matrix[i][j];
            }
        }
        return transposedMatrix;
    }

    /// Receive a vector as a parameter and returns the transposed vector.
    /// It will be returned as a `int[][]` type variable.
    public static int[][] transposeVector(int[] vector) {
        int[][] transposedVector = new int[vector.length][1];

        for (int i = 0; i < vector.length; i++) {
            transposedVector[i][0] = vector[i];
        }
        return transposedVector;
    }

    /// Receive two matrices and multiply them if they have same dimensions.
    /// If not, method doesn't multiply the matrices and returns an error.
    public static int[][] multiplyMatrices(int[][] m1, int[][] m2) {
        int nRows = m1.length;
        int nColumns = m2[0].length;
        int[][] result = new int[nRows][nColumns];

        for (int i = 0; i < nRows; i++) {
            for (int j = 0; j < nColumns; j++) {
                for (int k = 0; k < m2.length; k++) {
                    result[i][j] += m1[i][k] * m2[k][j];
                }
            }
        }
        return result;
    }

    /// DEBUG METHOD - TO BE REMOVED!
    public static void printMatrix(int[][] matrix) {
        for (int[] row : matrix) {
            for (int value : row) {
                System.out.print(value + " ");
            }
            System.out.println();
        }
        System.out.println();
    }
    
    public static int[][] MatrixSubtraction(int[][] matrix1, int[][] matrix2) {
        int rows = matrix1.length;
        int cols = matrix1[0].length;
        int[][] matrix2Negative = new int[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                matrix2Negative[i][j] *=-1;
            }
        }
        return matrixAdder(matrix1,matrix2Negative);
    }

    public static int[][] matrixAdder(int[][] matrix1, int[][] matrix2){
        checkMatrixCompatability(matrix1,matrix2);
        int rows = matrix1.length;
        int cols = matrix1[0].length;
        int[][] sum = new int[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                sum[i][j] = matrix1[i][j] + matrix2[i][j];
            }
        }
        return sum;
    }

    private static void checkMatrixCompatability(int[][] matrixOne, int[][] matrixTwo) {
        if (matrixOne.length != matrixTwo.length || matrixOne[0].length != matrixTwo[0].length){
            throw new IllegalArgumentException ("The matrices have different dimensions");
        }
    }
}
