package func1;

import static mathOps.MathOps.printMatrix;

public class Tester {
    public static void main(String[] args) {
        // Example eigenvalues matrix
        double[][] eigenvaluesArray = {
            {3.0, 0.0, 0.0,0.0},
            {0.0, 7.5, 0.0, 0.0},
            {0.0, 0.0, 2.1, 0.0},
                {0.0, 0.0, 0.0, 7.1}
        };

        double[][] array = {
                {3.0, 2.0, 1.0,9.0},
                {3.9, -7.5, 0.0, 8.0},
                {9.0, 6.0, 2.1, 20.0},
                {0.0, 9.0, 1.0, 2.1}
        };


        // Call the method to sort indices by absolute eigenvalues
        int[] sortedIndices = getSortedIndicesByAbsoluteEigenvalues(eigenvaluesArray);

        // Print the sorted indices
        System.out.println("Sorted indices by bigger eigenvalues:");
        for (int index : sortedIndices) {
            System.out.print(index + " ");
        }

        System.out.println();
        int numberOfValues = 3;
        printMatrix(selectEigenvaluesMatrix(eigenvaluesArray,numberOfValues,sortedIndices));
        printMatrix(selectEigenvectorsMatrix(array,numberOfValues,sortedIndices));
        for (int i = 0; i < numberOfValues; i++) {
            System.out.printf("Eigenvalue %d: %.3f%n", i + 1, eigenvaluesArray[sortedIndices[i]][sortedIndices[i]]);
        }
    }

    private static int[] getSortedIndicesByAbsoluteEigenvalues(double[][] eigenvaluesArray) {
        int size = eigenvaluesArray.length;
        double[] eigenvalues = new double[size];
        int[] indices = new int[size];
        // Extract eigenvalues and initialize indices
        for (int i = 0; i < size; i++) {
            eigenvalues[i] = eigenvaluesArray[i][i];
            indices[i] = i;
        }
        for (int i = 0; i < size - 1; i++) {
            for (int j = 0; j < size - i - 1; j++) {
                if (eigenvalues[indices[j]] < eigenvalues[indices[j + 1]]) {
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
    private static double[][] selectEigenvectorsMatrix(double[][] array, int numberOfValues, int[] sortedIndices) {
        int rows = array.length;
        double[][] selectedMatrix = new double[rows][numberOfValues];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < numberOfValues; j++) {
                selectedMatrix[i][j] = array[i][sortedIndices[j]];
            }
        }
        return selectedMatrix;
    }
}
