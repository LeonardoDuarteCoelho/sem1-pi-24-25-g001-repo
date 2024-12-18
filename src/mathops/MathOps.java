    package mathops;

    /// Linear algebra operations that will be used in all steps of the project.
    public class MathOps {
        public static void main(String[] args) {
            // Transpose Matrix Test
            double[][] testM1 = {
                {6, 4, 2},
                {0, 9, 4},
                {1, 1, 2}
            };
            System.out.println("\"testTransposeMatrix\" result: " + testTransposeMatrix(testM1));

            // Transpose Vector Test
            double[] testVector = {1, 2, 3};
            System.out.println("\"testTransposeVector\" result: " + testTransposeVector(testVector));

            // Add Matrices Test
            double[][] matrixA = {
                {1, 2},
                {3, 4}
            };
            double[][] matrixB = {
                {5, 6},
                {7, 8}
            };
            System.out.println("\"testAddMatrices\" result: " + testAddMatrices(matrixA, matrixB));

            // Subtract Matrices Test
            System.out.println("\"testSubtractMatrices\" result: " + testSubtractMatrices(matrixA, matrixB));

            // Multiply Matrices Test
            double[][] matrixC = {
                {1, 2, 3},
                {4, 5, 6}
            };
            double[][] matrixD = {
                {7, 8},
                {9, 10},
                {11, 12}
            };
            System.out.println("\"testMultiplyMatrices\" result: " + testMultiplyMatrices(matrixC, matrixD));
        }

        /// Receive a matrix as a parameter and returns the transposed matrix.
        public static double[][] transposeMatrix(double[][] matrix) {
            int rows = matrix.length;
            int cols = matrix[0].length;
            double[][] transposedMatrix = new double[cols][rows];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    transposedMatrix[j][i] = matrix[i][j];
                }
            }
            return transposedMatrix;
        }
        /// Unit test of `.tranposeMatrix()`
        public static boolean testTransposeMatrix(double[][] matrix) {
            double[][] expectedResult = {
                    {6, 0, 1},
                    {4, 9, 1},
                    {2, 4, 2}
            };
            double[][] result = transposeMatrix(matrix);
            return matricesAreEqual(result, expectedResult);
        }

        /// Receive a vector as a parameter and returns the transposed vector.
        /// It will be returned as a `int[][]` type variable.
        public static double[][] transposeVector(double[] vector) {
            double[][] transposedVector = new double[vector.length][1];
            for (int i = 0; i < vector.length; i++) {
                transposedVector[i][0] = vector[i];
            }
            return transposedVector;
        }
        /// Unit test of `.transposeVector()`
        public static boolean testTransposeVector(double[] vector) {
            double[][] expectedResult = {
                    {1},
                    {2},
                    {3}
            };
            double[][] result = transposeVector(vector);
            return matricesAreEqual(result, expectedResult);
        }

        /// Receive two matrices and multiply them if they have same dimensions.
        /// If not, method doesn't multiply the matrices and returns an error.
        public static double[][] multiplyMatrices(double[][] matrix1, double[][] matrix2) {
            checkMatricesDimensionsForMultiplication(matrix1, matrix2);
            int nRows = matrix1.length;
            int nColumns = matrix2[0].length;
            double[][] result = new double[nRows][nColumns];
            for (int i = 0; i < nRows; i++) {
                for (int j = 0; j < nColumns; j++) {
                    for (int k = 0; k < matrix2.length; k++) {
                        result[i][j] += matrix1[i][k] * matrix2[k][j];
                    }
                }
            }
            return result;
        }
        /// Unit test of `.multiplyMatrices()`
        public static boolean testMultiplyMatrices(double[][] matrix1, double[][] matrix2) {
            double[][] expectedResult = {
                    {58, 64},
                    {139, 154}
            };
            double[][] result = multiplyMatrices(matrix1, matrix2);
            return matricesAreEqual(result, expectedResult);
        }

        /// Perform a subtract operation to one matrix (1º parameter) with another matrix (2º parameter).
        public static double[][] subtractMatrices(double[][] matrix1, double[][] matrix2) {
            checkMatricesDimensions(matrix1, matrix2);
            int rows = matrix1.length;
            int cols = matrix1[0].length;
            double[][] result = new double[rows][cols];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    result[i][j] = matrix1[i][j] - matrix2[i][j];
                }
            }
            return result;
        }
        /// Unit test of `.subtractMatrices()`
        public static boolean testSubtractMatrices(double[][] matrix1, double[][] matrix2) {
            double[][] expectedResult = {
                    {-4, -4},
                    {-4, -4}
            };
            double[][] result = subtractMatrices(matrix1, matrix2);
            return matricesAreEqual(result, expectedResult);
        }

        /// Perform an addition operation between two matrices.
        public static double[][] addMatrices(double[][] matrix1, double[][] matrix2){
            checkMatricesDimensions(matrix1, matrix2);
            int rows = matrix1.length;
            int cols = matrix1[0].length;
            double[][] sum = new double[rows][cols];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    sum[i][j] = matrix1[i][j] + matrix2[i][j];
                }
            }
            return sum;
        }
        /// Unit test of `.addMatrices()`
        public static boolean testAddMatrices(double[][] matrix1, double[][] matrix2) {
            double[][] expectedResult = {
                    {6, 8},
                    {10, 12}
            };
            double[][] result = addMatrices(matrix1, matrix2);
            return matricesAreEqual(result, expectedResult);
        }

        /// Check if both matrices are equal (return true) or not (return false).
        public static boolean matricesAreEqual(double[][] matrix1, double[][] matrix2) {
            if (matrix1.length != matrix2.length || matrix1[0].length != matrix2[0].length) {
                return false;
            }
            for (int i = 0; i < matrix1.length; i++) {
                for (int j = 0; j < matrix1[i].length; j++) {
                    if (matrix1[i][j] != matrix2[i][j]) {
                        return false;
                    }
                }
            }
            return true;
        }

        /// Checks if two matrices have the same dimensions.
        public static void checkMatricesDimensions(double[][] matrix1, double[][] matrix2) {
            if (matrix1.length != matrix2.length || matrix1[0].length != matrix2[0].length) {
                throw new IllegalArgumentException ("The matrices have different dimensions.");
            }
        }

        /// Check if matrices are compatible for multiplication, considering that the first matrix (1º parameter)
        /// has the same number of columns than the numbers of rows of the second matrix (2º parameter).
        public static void checkMatricesDimensionsForMultiplication(double[][] matrix1, double[][] matrix2) {
            if (matrix1[0].length != matrix2.length) {
                throw new IllegalArgumentException ("The matrices cannot perform this multiplication operation.");
            }
        }

        /// DEBUG METHOD - TO BE REMOVED!
        public static void printMatrix(double[][] matrix) {
            for (double[] row : matrix) {
                for (double value : row) {
                    System.out.printf("%-8.3f",value);
                }
                System.out.println();
            }
            System.out.println();
        }
        //Calculation of the norm
        public static double normCalculation (double []vector){
            double sum = 0;
            for (int i = 0; i < vector.length; i++) {
                sum += vector[i] * vector[i];
            }
            return Math.sqrt(sum);
        }
    }
