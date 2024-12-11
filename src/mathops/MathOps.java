package mathops;

/// Math methods that will be used in all steps of the project. This class contain the following methods:
/// <br>
/// `.transposeMatrix()` - Receive a matrix and return the transposed matrix of said matrix
/// <br>
/// `.transposeVector()` - Receive a vector and return the transposed vector of said vector
public class MathOps {
    public static void main(String[] args) {
        int[] testVector = {1, 2, 3};
        int[][] testSymmetricMatrix = {
                {4, 1, 3},
                {1, 5, 2},
                {3, 2, 6}
        };
    }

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

    private static int[][] transposeVector(int[] vector) {
        int[][] transposedVector = new int[vector.length][1];

        for (int i = 0; i < vector.length; i++) {
            transposedVector[i][0] = vector[i];
        }
        return transposedVector;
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
}
