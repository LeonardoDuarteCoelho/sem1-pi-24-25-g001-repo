package func1;

import static mathops.MathOps.printMatrix;

public class Tester {
    public static void main(String[] args) {
        // Example eigenvalues matrix
        double[][] eigenvaluesArray = {
                {3.0, 0.0, 0.0},
                {0.0, -7.5, 0.0},
                {0.0, 0.0, 2.1}
        };

        // Call the method to sort indices by absolute eigenvalues
        int[] sortedIndices = getSortedIndicesByAbsoluteEigenvalues(eigenvaluesArray);

        // Print the sorted indices
        System.out.println("Sorted indices by absolute eigenvalues:");
        for (int index : sortedIndices) {
            System.out.print(index + " ");
        }

        System.out.println();
        int numberOfValues = 2;
        printMatrix(selectEigenvaluesMatrix(eigenvaluesArray,numberOfValues,sortedIndices));
    }

    private static int[] getSortedIndicesByAbsoluteEigenvalues(double[][] eigenvaluesArray) {
        int size = eigenvaluesArray.length;
        double[] absoluteEigenvalues = new double[size];
        int[] indices = new int[size];
        // Extract eigenvalues and initialize indices
        for (int i = 0; i < size; i++) {
            absoluteEigenvalues[i] = Math.abs(eigenvaluesArray[i][i]);
            indices[i] = i;
        }
        for (int i = 0; i < size - 1; i++) {
            for (int j = 0; j < size - i - 1; j++) {
                if (absoluteEigenvalues[indices[j]] < absoluteEigenvalues[indices[j + 1]]) {
                    int temp = indices[j];
                    indices[j] = indices[j + 1];
                    indices[j + 1] = temp;
                }
            }
        }
        return indices;
    }

    private static double[][] selectEigenvaluesMatrix(double[][] eigenvaluesArray, int numberOfValues, int[] sortedIndices) {
        double[][] selectedMatrix = new double[numberOfValues][numberOfValues];
        for (int i = 0; i < numberOfValues; i++) {
            selectedMatrix[i][i] = eigenvaluesArray[sortedIndices[i]][sortedIndices[i]];
        }
        return selectedMatrix;
    }
}
