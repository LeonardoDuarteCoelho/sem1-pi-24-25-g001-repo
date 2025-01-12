import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        File logFile=null;
        PrintStream originalOutput= System.out;
        if (args.length > 0){
            logFile = new File(args[args.length-1]);  // Gets the last argument passed ("nome_ficheiro_saida.txt")
            PrintWriter fileStream = new PrintWriter(new FileWriter(logFile)); // "true" to append and "false" to overwrite
            System.setOut(new PrintStream(new FileOutputStream(logFile, true)));
            System.setErr(new PrintStream(new FileOutputStream(logFile, true)));
        }
        System.out.println("-----------------------------------------------");
        System.out.println("Welcome to LAPR1 Project from the DreamTeam🧠");
        System.out.println("-----------------------------------------------");

        int function = Integer.parseInt(grabInput(args, "-f"));
        int numberVectors = Integer.parseInt(grabInput(args, "-k"));
        String directoryPathBankImages = "";
        String filePathCSVImage = "";
        if (function != 2 && function != 4) {
            filePathCSVImage = grabInput(args, "-i");
        }
        if (function != 1) {
            directoryPathBankImages = grabInput(args, "-d");
        }

        if (catchInvalidInput(function, numberVectors, new File(filePathCSVImage), new File(directoryPathBankImages)))
            callFunction(function, numberVectors, new File(filePathCSVImage), new File(directoryPathBankImages));
        if (args.length > 0)
            fileOutputPrinter(logFile, originalOutput);
    }

    private static void fileOutputPrinter(File logFile, PrintStream originalOutput) throws FileNotFoundException {
        System.setOut(originalOutput);
        System.setErr(originalOutput);
        Scanner in = new Scanner(logFile);
        while (in.hasNextLine())
        {
            String input = in.nextLine();
            System.out.println(input);
        }
        in.close();
    }

    //                                       INPUT

    public static String grabInput(String[] args, String parameter) {
        if (args.length > 0) {
            return performNonInteractiveMode(parameter, args);
        } else {
            return performInteractiveMode(parameter);
        }
    }

    public static String performNonInteractiveMode(String parameter, String[] args) {
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals(parameter))
                return args[i + 1];
        }
        return null;
    }

    public static String performInteractiveMode(String parameter) {
        Scanner read = new Scanner(System.in);
        switch (parameter) {
            case "-f" -> {
                System.out.println("Please provide some arguments, such as:");
                System.out.print("The function you want to execute (1/2/3/4): ");
                return String.valueOf(read.nextInt());
            }
            case "-k" -> {
                System.out.print("The number of eigenvectors/eigenfaces to use: ");
                return String.valueOf(read.nextInt());
            }
            case "-i" -> {
                System.out.print("The filepath of the file that contains the matrix/image: ");
                return read.next();
            }
            case "-d" -> {
                System.out.print("The directory path that contains the bank of images: ");
                String returner = read.next();
                System.out.println("-----------------------------------------------");
                return returner;
            }
        }
        return null;
    }

    public static boolean catchInvalidInput(int function, int numberVectors, File filePathCSVImage, File directoryPathBankImages) {
        if (!(numberVectors >= 1 || numberVectors == -1)) {
            System.out.println("ERROR: Number of vectors can only be equal to -1 or a positive number!");
            return false;
        }
        if (function < 1 || function > 4) {
            System.out.println("ERROR: Function can only be 1, 2, 3 or 4!");
            return false;
        }
        if (function != 2 && function != 4 && !filePathCSVImage.isFile()) {
            System.out.println("ERROR: The file path of the .csv Image doesn't exist and it's needed for the function!");
            return false;
        } else if (function != 1 && !directoryPathBankImages.isDirectory()) {
            System.out.println("ERROR: The bank of images directory doesn't exist and it's needed for the function!");
            return false;
        }
        return true;
    }

    //                                       FUNCTION CALLER

    public static void callFunction(int function, int numberVectors, File filePathCSVImage, File directoryPathBankImages) throws IOException {
        switch (function) {
            case 1 -> function1(numberVectors, filePathCSVImage);
            case 2 -> function2(numberVectors, directoryPathBankImages);
            case 3 -> function3(numberVectors, filePathCSVImage, directoryPathBankImages);
            case 4 -> function4(numberVectors, directoryPathBankImages);
        }
    }

    //                                       FUNCTION 1

    public static void function1(int numberVectors, File filePathCSVImage) throws IOException {
        // Pulling the 2D array data from the CSV file:
        int[][] rawMainMatrix = inputMatrix(filePathCSVImage);
        if (!verifyMatrix(rawMainMatrix)) {
            return;
        }

        // Convert the 2D array to a RealMatrix:
        double[][] mainMatrix = convertMatrixIntToDouble(rawMainMatrix); // Verified by the previous class once we join everything this will not be an error.
        RealMatrix realMatrix = MatrixUtils.createRealMatrix(mainMatrix);

        // Perform eigen decomposition:
        EigenDecomposition eigenDecomposition = new EigenDecomposition(realMatrix);

        // Creates all the matrices necessary for the spectral decomposition:
        double[][] eigenvectorsArray = getEigenvectorsMatrix(eigenDecomposition);
        double[][] eigenvaluesArray = getEigenvaluesMatrix(eigenDecomposition);

        numberVectors = verifyNumberVectors(numberVectors,rawMainMatrix);
        double[][] rebuiltMatrix = performSpectralDecomposition(rawMainMatrix, numberVectors);
        outputFunction1(numberVectors, eigenvaluesArray, eigenvectorsArray, mainMatrix, rebuiltMatrix);
    }

    public static int verifyNumberVectors(int numberVectors, int[][] rawMainMatrix) {
        if (numberVectors == -1 || numberVectors > rawMainMatrix[0].length)
            numberVectors=rawMainMatrix[0].length;
        return numberVectors;
    }

    public static double[][] performSpectralDecomposition(int[][] mainMatrix, int numberOfValues) {
        double[][] mainMatrixDouble = convertMatrixIntToDouble(mainMatrix);
        RealMatrix realMatrix = MatrixUtils.createRealMatrix(mainMatrixDouble);

        EigenDecomposition eigenDecomposition = new EigenDecomposition(realMatrix);
        double[][] eigenvectorsArray = getEigenvectorsMatrix(eigenDecomposition);
        double[][] eigenvaluesArray = getEigenvaluesMatrix(eigenDecomposition);

        double[][] reducedEigenvectorsArray = selectEigenvectorsMatrix(eigenvectorsArray, numberOfValues);
        double[][] reducedEigenvaluesArray = selectEigenvaluesMatrix(eigenvaluesArray, numberOfValues);
        double[][] transposeReducedMatrix = transposeMatrix(reducedEigenvectorsArray);

        return getApproximationOfMainMatrix(reducedEigenvectorsArray, reducedEigenvaluesArray, transposeReducedMatrix);
    }

    public static double[][] selectEigenvaluesMatrix(double[][] eigenvaluesArray, int numberOfValues) {
        double[][] selectedMatrix = new double[numberOfValues][numberOfValues];
        for (int i = 0; i < numberOfValues; i++) {
            for (int j = 0; j < numberOfValues; j++) {
                selectedMatrix[i][j] = eigenvaluesArray[i][j];
            }
        }
        return selectedMatrix;
    }

    public static double[][] getApproximationOfMainMatrix(double[][] reducedEigenvectorsArray, double[][] reducedEigenvaluesArray, double[][] transposeReducedMatrix) {
        double[][] temporaryMultiplication = multiplyMatrices(reducedEigenvectorsArray, reducedEigenvaluesArray);
        return multiplyMatrices(temporaryMultiplication, transposeReducedMatrix);
    }

    public static double[][] getEigenvaluesMatrix(EigenDecomposition eigenDecomposition) {
        return eigenDecomposition.getD().getData();
    }

    public static double[][] getEigenvectorsMatrix(EigenDecomposition eigenDecomposition) {
        return eigenDecomposition.getV().getData();
    }

    public static double[][] convertMatrixIntToDouble(int[][] rawMatrix) {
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

    public static String readCSVFile(File filePathCSVImage) throws FileNotFoundException {
        Scanner inputFile = new Scanner(filePathCSVImage);
        StringBuilder fullMatrixBuilt = new StringBuilder();
        while (inputFile.hasNext()) {
            fullMatrixBuilt.append(inputFile.nextLine());
            fullMatrixBuilt.append("\n");
        }
        return fullMatrixBuilt.toString();
    }

    public static int[][] inputMatrix(File filePathCSVImage) throws FileNotFoundException {
        String csvFile = readCSVFile(filePathCSVImage);
        String[] lines = csvFile.split("\n");

        return formatMatrix(lines);
    }

    public static int[][] formatMatrix(String[] lines) {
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

    public static boolean verifyMatrix(int[][] mainMatrix) {
        if (!checkIfMatrixIsSquare(mainMatrix)) {
            System.out.println("ERROR: The .csv file contains a matrix that is not square!");
            return false;
        }
        return checkIfMatrixIsSymmetric(mainMatrix);
    }

    public static boolean checkIfMatrixIsSquare(int[][] mainMatrix) {
        return mainMatrix.length == mainMatrix[0].length;
    }

    public static boolean checkIfMatrixIsSymmetric(int[][] mainMatrix) {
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

    public static void outputFunction1(int numberOfValues, double[][] eigenvaluesArray, double[][] eigenvectorsArray, double[][] mainMatrix, double[][] rebuiltMatrix) throws IOException {

        System.out.printf("Number of Eigenvalues Used: %d%n", numberOfValues);

        System.out.println("\nTop Eigenvalues:");
        for (int i = 0; i < numberOfValues; i++) {
            System.out.printf("Eigenvalue %d: %.2f%n", i + 1, eigenvaluesArray[i][i]);
        }

        System.out.println("\nCorresponding Eigenvectors:");
        printMatrix(selectEigenvectorsMatrix(eigenvectorsArray, numberOfValues));

        double EAM = calculateMAE(mainMatrix, rebuiltMatrix);
        System.out.printf("Mean Absolute Error (MAE): %.2f%n", EAM);

        System.out.println("\nReconstructed Matrix:");
        printMatrix(rebuiltMatrix);
        saveMatrixToCSV(rebuiltMatrix, "Output/rebuiltMatrix.csv");
    }

    //                                       FUNCTION 2

    public static void function2(int k, File bankOfImagesDirectory) throws IOException {
        // Function pulling all images from the file:
        double[][] matrixAllImages=directoryToMatrixOfFiles(bankOfImagesDirectory);
        if (matrixAllImages==null)
            return;
        // Mean face:
        double[] mediumVector = calculateMediumVector(matrixAllImages);
        // Matrix A (difference between the original image and the Mean face
        double[][] matrixA = differenceBetweenImageMeanFace(matrixAllImages,mediumVector);
        // Matrix AT * A
        double[][] matrixATA = matrixATAMultiplier(matrixA);
        // Matrix Covariance
        double[][] matrixCovariance = covarianceCalculator(matrixATA);
        // Eigenvalues
        double[] eigenvalues = eigenValueCalculator(matrixATA);
        // Eigenvectors
        double[][] eigenvectors = eigenVectorsCalculator(matrixATA,matrixA);
        // Eigenfaces after normalization
        double[][] eigenfaces = eigenfacesVerifier(eigenfacesCalculator(eigenvectors),k);
        // Real number of Eigenfaces used
        k = eigenfaces[0].length;
        // Weights of all images
        double[][] weights = weightCalculator(eigenfaces,matrixA);
        // Reconstruction of All Images
        double[][] reconstructedImage = imageReconstruction(mediumVector,eigenfaces,weights);
        // Calculate the MAE
        double mae = calculateMAE(matrixAllImages, reconstructedImage);

        outputFunction2(mediumVector, matrixCovariance, weights, k, reconstructedImage, mae);
    }

    public static void outputFunction2(double[] meanFace, double[][] covarianceMatrix, double[][] projectedWeights, int numberEigenfaces, double[][] reconstructedImage, double mae) throws IOException {
        System.out.println("µ Vector:");
        printVector(meanFace);
        System.out.println();
        System.out.println("Covariance Matrix:");
        printMatrix(covarianceMatrix);
        System.out.println("Number of eigenfaces used: " + numberEigenfaces);
        System.out.println();

        // Print the projected weights for the image:
        System.out.println("Projected Weights: ");
        for (int i = 0; i < projectedWeights.length; i++) {
            System.out.printf("  Image %02d:\n", i+1);
            printMatrix(projectedWeights);
        }

        System.out.printf("Mean Absolute Error (MAE): %.2f%n\n", mae);

        for (int i=0;i<reconstructedImage[0].length;i++) {
            int[][] tempReconstructedImage= convertArrayToMatrix(reconstructedImage, i);
            saveMatrixToCSV(convertMatrixIntToDouble(tempReconstructedImage), "Eigenfaces/image" + (i + 1) + ".csv");
            GrayscaleArray.arrayToJPG(tempReconstructedImage,"ImagensReconstruidas","image" + (i + 1) +".png");
        }
    }

    public static int[][] convertArrayToMatrix(double[][] allMatrices, int i) {
        // Transforms a column of the reconstructed matrices into a simple matrix that contains the reconstructed image:
        int matrixSize= (int) Math.sqrt(allMatrices.length);
        int[][] finalMatrix= new int[matrixSize][matrixSize];
        int j=0;
        for (int k = 0; k < matrixSize; k++) {
            for (int l = 0; l < matrixSize; l++) {
                finalMatrix[k][l] = (int) Math.abs(Math.round(allMatrices[j][i]));
                j++;
            }
        }
        return finalMatrix;
    }


    public static double[][] directoryToMatrixOfFiles(File directoryBankImages) throws FileNotFoundException {
        File[] files = directoryBankImages.listFiles();
        File[] filesCSV;
        if (files != null) {
            filesCSV = fileDetectorType(files,".csv");
        } else {
            System.out.println("The directory doesn't contain the necessary files!");
            return null;
        }
        if (filesCSV==null){
            System.out.println("The directory doesn't contain the necessary files (.csv)!");
            return null;
        }
        StringBuilder matrixAllImages = new StringBuilder();
        for (File file : filesCSV) {
            String arrayMatrix = fileToStringArray(file.getAbsolutePath());
            matrixAllImages.append(arrayMatrix).append("\n");        }
        String[] arrayMatrixAll = matrixAllImages.toString().split("\n");
        String[][] matrixAll = new String[arrayMatrixAll.length][];
        for (int i = 0; i < arrayMatrixAll.length; i++) {
            matrixAll[i] = arrayMatrixAll[i].split(" ");
        }
        String[][] StringMatrixAllVertical = matrixTransposed(matrixAll);
        return stringToDouble(StringMatrixAllVertical);
    }

    public static String[][] matrixTransposed(String[][] matrix) {
        String[][] matrixTransposed = new String[matrix[0].length][matrix.length];
        for (int i = 0; i < matrix[0].length; i++) {
            for (int j = 0; j < matrix.length; j++) {
                matrixTransposed[i][j] = matrix[j][i];
            }
        }
        return matrixTransposed;
    }

    public static double[][] stringToDouble(String[][] stringMatrixAllVertical) {
        double[][] matrixFinal = new double[stringMatrixAllVertical.length][stringMatrixAllVertical[0].length];
        for (int i = 0; i < stringMatrixAllVertical.length; i++) {
            for (int j = 0; j < stringMatrixAllVertical[0].length; j++) {
                matrixFinal[i][j] = Double.parseDouble(stringMatrixAllVertical[i][j]);
            }
        }
        return matrixFinal;
    }

    public static File[] fileDetectorType(File[] files, String type) {
        StringBuilder wantedFiles = new StringBuilder();
        for (File file : files) {
            if (file.toString().endsWith(type)) {
                wantedFiles.append(file).append(" ");
            }
        }
        if (wantedFiles.isEmpty())
            return null;
        String[] csvFilesArray = wantedFiles.toString().split(" ");
        File[] csvFilesArrayFile = new File[csvFilesArray.length];
        for (int i = 0; i < csvFilesArray.length; i++) {
            csvFilesArrayFile[i] = new File(csvFilesArray[i]);
        }
        return csvFilesArrayFile;
    }

    public static String fileToStringArray(String absolutePath) throws FileNotFoundException {
        String matrixCSV = readCSVFile(new File(absolutePath));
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

    static double[] calculateMediumVector(double[][] matrixAllImages) {
        double[] mediumVectorAllImages = new double[matrixAllImages.length];
        int numberOfPixelsTotal = matrixAllImages.length;
        int numberOfImages = matrixAllImages[0].length;
        for (int i = 0; i < numberOfPixelsTotal; i++) {
            mediumVectorAllImages[i] = 0.0;
            for (int j = 0; j < numberOfImages; j++) {
                mediumVectorAllImages[i] += matrixAllImages[i][j] / numberOfImages;
            }
        }
        return mediumVectorAllImages;
    }

    public static double[][] differenceBetweenImageMeanFace(double[][] matrixAllImages, double[] mediumVector) {
        double[][] matrixDifference = new double[matrixAllImages.length][matrixAllImages[0].length];
        for (int i = 0; i < matrixAllImages.length; i++) {
            for (int j = 0; j < matrixAllImages[0].length; j++) {
                matrixDifference[i][j] = matrixAllImages[i][j]-mediumVector[i];
            }
        }
        return matrixDifference;
    }

    public static double[][] eigenfacesVerifier(double[][] eigenfaces, int numberEigenfaces) {
        int numTotalEigenfaces = eigenfaces[0].length;

        if (numberEigenfaces == -1 || numberEigenfaces > numTotalEigenfaces) {
            numberEigenfaces = numTotalEigenfaces;
        }

        double[][] eigenfacesVerified= new double[eigenfaces.length][numberEigenfaces];
        for (int i = 0; i < eigenfacesVerified.length; i++) {
            for (int j = 0; j < eigenfacesVerified[0].length; j++) {
                eigenfacesVerified[i][j]=eigenfaces[i][j];
            }
        }
        return eigenfacesVerified;
    }

    public static double[][] imageReconstruction(double[] mediumVector, double[][] eigenFaces, double[][] weights) {
        double[][] imageReconstructed = new double[mediumVector.length][weights[0].length];

        for (int currentImage = 0; currentImage < weights[0].length; currentImage++) {
            for (int currentPixel = 0; currentPixel < mediumVector.length; currentPixel++) {
                imageReconstructed[currentPixel][currentImage] = mediumVector[currentPixel];
                for (int k = 0; k < weights.length; k++) {
                    imageReconstructed[currentPixel][currentImage] += eigenFaces[currentPixel][k] * weights[k][currentImage];
                }
            }
        }

        return imageReconstructed;
    }

    public static double[][] weightCalculator(double[][] u, double[][] a) {
        double[][] weights = new double[u[0].length][u[0].length];

        for (int i = 0; i < u[0].length; i++) {
            for (int j = 0; j < u[0].length; j++) {
                for (int k = 0; k < u.length; k++) {
                    weights[j][i]+=u[k][j]*a[k][i];
                }
            }
        }
        return weights;
    }

    public static double[][] eigenfacesCalculator(double[][] eigenvectors) {
        int numberPixels = eigenvectors.length;    // Rows
        int numberImages = eigenvectors[0].length; // Columns
        double[][] normalizedEigenvectors = new double[numberPixels][numberImages];

        for (int i = 0; i < numberImages; i++) {
            double squaredSum = 0;
            for (double[] eigenvector : eigenvectors) {
                squaredSum += Math.pow(eigenvector[i], 2);
            }
            double norm = Math.sqrt(squaredSum);

            for (int j = 0; j < numberPixels; j++) {
                normalizedEigenvectors[j][i] = eigenvectors[j][i] / norm;
            }
        }
        return normalizedEigenvectors;
    }


    public static double[][] matrixATAMultiplier(double[][] matrixA) {
        double[][] matrixAT= transposeMatrix(matrixA);
        return multiplyMatrices(matrixAT,matrixA);
    }

    public static double[][] eigenVectorsCalculator(double[][] matrixMultipliedATA, double[][] matrixA) {
        RealMatrix realMatrixATA = MatrixUtils.createRealMatrix(matrixMultipliedATA);
        EigenDecomposition eigenDecompositionATA = new EigenDecomposition(realMatrixATA);
        double[][] eigenVectorATA = eigenDecompositionATA.getV().getData();

        return multiplyMatrices(matrixA, eigenVectorATA);
    }

    public static double[] eigenValueCalculator(double[][] matrixMultipliedATA) {
        RealMatrix realMatrix = MatrixUtils.createRealMatrix(matrixMultipliedATA);
        EigenDecomposition eigenDecomposition = new EigenDecomposition(realMatrix);
        return eigenDecomposition.getRealEigenvalues();
    }

    public static double[][] covarianceCalculator(double[][] matrixMultiplied) {
        double[][] matrixCovariance = new double[matrixMultiplied.length][matrixMultiplied[0].length];

        for (int line = 0; line < matrixMultiplied.length; line++) {
            for (int column = 0; column < matrixMultiplied[0].length; column++) {
                matrixCovariance[line][column] = matrixMultiplied[line][column]/ matrixMultiplied[0].length;
            }
        }
        return matrixCovariance;
    }

    //                                       FUNCTION 3

    public static void function3(int numEigenfaces, File targetImagePath, File databaseDirPath) throws IOException{
        // 1) Load images from the database:
        File[] imageFiles = getImageFiles(String.valueOf(databaseDirPath));
        if (imageFiles == null || imageFiles.length == 0) {
            System.out.println("ERROR: No images found in the database directory.");
            return;
        }
        double[][] databaseImages = loadImagesFromFiles(imageFiles);
        double[][] transposedDatabaseImages = transposeMatrix(databaseImages);
        double[] meanFace = calculateMediumVector(transposedDatabaseImages);
        double[][] centeredImages = differenceBetweenImageMeanFace(transposedDatabaseImages, meanFace);
        double[][] covarianceMatrix = covarianceCalculator(matrixATAMultiplier(centeredImages));
        double[][] eigenfaces = calculateEigenfaces(centeredImages, performEigenDecomposition(covarianceMatrix));
        double[][] selectedEigenfaces = eigenfacesVerifier(eigenfaces, numEigenfaces);
        numEigenfaces = selectedEigenfaces[0].length;

        // Step 4: Process target image
        double[] targetImage = validateTargetImage(targetImagePath,meanFace);
        if (targetImage==null)
            return;
        double[] targetCentered = centerImage(targetImage, meanFace);
        double[] targetWeights = projectImage(targetCentered, selectedEigenfaces);

        // Step 5: Compute weights for database images
        double[][] databaseWeights = computeWeightsForDatabase(centeredImages, selectedEigenfaces);

        // Step 6: Find the closest image
        int closestIndex = findClosestImage(targetWeights, databaseWeights);

        outputFunction3(numEigenfaces,targetWeights,databaseWeights,closestIndex,imageFiles);
    }

    public static File[] getImageFiles(String directoryPath) {
        File directory = new File(directoryPath);
        if (!directory.exists() || !directory.isDirectory()) {
            return null;
        }
        return directory.listFiles((file, name) -> name.toLowerCase().endsWith(".png"));
    }

    public static double[][] loadImagesFromFiles(File[] imageFiles) {
        double[][] images = new double[imageFiles.length][];
        for (int i = 0; i < imageFiles.length; i++) {
            images[i] = loadPngAsGrayscale(imageFiles[i].getAbsolutePath());
        }
        return images;
    }

    public static double[] loadPngAsGrayscale(String imagePath) {
        try {
            BufferedImage img = ImageIO.read(new File(imagePath));
            if (img == null) {
                throw new IOException("The provided file is not a valid PNG image.");
            }

            int width = img.getWidth();
            int height = img.getHeight();
            double[] vectorizedImage = new double[width * height];

            // Convert each pixel to grayscale intensity:
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int rgb = img.getRGB(x, y);
                    int red = (rgb >> 16) & 0xFF;
                    int green = (rgb >> 8) & 0xFF;
                    int blue = rgb & 0xFF;

                    // Average RGB values to compute grayscale intensity:
                    vectorizedImage[y * width + x] = (red + green + blue) / 3.0;
                }
            }
            return vectorizedImage;
        } catch (IOException e) {
            System.out.println("ERROR: Loading PNG image: " + imagePath + ". " + e.getMessage());
            return null;
        }
    }

    public static double[] centerImage(double[] image, double[] meanFace) {
        double[] centered = new double[image.length];
        for (int i = 0; i < image.length; i++) {
            centered[i] = image[i] - meanFace[i];
        }
        return centered;
    }

    public static double[][] computeWeightsForDatabase(double[][] centeredImages, double[][] selectedEigenfaces) {
        int numImages = centeredImages[0].length; // Number of images.
        int numEigenfaces = selectedEigenfaces.length; // Number of eigenfaces.
        double[][] weights = new double[numImages][numEigenfaces];
        for (int i = 0; i < numImages; i++) {
            double[] centeredImage = new double[centeredImages.length];
            for (int j = 0; j < centeredImages.length; j++) {
                centeredImage[j] = centeredImages[j][i];
            }
            weights[i] = projectImage(centeredImage, selectedEigenfaces);
        }
        return weights;
    }

    public static double[] projectImage(double[] centeredImage, double[][] eigenfaces) {
        double[] weights = new double[eigenfaces.length];

        for (int i = 0; i < eigenfaces.length; i++) {
            // Iterate only over the valid range:
            for (int j = 0; j < eigenfaces[i].length; j++) {
                weights[i] += eigenfaces[i][j] * centeredImage[j];
            }
        }

        return weights;
    }

    public static int findClosestImage(double[] targetWeights, double[][] baseWeights) {
        int closestIndex = 0;
        double minDistance = calculateEuclideanDistance(targetWeights, baseWeights[0]);

        for (int i = 1; i < baseWeights.length; i++) {
            double distance = calculateEuclideanDistance(targetWeights, baseWeights[i]);
            if (distance < minDistance) {
                minDistance = distance;
                closestIndex = i;
            }
        }
        return closestIndex;
    }

    public static double calculateEuclideanDistance(double[] vector1, double[] vector2) {
        double sum = 0.0;
        for (int i = 0; i < vector1.length; i++) {
            sum += Math.pow(vector1[i] - vector2[i], 2);
        }
        return Math.sqrt(sum);
    }

    public static double[] validateTargetImage(File targetImagePath, double[] meanFace) {
        double[] targetImage = loadPngAsGrayscale(String.valueOf(targetImagePath));
        if (targetImage == null) {
            System.out.println("ERROR: Failed to load the target image. Exiting.");
            return null;
        }
        if (targetImage.length != meanFace.length) {
            System.out.println("ERROR: Target image resolution does not match the database images.");
            return null;
        }
        return targetImage;
    }

    public static void outputFunction3 (int numEigenfaces, double[] targetWeights, double[][] databaseWeights, int closestIndex, File[] imageFiles )throws IOException {
        System.out.println("Number of eigenfaces used: " + numEigenfaces);
        System.out.print("\nTarget Weights:\n");
        printVector(targetWeights);
        System.out.println();

        System.out.println("Database Weights:");
        for (int i = 0; i < databaseWeights.length; i++) {
            System.out.printf("Image %02d: ", i + 1);
            printVector(databaseWeights[i]);
        }

        System.out.println("\nDistances to database images:");
        for (int i = 0; i < databaseWeights.length; i++) {
            double distance = calculateEuclideanDistance(targetWeights, databaseWeights[i]);
            System.out.printf("Image %02d: Distance = %.2f\n", i + 1, distance);
        }
        System.out.printf("\nClosest image index: Image %02d\n", (closestIndex + 1));

        // Save the closest image as a JPG in the "Identificacao" directory:
        File closestImageFile = imageFiles[closestIndex];
        File outputClosestImageFile = new File("Identificacao/closest_image.jpg");
        Files.copy(closestImageFile.toPath(), outputClosestImageFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    //                                       FUNCTION 4

    public static void function4(int numberVectors, File directoryPathBankImages) throws IOException {
        // 1) Load the images from the directory into a matrix:
        double[][] matrixAllImages = directoryToMatrixOfFiles(directoryPathBankImages);
        if (matrixAllImages==null)
            return;

        // 2) Calculate the mean face (µ vector):
        double[] meanFace = calculateMediumVector(matrixAllImages);

        // 3) Compute the difference matrix A (image - mean face):
        double[][] centeredImages = differenceBetweenImageMeanFace(matrixAllImages, meanFace);

        // 4) Compute the covariance matrix and eigenfaces:
        double[][] covarianceMatrix = matrixATAMultiplier(centeredImages);
        EigenDecomposition eigenDecomposition = performEigenDecomposition(covarianceMatrix);
        double[] eigenvalues = eigenDecomposition.getRealEigenvalues();
        double[][] eigenfaces = calculateEigenfaces(centeredImages, eigenDecomposition);

        // 5) Verify and limit eigenfaces based on the input number:
        double[][] selectedEigenfaces = eigenfacesVerifier(eigenfaces, numberVectors);

        saveEigenfacesToCSV(meanFace, selectedEigenfaces, eigenvalues, "EigenfacesCSV", 2);

        // 6) Generate and print images for each eigenface:
        for (int i = 0; i < selectedEigenfaces[0].length; i++) {
            processEigenface(meanFace, selectedEigenfaces, eigenvalues, i);
        }

        // 7) Generate and print the CSV files for all the new generated normalized eigenfaces:
        saveEigenfacesToCSV(meanFace, selectedEigenfaces, eigenvalues, "NormalizedEigenfacesCSV", 2);
    }

    public static void saveEigenfacesToCSV(double[] meanFace, double[][] selectedEigenfaces, double[] eigenvalues, String outputDirectory, int caseCurrent) throws IOException {
        for (int i = 0; i < selectedEigenfaces[0].length; i++) {
            double[] normalizedEigenfaceImage= processEigenfaceHelper(meanFace,selectedEigenfaces,eigenvalues,i);

            // Convert the normalized vector into a 2D matrix (grayscaleMatrix) for saving as CSV:
            int size = (int) Math.sqrt(normalizedEigenfaceImage.length);
            double[][] grayscaleMatrix = new double[size][size];
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    grayscaleMatrix[y][x] = normalizedEigenfaceImage[y * size + x];
                }
            }
            // Save the matrix to a CSV file according to case:
            if (caseCurrent==1)
                saveMatrixToCSV(grayscaleMatrix, outputDirectory + "/eigenfaceCSV_" + (i + 1) + ".csv");
            if (caseCurrent==2)
                saveMatrixToCSV(grayscaleMatrix, outputDirectory + "/eigenfaceCSV_" + (i + 1) + "_transformada.csv");
            if (caseCurrent==3) {
                int[][] grayscaleImage = vectorToGrayscaleArray(normalizedEigenfaceImage, size);

                // Save the generated image as both JPG and CSV:
                GrayscaleArray.arrayToJPG(grayscaleImage, "Output", "eigenface_" + (i + 1) + ".jpg");
            }
        }
    }

    public static EigenDecomposition performEigenDecomposition(double[][] covarianceMatrix) {
        RealMatrix realCovarianceMatrix = MatrixUtils.createRealMatrix(covarianceMatrix);
        return new EigenDecomposition(realCovarianceMatrix);
    }

    public static double[][] calculateEigenfaces(double[][] centeredImages, EigenDecomposition eigenDecomposition) {
        double[] eigenvalues = eigenDecomposition.getRealEigenvalues();
        int numImages = centeredImages[0].length;
        int numPixels = centeredImages.length;

        double[][] eigenfaces = new double[numPixels][numImages];
        for (int i = 0; i < numImages; i++) {
            double eigenvalue = eigenvalues[i];
            if (eigenvalue > 0) {
                double normalizationFactor = Math.sqrt(eigenvalue);
                for (int j = 0; j < numPixels; j++) {
                    eigenfaces[j][i] = (centeredImages[j][i] / (float) normalizationFactor);
                }
            }
        }

        return eigenfaces;
    }

    public static double[] applyImageGeneratingFormula(
        double[] meanFace,
        double[][] eigenfaces,
        double[] eigenvalues,
        int numberEigenfaces) {

        Random random = new Random();
        double[] newImage = new double[meanFace.length];

        // Copy meanFace to new Image:
        for (int i = 0; i < meanFace.length; i++) {
            newImage[i] = meanFace[i];
        }

        // Generate random weights and add the weighted eigenfaces:
        for (int i = 0; i < numberEigenfaces; i++) {
            double lambdaSqrt = Math.sqrt(eigenvalues[i]);
            double weight = random.nextDouble() * (2 * lambdaSqrt) - lambdaSqrt; // Random in [-sqrt(lambda), +sqrt(lambda)].

            for (int j = 0; j < eigenfaces.length; j++) {
                newImage[j] += weight * eigenfaces[j][i];
            }
        }
        return newImage;
    }

    public static double[] normalizeToGrayscale(double[] image) {
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;

        // Calculate min and max using a loop:
        for (double value : image) {
            if (value < min) {
                min = value;
            }
            if (value > max) {
                max = value;
            }
        }

        double[] normalized = new double[image.length];
        for (int i = 0; i < image.length; i++) {
            normalized[i] = (image[i] - min) / (max - min) * 255.0;
        }
        return normalized;
    }

    public static void processEigenface(double[] meanFace, double[][] selectedEigenfaces, double[] eigenvalues, int eigenfaceIndex) {
        double[] normalizedEigenfaceImage= processEigenfaceHelper(meanFace,selectedEigenfaces,eigenvalues,eigenfaceIndex);
        // Convert the normalized vector into a grayscale matrix:
        int size = (int) Math.sqrt(normalizedEigenfaceImage.length); // Assuming square images.
        int[][] grayscaleImage = vectorToGrayscaleArray(normalizedEigenfaceImage, size);

        // Save the generated image as both JPG and CSV:
        GrayscaleArray.arrayToJPG(grayscaleImage, "Output", "eigenface_" + (eigenfaceIndex + 1) + ".jpg");
    }

    private static double[] processEigenfaceHelper(double[] meanFace, double[][] selectedEigenfaces, double[] eigenvalues, int eigenfaceIndex) {
        // Initialize weights for this eigenface:
        double[] weights = new double[selectedEigenfaces[0].length];

        // Assign weight for the current eigenface based on its eigenvalue:
        weights[eigenfaceIndex] = eigenvalues[eigenfaceIndex] / eigenvalues[0]; // Normalize relative to the largest eigenvalue.

        // Generate the eigenface image using the selected eigenface and weights:
        double[] eigenfaceImage = applyImageGeneratingFormula(meanFace, selectedEigenfaces, eigenvalues, weights.length);

        // Normalize the eigenface image so that its values fall within the range [0, 255]:
        return normalizeToGrayscale(eigenfaceImage);
    }


    public static int[][] vectorToGrayscaleArray(double[] vector, int size) {
        int[][] grayscaleArray = new int[size][size];
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int index = y * size + x;
                int pixelValue = (int) Math.round(vector[index]);
                // Clamp pixel values between 0 and 255:
                grayscaleArray[y][x] = Math.max(0, Math.min(255, pixelValue));
            }
        }
        return grayscaleArray;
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

    public static double[][] addMatrices(double[][] matrix1, double[][] matrix2){
        if (checkMatricesDimensions(matrix1, matrix2)) {
            int rows = matrix1.length;
            int cols = matrix1[0].length;
            double[][] result = new double[rows][cols];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    result[i][j] = matrix1[i][j] + matrix2[i][j];
                }
            }
            return result;
        } else {
            System.out.println("ERROR: The matrices have different dimensions and therefore cannot add each other.");
            return null;
        }
    }

    public static double[][] subtractMatrices(double[][] matrix1, double[][] matrix2) {
        if (checkMatricesDimensions(matrix1, matrix2)) {
            int rows = matrix1.length;
            int cols = matrix1[0].length;
            double[][] result = new double[rows][cols];
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    result[i][j] = matrix1[i][j] - matrix2[i][j];
                }
            }
            return result;
        } else {
            System.out.println("ERROR: The matrices have different dimensions and therefore cannot subtract each other.");
            return null;
        }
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

    public static boolean checkMatricesDimensionsForMultiplication(double[][] matrix1, double[][] matrix2) {
        if (matrix1[0].length != matrix2.length) {
            System.out.println("ERROR: The matrices cannot perform this multiplication operation.");
            return true;
        }
        return false;
    }

    public static double calculateMAE(double[][] originalMatrix, double[][] rebuiltMatrix) {
        double errorMetric = 0.0;

        for (int i = 0; i < rebuiltMatrix.length; i++) {
            for (int j = 0; j < rebuiltMatrix[i].length; j++) {
                errorMetric += Math.abs(originalMatrix[i][j] - rebuiltMatrix[i][j]);
            }
        }
        return errorMetric / (originalMatrix.length * originalMatrix[0].length);
    }


    public static double[][] selectEigenvectorsMatrix(double[][] matrix, int numberOfValues) {
        int rows = matrix.length;
        double[][] selectedMatrix = new double[rows][numberOfValues];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < numberOfValues; j++) {
                selectedMatrix[i][j] = matrix[i][j];
            }
        }
        return selectedMatrix;
    }

    public static void printMatrix(double[][] matrix) {
        for (double[] row : matrix) {
            for (double value : row) {
                System.out.printf("%10.2f ", value);
            }
            System.out.println();
        }
        System.out.println();
    }

    public static void saveMatrixToCSV(double[][] matrix, String filePath) throws IOException {
        FileWriter writer = new FileWriter(filePath);
        for (double[] row : matrix) {
            for (int j = 0; j < row.length; j++) {
                writer.append(String.valueOf(Math.round(row[j]*100)/100.0));
                if (j < row.length - 1) writer.append(",");
            }
            writer.append("\n");
        }
        writer.close();
    }

    public static void printVector (double[] vector) {
        for (double value : vector) {
            System.out.printf("%8.2f ", Math.round(value*100)/100.0);
        }
        System.out.println();
    }

    public static boolean checkMatricesDimensions(double[][] matrix1, double[][] matrix2) {
        return matrix1.length == matrix2.length && matrix1[0].length == matrix2[0].length;
    }

    public static boolean checkVectorsDimensions(double[] vector1, double[] vector2) {
        return vector1.length == vector2.length;
    }

    public static boolean matricesAreEqual(double[][] matrix1, double[][] matrix2) {
        if (!checkMatricesDimensions(matrix1, matrix2)) {
            return false;
        }
        for (int i = 0; i < matrix1.length; i++) {
            for (int j = 0; j < matrix1[i].length; j++) {
                if (matrix1[i][j] != matrix2[i][j]) {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean vectorsAreEqual(double[] vector1, double[] vector2) {
        if (!checkVectorsDimensions(vector1, vector2)) {
            return false;
        }
        for (int i = 0; i < vector1.length; i++) {
            if (vector1[i] != vector2[i]) {
                return false;
            }
        }
        return true;
    }
}
