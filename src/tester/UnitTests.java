package tester;

import func2.Eigenfaces;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

import static func3.EuclideanDistance.calculateEuclideanDistance;
import static func3.MainFunc3.*;
import static mathOps.MathOps.*;
import static func1.SpectralDecomposition.*;
import static func2.Eigenfaces.*;

public class UnitTests {
    public static void main(String[] args) {
        // Transpose Matrix Test
        System.out.println("\"testTransposeMatrix\" result: " + testTransposeMatrix());
        // Transpose Vector Test
        System.out.println("\"testTransposeVector\" result: " + testTransposeVector());
        // Add Matrices Test
        System.out.println("\"testAddMatrices\" result: " + testAddMatrices());
        // Subtract Matrices Test
        System.out.println("\"testSubtractMatrices\" result: " + testSubtractMatrices());
        // Multiply Matrices Test
        System.out.println("\"testMultiplyMatrices\" result: " + testMultiplyMatrices());
        // Convert Integer to Double Matrix Test
        System.out.println("\"testConvertToDoubleMatrix\" result: " + testConvertToDoubleMatrix());
        // Get Matrix Eigenvalues Test
        System.out.println("\"testGetEigenvaluesMatrix\" result: " + testGetEigenvaluesMatrix());
        // Get Matrix Eigenvectors Test
        System.out.println("\"testGetEigenvectorsMatrix\" result: " + testGetEigenvectorsMatrix());
        // Calculate Mean Absolute Error Test
        System.out.println("\"testCalculateMAE\" result: " + testCalculateMAE());
        // Calculate Euclidean Distance Test
        System.out.println("\"testCalculateEuclideanDistance\" result: " + testCalculateEuclideanDistance());
        // Calculate Mean Face Test
        System.out.println("\"testCalculateMeanFace\" result: " + testCalculateMeanFace());
        // Calculate Centered Images Test
        System.out.println("\"testCalculateCenteredImages\" result: " + testCalculateCenteredImages());
        // Calculate Covariance Matrix Test
        System.out.println("\"testCalculateSmallCovarianceMatrix\" result: " + testCalculateSmallCovarianceMatrix());
        // Eigen Decomposition Test
        System.out.println("\"testPerformEigenDecomposition\" result: " + testPerformEigenDecomposition());
        // Select Top "K" Eigenfaces Test
        System.out.println("\"testSelectTopKEigenfaces\" result: " + testSelectTopKEigenfaces());
        // Find Closest Image Test
        System.out.println("\"testFindClosestImage\" result: " + testFindClosestImage());
    }

    // ---------------------------------------- MathOps ---------------------------------------- //

    /// Unit test of `MathOps.tranposeMatrix()`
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
        double[][] result = transposeMatrix(input);
        return matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `MathOps.transposeVector()`
    public static boolean testTransposeVector() {
        double[] input = {1, 2, 3};
        double[][] expectedResult = {
            {1},
            {2},
            {3}
        };
        double[][] result = transposeVector(input);
        return matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `MathOps.multiplyMatrices()`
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
        double[][] result = multiplyMatrices(input1, input2);
        return matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `MathOps.subtractMatrices()`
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
        double[][] result = subtractMatrices(input1, input2);
        return matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `MathOps.addMatrices()`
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
        double[][] result = addMatrices(input1, input2);
        return matricesAreEqual(result, expectedResult);
    }

    // ---------------------------------------- SpectralDecomposition ---------------------------------------- //

    /// Unit test of `SpectralDecomposition.convertToDoubleMatrix()`
    public static boolean testConvertToDoubleMatrix() {
        int[][] input = {
            {1, 2},
            {3, 4}
        };
        double[][] expectedResult = {
            {1.0, 2.0},
            {3.0, 4.0}
        };
        double[][] result = convertToDoubleMatrix(input);
        return matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `SpectralDecomposition.getEigenvaluesMatrix()`
    public static boolean testGetEigenvaluesMatrix() {
        double[][] matrixData = {
            {4, 0},
            {0, 9}
        };
        RealMatrix matrix = MatrixUtils.createRealMatrix(matrixData);
        EigenDecomposition decomposition = new EigenDecomposition(matrix);
        double[][] result = getEigenvaluesMatrix(decomposition);
        double[][] expectedResult = {
            {9.0, 0.0},
            {0.0, 4.0}
        };
        return matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `SpectralDecomposition.getEigenvectorsMatrix()`
    public static boolean testGetEigenvectorsMatrix() {
        double[][] matrixData = {
            {4, 0},
            {0, 9}
        };
        RealMatrix matrix = MatrixUtils.createRealMatrix(matrixData);
        EigenDecomposition decomposition = new EigenDecomposition(matrix);
        double[][] result = getEigenvectorsMatrix(decomposition);
        double[][] expectedResult = {
            {0.0, 1.0},
            {1.0, 0.0}
        };
        return matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `SpectralDecomposition.calculateMAE()`
    public static boolean testCalculateMAE() {
        int[][] originalMatrix = {
            {1, 2},
            {3, 4}
        };
        double[][] rebuiltMatrix = {
            {1.1, 1.9},
            {3.0, 4.2}
        };
        double result = calculateMAE(originalMatrix, rebuiltMatrix);
        double expectedResult = 0.10000000000000009;
        return result == expectedResult;
    }

    /// Unit test of `EuclideanDistance.calculateEuclideanDistance()`
    public static boolean testCalculateEuclideanDistance() {
        double[] input1 = {1.5, 2.1};
        double[] input2 = {0.8, 1.3};
        double result = calculateEuclideanDistance(input1, input2);
        double expectedResult = 1.063014581273465;
        return result == expectedResult;
    }

    // ---------------------------------------- Eigenfaces ---------------------------------------- //

    /// Unit test of `Eigenfaces.calculateMeanFace()`
    public static boolean testCalculateMeanFace() {
        double[][] images = {
            {1.0, 2.0, 3.0},
            {4.0, 5.0, 6.0},
            {7.0, 8.0, 9.0}
        };
        double[] expectedResult = {2.0, 5.0, 8.0};
        double[] result = calculateMeanFace(images);
        return vectorsAreEqual(result, expectedResult);
    }

    /// Unit test of `Eigenfaces.calculateCenteredImages()`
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
        double[][] result = calculateCenteredImages(images, meanFace);
        return matricesAreEqual(result, expectedResult);
    }

    /// Unit test of `Eigenfaces.calculateCovarianceMatrix()`
    public static boolean testCalculateSmallCovarianceMatrix() {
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
        double[][] result = calculateSmallCovarianceMatrix(centeredImages);
        return matricesAreEqual(result, expectedCovarianceMatrix);
    }

    /// Unit test of `Eigenfaces.performEigenDecomposition()`
    public static boolean testPerformEigenDecomposition() {
        final double TOLERANCE = 0.0001;
        double[][] covarianceMatrix = {
                {6.0, 6.0, 6.0},
                {6.0, 6.0, 6.0},
                {6.0, 6.0, 6.0}
        };
        double[] expectedEigenvalues = {18.0, 0.0, 0.0};
        EigenDecomposition decomposition = Eigenfaces.performEigenDecomposition(covarianceMatrix);
        double[] resultEigenvalues = decomposition.getRealEigenvalues();
        for (int i = 0; i < expectedEigenvalues.length; i++) { // Validate each eigenvalues.
            if (Math.abs(resultEigenvalues[i] - expectedEigenvalues[i]) > TOLERANCE) {
                return false;
            }
        }
        return true;
    }

    /// Unit test of `Eigenfaces.selectTopKEigenfaces()`
    public static boolean testSelectTopKEigenfaces() {
        double[][] eigenfaces = {
            {0.577, 0.0, -0.816},
            {0.577, 0.707, 0.408},
            {0.577, -0.707, 0.408}
        };
        double[][] expectedTopEigenfaces = {
            {0.577, 0.0},
            {0.577, 0.707},
            {0.577, -0.707}
        };
        double[][] result = selectTopKEigenfaces(eigenfaces, 2);
        return matricesAreEqual(result, expectedTopEigenfaces);
    }

    // ---------------------------------------- MainFunc3 ---------------------------------------- //

    // TODO: There has been many alterations in MainFunc3! Check the unit tests for its methods
    /// Unit test of `MainFunc3.findClosestImage()`
    public static boolean testFindClosestImage() {
        double[] targetWeights = {1.0, 2.0, 3.0};
        double[][] baseWeights = {
                {1.0, 2.0, 3.0},
                {4.0, 5.0, 6.0},
                {7.0, 8.0, 9.0}
        };
        int expectedIndex = 0; // Closest image is the first one
        int result = findClosestImage(targetWeights, baseWeights);
        return result == expectedIndex;
    }
}
