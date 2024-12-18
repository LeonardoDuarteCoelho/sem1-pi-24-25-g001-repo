package func2;

import func1.Main;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;

public class MainFunc2 {
    public static void main(String[] args) throws FileNotFoundException {
        float[][] matrixFinal = allMatrixToVector();
   }

    private static float[][] allMatrixToVector() throws FileNotFoundException {
        File[] files = new File("examples/exemploMatrizesImagensCSVFuncionalidades2e3").listFiles();
        File[] filesCSV= CSVFileDetector(files);
        int fileCounter = 0;
        StringBuilder matrixAllMatrixFiles = new StringBuilder();
        for (File file : filesCSV) {
            fileCounter++;
            String arrayMatrix = arrayMatrix(file.getAbsolutePath());
            matrixAllMatrixFiles.append(arrayMatrix).append("\n");
        }
        String[] arrayMatrixAll = matrixAllMatrixFiles.toString().split("\n");
        String[][] matrixAll = new String[arrayMatrixAll.length][];
        for (int i = 0; i < arrayMatrixAll.length; i++) {
            matrixAll[i] = arrayMatrixAll[i].split(" ");
        }
        System.out.println("matrixAll = " + Arrays.deepToString(matrixAll));
        String[][] StringmatrixAllVertical = matrixTransposer(matrixAll);
        return stringToFloat(StringmatrixAllVertical);
    }

    public static String[][] matrixTransposer(String[][] matrix) {
        String[][] matrixTransposed = new String[matrix[0].length][matrix.length];
        for (int i = 0; i < matrix[0].length; i++) {
            for (int j = 0; j < matrix.length; j++) {
                matrixTransposed[i][j] = matrix[j][i];
            }
        }
        return matrixTransposed;
    }

    private static float[][] stringToFloat(String[][] stringmatrixAllVertical) {
        float[][] matrixFinal = new float[stringmatrixAllVertical.length][stringmatrixAllVertical[0].length];
        for (int i = 0; i < stringmatrixAllVertical.length; i++) {
            for (int j = 0; j < stringmatrixAllVertical[0].length; j++) {
                matrixFinal[i][j] = Float.parseFloat(stringmatrixAllVertical[i][j]);
            }
        }
        return matrixFinal;
    }

    private static File[] CSVFileDetector(File[] files) {
        StringBuilder csvFiles = new StringBuilder();
        for (File file : files) {
            if (file.toString().endsWith(".csv")) {
                csvFiles.append(file).append(" ");
            }
        }
        String[] csvFilesArray = csvFiles.toString().split(" ");
        File[] csvFilesArrayFile = new File[csvFilesArray.length];
        for (int i = 0; i < csvFilesArray.length; i++) {
            csvFilesArrayFile[i] = new File(csvFilesArray[i]);
        }
        return csvFilesArrayFile;
    }

    private static String arrayMatrix(String absolutePath) throws FileNotFoundException {
        String matrixCSV = Main.csvFileReader(new File(absolutePath));
        String[] matrixCSVArray = matrixCSV.split("\n");
        StringBuilder arrayMatrix = new StringBuilder();
        for (String line : matrixCSVArray) {
            String[] character = line.split(",");
            for (String c : character) {
                arrayMatrix.append(c).append(" ");
            }
        }
        return arrayMatrix.toString();
    }

}