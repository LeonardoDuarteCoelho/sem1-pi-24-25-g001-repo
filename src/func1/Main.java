package func1;

import captureMatrix.Input;

import java.io.FileWriter;
import java.io.IOException;

/// Class responsible to perform the 1st functionality.
public class Main {
    public static void main(String[] args) {
        try {
            // Capture input from `Input.java`:
            int numberVectors = Input.validateNumberVectors(args.length > 0 ? Input.nonInteractiveMode("-k", args) : Input.interactiveMode(2));
            // IMPORTANT!
            // TODO: Make this the filepath for the .csv in `SymmetricMatrixDecomposer.csvFileReader()` method!
            String filePathCSVImage = Input.validateFilePath(args.length > 0 ? Input.nonInteractiveMode("-i", args) : Input.interactiveMode(3), true);

            // Import and validate matrix:
            int[][] mainMatrix = SymmetricMatrixDecomposer.inputMatrix();

            // Perform spectral decomposition:
            double[][] rebuiltMatrix = SpectralDecomposition.performSpectralDecomposition(mainMatrix, numberVectors);

            // Save rebuilt matrix to CSV:
            saveMatrixToCSV(rebuiltMatrix, "Output/rebuiltMatrix.csv");

            // Output results:
            System.out.println("Spectral Decomposition completed successfully!");
            System.out.println("The rebuilt matrix has been saved to 'Output/rebuiltMatrix.csv'.");
        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void saveMatrixToCSV(double[][] matrix, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            for (double[] row : matrix) {
                for (int j = 0; j < row.length; j++) {
                    writer.append(String.valueOf(row[j]));
                    if (j < row.length - 1) writer.append(",");
                }
                writer.append("\n");
            }
        }
    }
}
