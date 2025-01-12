import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

public class UnitTests {
    public static void main(String[] args) {
        // Grab Input Test
        System.out.println("\"testGrabInput\" result: " + testGrabInput());
        // Transpose Matrix Test
        System.out.println("\"testTransposeMatrix\" result: " + testTransposeMatrix());
        // Add Matrices Test
        System.out.println("\"testAddMatrices\" result: " + testAddMatrices());
        // Subtract Matrices Test
        System.out.println("\"testSubtractMatrices\" result: " + testSubtractMatrices());
        // Multiply Matrices Test
        System.out.println("\"testMultiplyMatrices\" result: " + testMultiplyMatrices());
        // Convert Integer to Double Matrix Test
        System.out.println("\"testConvertToDoubleMatrix\" result: " + testConvertMatrixIntToDouble());
        // Get Matrix Eigenvalues Test
        System.out.println("\"testGetEigenvaluesMatrix\" result: " + testGetEigenvaluesMatrix());
        // Get Matrix Eigenvectors Test
        System.out.println("\"testGetEigenvectorsMatrix\" result: " + testGetEigenvectorsMatrix());
        // Get Matrix Eigenfaces Test
        System.out.println("\"testEigenfacesCalculator\" result: " + testEigenfacesCalculator());
        // Calculate Mean Absolute Error Test
        System.out.println("\"testCalculateMAE\" result: " + testCalculateMAE());
        // Calculate Euclidean Distance Test
        System.out.println("\"testCalculateEuclideanDistance\" result: " + testCalculateEuclideanDistance());
        // Calculate Mean Face Test
        System.out.println("\"testCalculateMeanFace\" result: " + testCalculateMeanFace());
        // Calculate Centered Images Test
        System.out.println("\"testCalculateCenteredImages\" result: " + testCalculateCenteredImages());
        // Calculate Covariance Matrix Test
        System.out.println("\"testCalculateCovariance\" result: " + testCovarianceCalculator());
        // Eigen Decomposition Test
        System.out.println("\"testPerformEigenDecomposition\" result: " + testPerformEigenDecomposition());
        // Select Top "K" Eigenfaces Test
        System.out.println("\"testSelectTopKEigenfaces\" result: " + testSelectTopKEigenfaces());
    }



    /// Unit test of `grabInput()`
    public static boolean testGrabInput() {
        // Test non-interactive mode
        String[] args = {"-f", "3", "-k", "5"};
        String result = Main.grabInput(args, "-f");
        String expectedResult = "3";
        return result.equals(expectedResult);
    }

    /// Unit test of `tranposeMatrix()`
    public static boolean testTransposeMatrix() {
        double[][] input = {
                {6, 4, 2},
                {0, 9, 4},
                {1, 1, 2}
        };
        double[][] expectedResult = {
                {6, 0, 1},
                {4, 9, 1},
                {2, 4, 2}
        };
        double[][] result = Main.transposeMatrix(input);
        return Main.matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `multiplyMatrices()`
    public static boolean testMultiplyMatrices() {
        double[][] input1 = {
                {1, 2, 3},
                {4, 5, 6}
        };
        double[][] input2 = {
                {7, 8},
                {9, 10},
                {11, 12}
        };
        double[][] expectedResult = {
                {58, 64},
                {139, 154}
        };
        double[][] result = Main.multiplyMatrices(input1, input2);
        return Main.matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `subtractMatrices()`
    public static boolean testSubtractMatrices() {
        double[][] input1 = {
                {1, 2},
                {3, 4}
        };
        double[][] input2 = {
                {5, 6},
                {7, 8}
        };
        double[][] expectedResult = {
                {-4, -4},
                {-4, -4}
        };
        double[][] result = Main.subtractMatrices(input1, input2);
        return Main.matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `addMatrices()`
    public static boolean testAddMatrices() {
        double[][] input1 = {
                {1, 2},
                {3, 4}
        };
        double[][] input2 = {
                {5, 6},
                {7, 8}
        };
        double[][] expectedResult = {
                {6, 8},
                {10, 12}
        };
        double[][] result = Main.addMatrices(input1, input2);
        return Main.matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `convertMatrixIntToDouble()`
    public static boolean testConvertMatrixIntToDouble() {
        int[][] input = {
                {1, 2},
                {3, 4}
        };
        double[][] expectedResult = {
                {1.0, 2.0},
                {3.0, 4.0}
        };
        double[][] result = Main.convertMatrixIntToDouble(input);
        return Main.matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `getEigenvaluesMatrix()`
    public static boolean testGetEigenvaluesMatrix() {
        double[][] matrixData = {
                {4, 0},
                {0, 9}
        };
        RealMatrix matrix = MatrixUtils.createRealMatrix(matrixData);
        EigenDecomposition decomposition = new EigenDecomposition(matrix);
        double[][] result = Main.getEigenvaluesMatrix(decomposition);
        double[][] expectedResult = {
                {9.0, 0.0},
                {0.0, 4.0}
        };
        return Main.matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `getEigenvectorsMatrix()`
    public static boolean testGetEigenvectorsMatrix() {
        double[][] matrixData = {
                {4, 0},
                {0, 9}
        };
        RealMatrix matrix = MatrixUtils.createRealMatrix(matrixData);
        EigenDecomposition decomposition = new EigenDecomposition(matrix);
        double[][] result = Main.getEigenvectorsMatrix(decomposition);
        double[][] expectedResult = {
                {0.0, 1.0},
                {1.0, 0.0}
        };
        return Main.matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `eigenfacesCalculator()`
    public static boolean testEigenfacesCalculator() {
        final double TOLERANCE = 0.01;
        double[][] eigenvectors = {
            {1.0, 2.0},
            {3.0, 4.0},
            {5.0, 6.0}
        };
        double[][] expectedResult = {
            {0.17, 0.27},
            {0.51, 0.53},
            {0.85, 0.80}
        };
        double[][] result = Main.eigenfacesCalculator(eigenvectors);
        for (int i = 0; i < expectedResult.length; i++) { // Validate each eigenvalues.
            for (int j = 0; j < expectedResult[i].length; j++) {
                if (Math.abs(result[i][j] - expectedResult[i][j]) > TOLERANCE) {
                    return false;
                }
            }
        }
        return true;
    }

    /// Unit test of `calculateMAE()`
    public static boolean testCalculateMAE() {
        double[][] originalMatrix = {
                {1.0, 2.0},
                {3.0, 4.0}
        };
        double[][] rebuiltMatrix = {
                {1.1, 1.9},
                {3.0, 4.2}
        };
        double result = Main.calculateMAE(originalMatrix, rebuiltMatrix);
        double expectedResult = 0.10000000000000009;
        return result == expectedResult;
    }

    /// Unit test of `calculateEuclideanDistance()`
    public static boolean testCalculateEuclideanDistance() {
        double[] input1 = {1.5, 2.1};
        double[] input2 = {0.8, 1.3};
        double result = Main.calculateEuclideanDistance(input1, input2);
        double expectedResult = 1.063014581273465;
        return result == expectedResult;
    }

    /// Unit test of `calculateMeanFace()`
    public static boolean testCalculateMeanFace() {
        double[][] images = {
                {1.0, 2.0, 3.0},
                {4.0, 5.0, 6.0},
                {7.0, 8.0, 9.0}
        };
        double[] expectedResult = {2.0, 5.0, 8.0};
        double[] result = Main.calculateMediumVector(images);
        return Main.vectorsAreEqual(result, expectedResult);
    }

    /// Unit test of `calculateCenteredImages()`
    public static boolean testCalculateCenteredImages() {
        double[][] images = {
                {1.0, 2.0, 3.0},
                {4.0, 5.0, 6.0},
                {7.0, 8.0, 9.0}
        };
        double[] meanFace = {4.0, 5.0, 6.0};
        double[][] expectedResult = {
                {-3.0, -2.0, -1.0},
                {-1.0, 0.0, 1.0},
                {1.0, 2.0, 3.0}
        };
        double[][] result = Main.differenceBetweenImageMeanFace(images, meanFace);
        return Main.matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `calculateCovarianceMatrix()`
    public static boolean testCovarianceCalculator() {
        double[][] centeredImages = {
                {-3.0, -3.0, -3.0},
                {0.0, 0.0, 0.0},
                {3.0, 3.0, 3.0}
        };
        double[][] expectedCovarianceMatrix = {
                {6.0, 6.0, 6.0},
                {6.0, 6.0, 6.0},
                {6.0, 6.0, 6.0}
        };
        double[][] result = Main.covarianceCalculator(Main.matrixATAMultiplier(centeredImages));
        return Main.matricesAreEqual(result, expectedCovarianceMatrix);
    }

    /// Unit test of `performEigenDecomposition()`
    public static boolean testPerformEigenDecomposition() {
        final double TOLERANCE = 0.0001;
        double[][] covarianceMatrix = {
                {6.0, 6.0, 6.0},
                {6.0, 6.0, 6.0},
                {6.0, 6.0, 6.0}
        };
        double[] expectedEigenvalues = {18.0, 0.0, 0.0};
        EigenDecomposition decomposition = Main.performEigenDecomposition(covarianceMatrix);
        double[] resultEigenvalues = decomposition.getRealEigenvalues();
        for (int i = 0; i < expectedEigenvalues.length; i++) { // Validate each eigenvalues.
            if (Math.abs(resultEigenvalues[i] - expectedEigenvalues[i]) > TOLERANCE) {
                return false;
            }
        }
        return true;
    }

    /// Unit test of `selectTopKEigenfaces()`
    public static boolean testSelectTopKEigenfaces() {
        final double TOLERANCE = 0.0001;
        double[][] eigenfaces = {
            {0.577, 0.0, -0.816},
            {0.577, 0.707, 0.408},
            {0.577, -0.707, 0.408}
        };
        double[][] expectedTopEigenfaces = {
            {0.577350, 0},
            {0.577350, 0.707},
            {0.577350, -0.707}
        };
        double[][] result = Main.eigenfacesVerifier(eigenfaces, 2);
        for (int i = 0; i < result.length; i++) {
            for (int j = 0; j < result[i].length; j++) {
                if((result[i][j] - expectedTopEigenfaces[i][j]) > TOLERANCE) {
                    return false;
                }
            }
        }
        return true;
    }
}
