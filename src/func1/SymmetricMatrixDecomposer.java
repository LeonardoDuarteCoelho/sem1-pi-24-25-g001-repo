package func1;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.Scanner;

public class SymmetricMatrixDecomposer {
    public static void main(String[] args) throws FileNotFoundException {
        int[][] mainMatrix = inputMatrix();
        System.out.println("mainMatrix = " + Arrays.deepToString(mainMatrix));
    }

    public static int[][] inputMatrix() throws FileNotFoundException {
        String csvFile = csvFileReader();
        String[] lines = csvFile.split("\n");
        int[][] mainMatrix = matrixFormater(lines);
        if (mainMatrix == null) {
            return null;
        }
        if (!matrixVerifier(mainMatrix))
            return null;
        return mainMatrix;
    }

    private static boolean matrixVerifier(int[][] mainMatrix) {
        if (!matrixIsSquare(mainMatrix)){
            System.out.println("ERROR: The .csv file contains a matrix that is not square!");
            return false;
        }
        return matrixIsSymmetric(mainMatrix);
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

    private static boolean matrixIsSquare(int[][] mainMatrix) {
        return mainMatrix.length == mainMatrix[0].length;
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
                matrixFormated[i][j]= Integer.parseInt(lineDivided[j]);
            }
        }
        return matrixFormated;
    }

    private static String csvFileReader() throws FileNotFoundException {
        Scanner inputFile = new Scanner(new File("examples/exampleInputFunc1.csv"));
        StringBuilder fullMatrixBuilt = new StringBuilder();
        while (inputFile.hasNext()){
            fullMatrixBuilt.append(inputFile.nextLine());
            fullMatrixBuilt.append("\n");
        }
        inputFile.close();
        return fullMatrixBuilt.toString();
    }
}