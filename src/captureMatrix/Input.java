package captureMatrix;

import java.io.File;
import java.util.Scanner;

// IMPORTANT!
// TODO: Now we need to execute the 1st functionality! It's being executed in `func1.Main.java`

public class Input {
    public static void main(String[] args) {
        // ------------ The below variables are for the non-interactive mode! ------------ //
        int function = 0;
        int numberVectors = -1;
        String filePathCSVImage = null;
        String directoryPathBankImages = null;
        // ------------------------------------------------------------------------------- //

        if (args.length > 0) {
            function = validateFunction(nonInteractiveMode("-f", args));
            numberVectors = validateNumberVectors(nonInteractiveMode("-k", args));
            if (function == 1 || function == 3)
                filePathCSVImage = validateFilePath(nonInteractiveMode("-i", args), true);
            if (function == 2 || function == 3)
                directoryPathBankImages = validateFilePath(nonInteractiveMode("-d", args), false);
        } else {
            function = validateFunction(interactiveMode(1));
            numberVectors = validateNumberVectors(interactiveMode(2));
            if (function == 1 || function == 3)
                filePathCSVImage = validateFilePath(interactiveMode(3), true);
            if (function == 2 || function == 3)
                directoryPathBankImages = validateFilePath(interactiveMode(4), false);
        }
    }

    public static String nonInteractiveMode(String parameter, String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals(parameter))
                return args[i + 1];
        }
        return null;
    }

    public static String interactiveMode(int mode) {
        Scanner read = new Scanner(System.in);
        if (mode == 1) {
            System.out.println("+-----------------------------------------------+");
            System.out.println("| Welcome to LAPR1 Project from the DreamTeam🧠 |");
            System.out.println("+-----------------------------------------------+");
            System.out.print("The function you want to execute (1/2/3): ");
            return String.valueOf(read.nextInt());
        }
        if (mode == 2) {
            System.out.print("The number of self vectors/eigenfaces to use (-1 for all): ");
            return String.valueOf(read.nextInt());
        }
        if (mode == 3) {
            System.out.print("The filepath of the .csv file that contains the matrix/image: ");
            return read.next();
        }
        System.out.print("The directory path that contains the bank of images: ");
        return read.next();
    }

    public static int validateFunction(String input) {
        try {
            int function = Integer.parseInt(input);
            if (function < 1 || function > 3) {
                throw new IllegalArgumentException("Function must be 1, 2, or 3.");
            }
            return function;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Function must be a valid integer.");
        }
    }

    public static int validateNumberVectors(String input) {
        try {
            int numberVectors = Integer.parseInt(input);
            if (numberVectors < -1) {
                throw new IllegalArgumentException("Number of vectors must be -1 or a positive integer.");
            }
            return numberVectors;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Number of vectors must be a valid integer.");
        }
    }

    public static String validateFilePath(String path, boolean isFile) {
        if (path == null || path.isEmpty()) {
            throw new IllegalArgumentException("Path cannot be null or empty.");
        }
        File file = new File(path);
        if (isFile && (!file.exists() || !file.isFile())) {
            throw new IllegalArgumentException("The specified file path is invalid: " + path);
        }
        if (!isFile && (!file.exists() || !file.isDirectory())) {
            throw new IllegalArgumentException("The specified directory path is invalid: " + path);
        }
        return path;
    }
}
