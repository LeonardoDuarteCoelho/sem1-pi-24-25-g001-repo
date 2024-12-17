import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        int function = Integer.parseInt(inputGrabber(args, "-f"));
        int numberVectors = Integer.parseInt(inputGrabber(args, "-k"));
        File filePathCSVImage = new File(inputGrabber(args, "-i"));
        File directoryPathBankImages = new File(inputGrabber(args, "-d"));

        System.out.println("-----------------------------------------------");
        System.out.print("Welcome to LAPR1 Project from the DreamTeam🧠");

        if (invalidInputCatcher(function, numberVectors, filePathCSVImage, directoryPathBankImages))
            functionCaller(function, numberVectors, filePathCSVImage, directoryPathBankImages);
    }

    //                                       INPUT

    private static String inputGrabber(String[] args, String parameter) {
        if (args.length > 0) {
            return nonInteractiveMode(parameter, args);
        } else {
            return interactiveMode(parameter);
        }
    }

    public static String nonInteractiveMode(String parameter, String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals(parameter))
                return args[i + 1];
        }
        return null;
    }

    public static String interactiveMode(String parameter) {
        Scanner read = new Scanner(System.in);
        switch (parameter) {
            case "-f" -> {
                System.out.println("-----------------------------------------------");
                System.out.println("Please provide some arguments, such as:");
                System.out.print("The function you want to execute (1/2/3): ");
                return String.valueOf(read.nextInt());
            }
            case "-k" -> {
                System.out.print("The number of self vectors/eigenfaces to use: ");
                return String.valueOf(read.nextInt());
            }
            case "-i" -> {
                System.out.print("The filepath of the .csv file that contains the matrix/image: ");
                return read.next();
            }
            case "-d" -> {
                System.out.print("The directory path that contains the bank of images: ");
                return read.next();
            }
        }
        return null;
    }

    private static boolean invalidInputCatcher(int function, int numberVectors, File filePathCSVImage, File directoryPathBankImages) {
        if (!(numberVectors >= 1 || numberVectors == -1)) {
            System.out.println("ERROR: Number of vectors can only be equal to -1 or a positive number!");
            return false;
        }
        if (function < 1 || function > 3) {
            System.out.println("ERROR: Function can only be 1, 2 or 3!");
            return false;
        }
        if (!filePathCSVImage.isFile() && function != 2) {
            System.out.println("ERROR: The file path of the .csv Image doesn't exist and it's needed for the function!");
            return false;
        } else if (!directoryPathBankImages.isDirectory() && function != 1) {
            System.out.println("ERROR: The bank of images directory doesn't exist and it's needed for the function!");
            return false;
        }
        return true;
    }

    //                                       FUNCTION CALLER

    private static void functionCaller(int function, int numberVectors, File filePathCSVImage, File directoryPathBankImages) throws IOException {
        switch (function) {
            case 1 -> function1(numberVectors, filePathCSVImage);
            case 2 -> {
                //Chamar função 2
            }
            case 3 -> {
                //Chamar função 3
            }
        }
    }

    //                                       FUNCTION 1

    private static void function1(int numberVectors, File filePathCSVImage) throws IOException {
        int[][] rawMainMatrix = inputMatrix(filePathCSVImage);
        // Pulling the 2D array data from the CSV file

        // Convert the 2D array to a RealMatrix
        double[][] mainMatrix = convertToDoubleMatrix(rawMainMatrix);// Verified by the previous class once we join everything this will not be an error
        RealMatrix realMatrix = MatrixUtils.createRealMatrix(mainMatrix);

        // Perform eigen decomposition
        EigenDecomposition eigenDecomposition = new EigenDecomposition(realMatrix);

        // Creates all the matrices necessary for the spectral decomposition
        double[][] eigenvectorsArray = getEigenvectorsMatrix(eigenDecomposition);
        double[][] eigenvaluesArray = getEigenvaluesMatrix(eigenDecomposition);

        numberVectors= numberVectorsVerifier(numberVectors,rawMainMatrix);
        double[][] rebuiltMatrix = performSpectralDecomposition(rawMainMatrix, numberVectors);
        outputPrinter(numberVectors, eigenvaluesArray, eigenvectorsArray, rawMainMatrix, rebuiltMatrix);
    }

    private static int numberVectorsVerifier(int numberVectors, int[][] rawMainMatrix) {
        if (numberVectors == -1||numberVectors>rawMainMatrix[0].length)
            numberVectors=rawMainMatrix[0].length;
        return numberVectors;
    }

    public static double[][] performSpectralDecomposition(int[][] mainMatrix, int numberOfValues) {
        double[][] mainMatrixDouble = convertToDoubleMatrix(mainMatrix);
        RealMatrix realMatrix = MatrixUtils.createRealMatrix(mainMatrixDouble);

        EigenDecomposition eigenDecomposition = new EigenDecomposition(realMatrix);
        double[][] eigenvectorsArray = getEigenvectorsMatrix(eigenDecomposition);
        double[][] eigenvaluesArray = getEigenvaluesMatrix(eigenDecomposition);

        double[][] reducedEigenvectorsArray = selectEigenvectorsMatrix(eigenvectorsArray, numberOfValues);
        double[][] reducedEigenvaluesArray = selectEigenvaluesMatrix(eigenvaluesArray, numberOfValues);
        double[][] transposeReducedMatrix = transposeMatrix(reducedEigenvectorsArray);

        return approximationOfMainMatrix(reducedEigenvectorsArray, reducedEigenvaluesArray, transposeReducedMatrix);
    }

    private static double[][] selectEigenvaluesMatrix(double[][] eigenvaluesArray, int numberOfValues) {
        double[][] selectedMatrix = new double[numberOfValues][numberOfValues];
        for (int i = 0; i < numberOfValues; i++) {
            for (int j = 0; j < numberOfValues; j++) {
                selectedMatrix[i][j] = eigenvaluesArray[i][j];
            }
        }
        return selectedMatrix;
    }

    private static double[][] approximationOfMainMatrix(double[][] reducedEigenvectorsArray, double[][] reducedEigenvaluesArray, double[][] transposeReducedMatrix) {
        double[][] temporaryMultiplication = multiplyMatrices(reducedEigenvectorsArray, reducedEigenvaluesArray);
        return multiplyMatrices(temporaryMultiplication, transposeReducedMatrix);
    }

    public static double[][] getEigenvaluesMatrix(EigenDecomposition eigenDecomposition) {
        return eigenDecomposition.getD().getData();
    }

    public static double[][] getEigenvectorsMatrix(EigenDecomposition eigenDecomposition) {
        return eigenDecomposition.getV().getData();
    }

    private static double[][] convertToDoubleMatrix(int[][] rawMatrix) {
        int rows = rawMatrix.length;
        int columns = rawMatrix[0].length;
        double[][] doubleMatrix = new double[rows][columns];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                doubleMatrix[i][j] = rawMatrix[i][j];
            }
        }
        return doubleMatrix;
    }

    private static String csvFileReader(File filePathCSVImage) throws FileNotFoundException {
        Scanner inputFile = new Scanner(filePathCSVImage);
        StringBuilder fullMatrixBuilt = new StringBuilder();
        while (inputFile.hasNext()) {
            fullMatrixBuilt.append(inputFile.nextLine());
            fullMatrixBuilt.append("\n");
        }
        return fullMatrixBuilt.toString();
    }

    public static int[][] inputMatrix(File filePathCSVImage) throws FileNotFoundException {
        String csvFile = csvFileReader(filePathCSVImage);
        String[] lines = csvFile.split("\n");
        int[][] mainMatrix = matrixFormater(lines);
        if (mainMatrix == null) {
            return null;
        }
        if (!matrixVerifier(mainMatrix))
            return null;
        return mainMatrix;
    }

    private static int[][] matrixFormater(String[] lines) {
        if (lines.length > 256 || lines.length < 2 || lines[0].length() > 256 || lines[0].length() < 2) {
            System.out.println("ERROR: The .csv file contains a matrix that doesn't have the desired size!");
            return null;
        }
        int[][] matrixFormated = new int[lines.length][lines[0].split(",").length];
        for (int i = 0; i < lines.length; i++) {
            String[] lineDivided = lines[i].split(",");
            if (lineDivided.length != matrixFormated[0].length) {
                System.out.println("ERROR: The .csv file contains a matrix that doesn't have the same number of columns in all rows!");
                return null;
            }
            for (int j = 0; j < lineDivided.length; j++) {
                matrixFormated[i][j] = Integer.parseInt(lineDivided[j]);
            }
        }
        return matrixFormated;
    }

    private static boolean matrixVerifier(int[][] mainMatrix) {
        if (!matrixIsSquare(mainMatrix)) {
            System.out.println("ERROR: The .csv file contains a matrix that is not square!");
            return false;
        }
        return matrixIsSymmetric(mainMatrix);
    }

    private static boolean matrixIsSquare(int[][] mainMatrix) {
        return mainMatrix.length == mainMatrix[0].length;
    }

    private static boolean matrixIsSymmetric(int[][] mainMatrix) {
        for (int i = 0; i < mainMatrix.length - 1; i++) {
            int j = i + 1;
            while (j < mainMatrix[0].length) {
                if (mainMatrix[i][j] != mainMatrix[j][i]) {
                    System.out.println("ERROR: The .csv file contains a matrix that is not symmetric!");
                    return false;
                }
                j++;
            }
        }
        return true;
    }


    //                                       ALGEBRAIC FUNCTIONS && PRINTER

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

    public static double[][] transposeVector(double[] vector) {
        double[][] transposedVector = new double[vector.length][1];
        for (int i = 0; i < vector.length; i++) {
            transposedVector[i][0] = vector[i];
        }
        return transposedVector;
    }

    public static double[][] multiplyMatrices(double[][] matrix1, double[][] matrix2) {
        if (checkMatricesDimensionsForMultiplication(matrix1, matrix2))
            return null;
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

    public static double[][] subtractMatrices(double[][] matrix1, double[][] matrix2) {
        if (checkMatricesDimensions(matrix1, matrix2))
            return null;
        for (int i = 0; i < matrix2.length; i++) {
            for (int j = 0; j < matrix2[0].length; j++) {
                matrix2[i][j] *=-1;
            }
        }
        return addMatrices(matrix1,matrix2);
    }

    public static double[][] addMatrices(double[][] matrix1, double[][] matrix2) {
        if (checkMatricesDimensions(matrix1, matrix2))
            return null;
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

    public static boolean checkMatricesDimensions(double[][] matrix1, double[][] matrix2) {
        if (matrix1.length != matrix2.length || matrix1[0].length != matrix2[0].length) {
            System.out.println("ERROR: The matrices have different dimensions.");
            return true;
        }
        return false;
    }


    public static boolean checkMatricesDimensionsForMultiplication(double[][] matrix1, double[][] matrix2) {
        if (matrix1[0].length != matrix2.length) {
            System.out.println("ERROR: The matrices cannot perform this multiplication operation.");
            return true;
        }
        return false;
    }

    public static double calculateMAE(int[][] originalMatrix, double[][] rebuiltMatrix) {
        double errorMetric = 0;
        int rows = originalMatrix.length;
        int columns = originalMatrix[0].length;

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                errorMetric += Math.abs(originalMatrix[i][j] - rebuiltMatrix[i][j]);
            }
        }
        return errorMetric / (rows * columns);
    }

    private static void outputPrinter(
            int numberOfValues,
            double[][] eigenvaluesArray,
            double[][] eigenvectorsArray,
            int[][] rawMainMatrix,
            double[][] rebuiltMatrix) throws IOException {

        System.out.println();
        System.out.println("-----------------------------------------------");
        System.out.println("Spectral Decomposition Results:");
        System.out.println("-----------------------------------------------");
        System.out.printf("Number of Eigenvalues Used: %d%n", numberOfValues);

        System.out.println("\nTop Eigenvalues:");
        for (int i = 0; i < numberOfValues; i++) {
            System.out.printf("Eigenvalue %d: %.2f%n", i + 1, eigenvaluesArray[i][i]);
        }

        System.out.println("\nCorresponding Eigenvectors:");
        printMatrix(selectEigenvectorsMatrix(eigenvectorsArray, numberOfValues));

        double EAM = calculateMAE(rawMainMatrix, rebuiltMatrix);
        System.out.printf("Mean Absolute Error (MAE): %.2f%n", EAM);

        System.out.println("\nReconstructed Matrix:");
        printMatrix(rebuiltMatrix);
        saveMatrixToCSV(rebuiltMatrix);
    }

    private static double[][] selectEigenvectorsMatrix(double[][] array, int numberOfValues) {
        int rows = array.length;
        double[][] selectedMatrix = new double[rows][numberOfValues];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < numberOfValues; j++) {
                selectedMatrix[i][j] = array[i][j];
            }
        }
        return selectedMatrix;
    }

    public static void printMatrix(double[][] matrix) {
        for (double[] row : matrix) {
            for (double value : row) {
                System.out.printf("%8.2f", value);
            }
            System.out.println();
        }
        System.out.println();
    }

    private static void saveMatrixToCSV(double[][] matrix) throws IOException {
        FileWriter writer = new FileWriter("src\\Output\\rebuiltMatrix.csv");
        for (double[] row : matrix) {
            for (int j = 0; j < row.length; j++) {
                writer.append(String.valueOf(Math.round(row[j]*100)/100.0));
                if (j < row.length - 1) writer.append(",");
            }
            writer.append("\n");
        }
        writer.close();
    }
}
