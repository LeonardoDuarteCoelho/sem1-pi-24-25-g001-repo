package mathops;

/// Math methods that will be used in all steps of the project. This class contain the following methods:
/// <br>
/// `.transposeMatrix()` - Receive a matrix and return the transposed matrix of said matrix
/// <br>
/// `.transposeVector()` - Receive a vector and return the transposed vector of said vector
public class MathOps {
    public static void main(String[] args) {
        // Matrizes de exemplo
        int[][] matrix1 = {
                {1, 2},
                {3, 4}
        };
        int[][] matrix2 = {
                {1, 5},
                {2, 4},
        };

        // Chamar o método para somar as matrizes
        int[][] resultado = MatrixSubtraction(matrix1, matrix2);

        // Exibir o resultado da soma
        System.out.println("Resultado da subtração:");
        for (int[] linha : resultado) {
            for (int elemento : linha) {
                System.out.print(elemento + " ");
            }
            System.out.println();
        }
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

    public static int[][] AddMatrix(int[][] matrix1, int[][] matrix2) {
        // check if the matrices have the same dimensions
        if (matrix1.length != matrix2.length || matrix1[0].length != matrix2[0].length){
            throw new IllegalArgumentException ("The matrices have different dimensions");
        }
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

    public static int[][] MatrixSubtraction(int[][] matrix1, int[][] matrix2) {
        if (matrix1.length != matrix2.length || matrix1[0].length != matrix2[0].length){
            throw new IllegalArgumentException ("The matrices have different dimensions");
        }
        int rows = matrix1.length;
        int cols = matrix1[0].length;
        int[][] subtraction = new int[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                subtraction[i][j] = matrix1[i][j] - matrix2[i][j];
            }
        }
        return subtraction;
    }
}
