    package mathOps;

    /// Linear algebra operations that will be used in all steps of the project.
    public class MathOps {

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

        /// Receive a vector as a parameter and returns the transposed vector.
        /// It will be returned as a `int[][]` type variable.
        public static double[][] transposeVector(double[] vector) {
            double[][] transposedVector = new double[vector.length][1];
            for (int i = 0; i < vector.length; i++) {
                transposedVector[i][0] = vector[i];
            }
            return transposedVector;
        }

        /// Receive two matrices and multiply them if they have same dimensions.
        /// If not, method doesn't multiply the matrices and returns an error.
        public static double[][] multiplyMatrices(double[][] matrix1, double[][] matrix2) {
            if (checkMatricesDimensionsForMultiplication(matrix1, matrix2)) {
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
            } else {
                System.out.println("ERROR: The matrices dimensions don't allow for multiplication.");
                return null;
            }
        }

        /// Perform a subtract operation to one matrix (1º parameter) with another matrix (2º parameter).
        public static double[][] subtractMatrices(double[][] matrix1, double[][] matrix2) {
            if (checkMatricesDimensions(matrix1, matrix2)) {
                int rows = matrix1.length;
                int cols = matrix1[0].length;
                double[][] result = new double[rows][cols];
                for (int i = 0; i < rows; i++) {
                    for (int j = 0; j < cols; j++) {
                        result[i][j] = matrix1[i][j] - matrix2[i][j];
                    }
                }
                return result;
            } else {
                System.out.println("ERROR: The matrices have different dimensions and therefore cannot subtract each other.");
                return null;
            }
        }

        /// Perform an addition operation between two matrices.
        public static double[][] addMatrices(double[][] matrix1, double[][] matrix2){
            if (checkMatricesDimensions(matrix1, matrix2)) {
                int rows = matrix1.length;
                int cols = matrix1[0].length;
                double[][] result = new double[rows][cols];
                for (int i = 0; i < rows; i++) {
                    for (int j = 0; j < cols; j++) {
                        result[i][j] = matrix1[i][j] + matrix2[i][j];
                    }
                }
                return result;
            } else {
                System.out.println("ERROR: The matrices have different dimensions and therefore cannot add each other.");
                return null;
            }
        }

        /// Check if both matrices are equal (return true) or not (return false).
        public static boolean matricesAreEqual(double[][] matrix1, double[][] matrix2) {
            if (!checkMatricesDimensions(matrix1, matrix2)) {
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

        /// Check if both vectors are equal (return true) or not (return false).
        public static boolean vectorsAreEqual(double[] vector1, double[] vector2) {
            if (!checkVectorsDimensions(vector1, vector2)) {
                return false;
            }
            for (int i = 0; i < vector1.length; i++) {
                if (vector1[i] != vector2[i]) {
                    return false;
                }
            }
            return true;
        }

        /// Checks if two matrices have the same dimensions.
        public static boolean checkMatricesDimensions(double[][] matrix1, double[][] matrix2) {
            return matrix1.length == matrix2.length && matrix1[0].length == matrix2[0].length;
        }

        /// Checks if two vectors have the same dimensions.
        public static boolean checkVectorsDimensions(double[] vector1, double[] vector2) {
            return vector1.length == vector2.length;
        }

        /// Check if matrices are compatible for multiplication, considering that the first matrix (1º parameter)
        /// has the same number of columns than the numbers of rows of the second matrix (2º parameter).
        public static boolean checkMatricesDimensionsForMultiplication(double[][] matrix1, double[][] matrix2) {
            return matrix1[0].length == matrix2.length;
        }

        /// Print into the console a matrix
        public static void printMatrix(double[][] matrix) {
            for (double[] row : matrix) {
                for (double value : row) {
                    System.out.printf("%-8.3f",value);
                }
                System.out.println();
            }
            System.out.println();
        }

        /// Print into the console a vector
        public static void printVector (double[] vector) {
            for (double value : vector) {
                System.out.printf("%8.2f ", value);
            }
            System.out.println();
        }

        /// Perform the norm calculation of a vector
        public static double normCalculation(double []vector){
            double sum = 0;
            for (int i = 0; i < vector.length; i++) {
                sum += vector[i] * vector[i];
            }
            return Math.sqrt(sum);
        }

        /// Convert `String[][]` to `double[][]`
        public static double[][] stringToDouble(String[][] stringArr) {
            int rows = stringArr.length;
            int cols = stringArr[0].length;
            double[][] matrixFinal = new double[rows][cols];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    matrixFinal[i][j] = Double.parseDouble(stringArr[i][j]);
                }
            }
            return matrixFinal;
        }

        /// Convert `double[][]` to `String[][]`
        public static String[][] doubleToString(double[][] doubleArr) {
            int rows = doubleArr.length;
            int cols = doubleArr[0].length;
            String[][] stringArray = new String[rows][cols];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    stringArray[i][j] = String.valueOf(doubleArr[i][j]);
                }
            }
            return stringArray;
        }
    }
