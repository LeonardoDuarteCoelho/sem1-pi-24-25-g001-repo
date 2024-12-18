package func2;

import func1.Main;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;

public class MainFunc2 {
    public static void main(String[] args) throws FileNotFoundException {
        File[] files = new File("examples/exemploMatrizesImagensCSVFuncionalidades2e3").listFiles();
        for (File file : files) {
            int[][] matrixCSV = Main.inputMatrix(new File(file.getAbsolutePath()));
            System.out.println("matrixCSV = " + Arrays.deepToString(matrixCSV));
        }
    }
}