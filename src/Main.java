import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        System.out.println("-----------------------------------------------");
        System.out.println("Welcome to LAPR1 Project from the DreamTeam🧠");
        System.out.println("-----------------------------------------------");

        int function = Integer.parseInt(inputGrabber(args, "-f"));
        int numberVectors = Integer.parseInt(inputGrabber(args, "-k"));
        String filePathCSVImage = inputGrabber(args, "-i");
        String directoryPathBankImages = inputGrabber(args, "-d");

        if (invalidInputCatcher(function, numberVectors, new File(filePathCSVImage), new File(directoryPathBankImages)))
            functionCaller(function, numberVectors, new File(filePathCSVImage), new File(directoryPathBankImages));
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
                System.out.println("Please provide some arguments, such as:");
                System.out.print("The function you want to execute (1/2/3): ");
                return String.valueOf(read.nextInt());
            }
            case "-k" -> {
                System.out.print("The number of eigenvectors/eigenfaces to use: ");
                return String.valueOf(read.nextInt());
            }
            case "-i" -> {
                System.out.print("The filepath of the .csv file that contains the matrix/image: ");
                return read.next();
            }
            case "-d" -> {
                System.out.print("The directory path that contains the bank of images: ");
                String returner=read.next();
                System.out.println("-----------------------------------------------");
                return returner;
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
        if (function != 2 && !filePathCSVImage.isFile()) {
            System.out.println("ERROR: The file path of the .csv Image doesn't exist and it's needed for the function!");
            return false;
        } else if (function != 1 && !directoryPathBankImages.isDirectory()) {
            System.out.println("ERROR: The bank of images directory doesn't exist and it's needed for the function!");
            return false;
        }
        return true;
    }

    //                                       FUNCTION CALLER

    private static void functionCaller(int function, int numberVectors, File filePathCSVImage, File directoryPathBankImages) throws IOException {
        switch (function) {
            case 1 -> function1(numberVectors, filePathCSVImage);
            case 2 -> function2(numberVectors,directoryPathBankImages);
            case 3 -> function3(numberVectors,filePathCSVImage,directoryPathBankImages);
        }
    }

    //                                       FUNCTION 1

    private static void function1(int numberVectors, File filePathCSVImage) throws IOException {
        int[][] rawMainMatrix = inputMatrix(filePathCSVImage);
        if (!matrixVerifier(rawMainMatrix))
            return;
        // Pulling the 2D array data from the CSV file

        // Convert the 2D array to a RealMatrix
        double[][] mainMatrix = convertToDoubleMatrix(rawMainMatrix);// Verified by the previous class once we join everything this will not be an error
        RealMatrix realMatrix = MatrixUtils.createRealMatrix(mainMatrix);

        // Perform eigen decomposition
        EigenDecomposition eigenDecomposition = new EigenDecomposition(realMatrix);

        // Creates all the matrices necessary for the spectral decomposition
        double[][] eigenvectorsArray = getEigenvectorsMatrix(eigenDecomposition);
        double[][] eigenvaluesArray = getEigenvaluesMatrix(eigenDecomposition);
        int[] sortedIndices = getSortedIndicesByHighestEigenvalues(eigenvaluesArray);

        numberVectors= numberVectorsVerifier(numberVectors,rawMainMatrix);
        double[][] rebuiltMatrix = performSpectralDecomposition(rawMainMatrix, numberVectors);
        outputFunction1(numberVectors, eigenvaluesArray, eigenvectorsArray, rawMainMatrix, rebuiltMatrix,sortedIndices);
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
        int[] sortedIndices = getSortedIndicesByHighestEigenvalues(eigenvaluesArray);

        double[][] reducedEigenvectorsArray = selectEigenvectorsMatrix(eigenvectorsArray, numberOfValues,sortedIndices);
        double[][] reducedEigenvaluesArray = selectEigenvaluesMatrix(eigenvaluesArray, numberOfValues,sortedIndices);
        double[][] transposeReducedMatrix = transposeMatrix(reducedEigenvectorsArray);

        return approximationOfMainMatrix(reducedEigenvectorsArray, reducedEigenvaluesArray, transposeReducedMatrix);
    }

    private static double[][] selectEigenvaluesMatrix(double[][] eigenvaluesArray, int numberOfValues, int[] sortedIndices) {
        double[][] selectedMatrix = new double[numberOfValues][numberOfValues];
        for (int i = 0; i < numberOfValues; i++) {
            selectedMatrix[i][i] = eigenvaluesArray[sortedIndices[i]][sortedIndices[i]];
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

    public static int[] getSortedIndicesByHighestEigenvalues(double[][] eigenvaluesArray) {
        int size = eigenvaluesArray.length;
        double[] eigenvalues = new double[size];
        int[] indices = new int[size];
        for (int i = 0; i < size; i++) {
            eigenvalues[i] = eigenvaluesArray[i][i];
            indices[i] = i;
        }
        for (int i = 0; i < size - 1; i++) {
            for (int j = 0; j < size - i - 1; j++) {
                if (eigenvalues[indices[j]] <= eigenvalues[indices[j + 1]]) {
                    int temp = indices[j];
                    indices[j] = indices[j + 1];
                    indices[j + 1] = temp;
                }
            }
        }
        return indices;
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

        return matrixFormater(lines);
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

    private static void outputFunction1(
            int numberOfValues,
            double[][] eigenvaluesArray,
            double[][] eigenvectorsArray,
            int[][] rawMainMatrix,
            double[][] rebuiltMatrix,
            int[] sortedIndices) throws IOException {


        System.out.println("Spectral Decomposition Results:");
        System.out.println("-----------------------------------------------");
        System.out.printf("Number of Eigenvalues Used: %d%n", numberOfValues);

        System.out.println("\nTop Eigenvalues:");
        for (int i = 0; i < numberOfValues; i++) {
            System.out.printf("Eigenvalue %d: %.2f%n", i + 1, eigenvaluesArray[sortedIndices[i]][sortedIndices[i]]);
        }

        System.out.println("\nCorresponding Eigenvectors:");
        printMatrix(selectEigenvectorsMatrix(eigenvectorsArray, numberOfValues,sortedIndices));

        double EAM = calculateMAE(rawMainMatrix, rebuiltMatrix);
        System.out.printf("Mean Absolute Error (MAE): %.2f%n", EAM);

        System.out.println("\nReconstructed Matrix:");
        printMatrix(rebuiltMatrix);
        saveMatrixToCSV(rebuiltMatrix, "src/Output/rebuiltMatrix.csv");
    }

    //                                       FUNCTION 2

    public static void function2(int numberEigenfaces, File bankOfImagesDirectory) throws IOException {
        // Example, replace with a method to bring in the array of already defined images
        double[][] allImagesMatrix = allMatrixToVector(bankOfImagesDirectory.listFiles()); // Image

        // 1) Calculate mean face
        double[] meanFace = calculateMeanFace(allImagesMatrix);

        // 2) Center images, subtracting mean face
        double[][] centeredImages = calculateCenteredImages(allImagesMatrix, meanFace);

        // 3) Calculate the Covariance Matrix (X^T X / N)
        double[][] covarianceMatrix = calculateSmallCovarianceMatrix(centeredImages);

        // 4) Perform eigen decomposition on the smaller covariance matrix
        EigenDecomposition eigenDecomposition = performEigenDecomposition(covarianceMatrix);

        // 5) Calculate the eigenfaces from the eigenvectors of the smaller covariance matrix
        double[][] eigenfaces = calculateEigenfaces(centeredImages, eigenDecomposition);

        // 6) Select the top k eigenfaces
            //Verifies if k is valid:
        numberEigenfaces= eigenNumberVerifier(eigenfaces,numberEigenfaces);
        double[][] selectedEigenfaces = selectTopKEigenfaces(eigenfaces, numberEigenfaces);

        double[][] projectedWeights = computeWeightsForDatabase(centeredImages,selectedEigenfaces);
        outputFunction2(meanFace, covarianceMatrix, projectedWeights, numberEigenfaces,centeredImages,eigenfaces);

    }

    private static void outputFunction2(double[] meanFace, double[][] covarianceMatrix, double[][] projectedWeights, int numberEigenfaces, double[][]centeredImages, double[][]eigenfaces) throws IOException {
        System.out.println("µ Vector:");
        printArray(meanFace);
        System.out.println();
        System.out.println("Covariance Matrix:");
        printMatrix(covarianceMatrix);
        System.out.println("Number of eigenfaces used: " + numberEigenfaces);
        System.out.println();

        // Print the projected weights for the image
        System.out.println("Projected Weights: ");
        for (int i = 0; i < projectedWeights.length; i++) {
            System.out.printf("  Image %d:\n", i+1);
            printMatrix(projectedWeights);
        }

        double[][] reconstructedMatrixes = reconstructMatrixes(centeredImages, eigenfaces, meanFace);

        for (int i=0;i<reconstructedMatrixes[0].length;i++) {
            double[][] tempReconstructedImage=arrayToMatrix(reconstructedMatrixes, i);
            saveMatrixToCSV(tempReconstructedImage, "ImagensReconstruidas/image" + i + ".csv");
            GrayscaleArray.arrayToJPG(doubleToInt(tempReconstructedImage),"ImagensReconstruidas","image" + i);
        }
    }

    private static double[][] arrayToMatrix(double[][] reconstructedMatrices, int i) {
        // Transforms a column of the reconstructed matrices into a simple matrix that contains the reconstructed image
        int elementsCounter=reconstructedMatrices.length;
        double[][] arrayReconstructed= new double[(int) Math.sqrt(elementsCounter)][(int) Math.sqrt(elementsCounter)];
        int counterPrimary = 0;
        for (double[] row :arrayReconstructed) {
            for (int j = 0; j < arrayReconstructed[0].length; j++) {
                row[j]=reconstructedMatrices[counterPrimary][i];
            }
        }
        return arrayReconstructed;
    }

    private static double[][] reconstructMatrixes(double[][] centeredImages, double[][] eigenfaces, double[] meanFace) {
            int numImages = centeredImages[0].length; // Number of images (columns)
            int numPixels = centeredImages.length;   // Number of pixels per image (rows)

            double[][] reconstructedMatrixes = new double[numPixels][numImages];

            for (int i = 0; i < numImages; i++) { // Loop over images
                for (int j = 0; j < numPixels; j++) { // Loop over pixels
                    // Start with the mean face for each pixel
                    reconstructedMatrixes[j][i] = meanFace[j];
                    // Add the contributions from the eigenfaces
                    for (int k = 0; k < eigenfaces[0].length; k++) {
                        reconstructedMatrixes[j][i] += eigenfaces[j][k] * centeredImages[k][i];
                    }
                }
            }

            return reconstructedMatrixes;
        }


    public static double[][] allMatrixToVector(File[] bankOfImagesArray) throws FileNotFoundException {
        File[] filesCSV= CSVFileDetector(bankOfImagesArray);
        StringBuilder matrixAllMatrixFiles = new StringBuilder();
        for (File file : filesCSV) {
            String arrayMatrix = arrayMatrix(file.getAbsolutePath());
            matrixAllMatrixFiles.append(arrayMatrix).append("\n");
        }
        String[] arrayMatrixAll = matrixAllMatrixFiles.toString().split("\n");
        String[][] matrixAll = new String[arrayMatrixAll.length][];
        for (int i = 0; i < arrayMatrixAll.length; i++) {
            matrixAll[i] = arrayMatrixAll[i].split(" ");
        }
        String[][] StringMatrixAllVertical = matrixTranspose(matrixAll);
        return stringDouble(StringMatrixAllVertical);
    }

    public static String[][] matrixTranspose(String[][] matrix) {
        String[][] matrixTransposed = new String[matrix[0].length][matrix.length];

        for (int i = 0; i < matrix[0].length; i++) {
            for (int j = 0; j < matrix.length; j++) {
                matrixTransposed[i][j] = matrix[j][i];
            }
        }
        return matrixTransposed;
    }

    private static double[][] stringDouble(String[][] stringMatrixAllVertical) {
        double[][] matrixFinal = new double[stringMatrixAllVertical.length][stringMatrixAllVertical[0].length];
        for (int i = 0; i < stringMatrixAllVertical.length; i++) {
            for (int j = 0; j < stringMatrixAllVertical[0].length; j++) {
                matrixFinal[i][j] = Double.parseDouble(stringMatrixAllVertical[i][j]);
            }
        }
        return matrixFinal;
    }

    public static File[] CSVFileDetector(File[] files) {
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

    public static String arrayMatrix(String absolutePath) throws FileNotFoundException {
        String matrixCSV = csvFileReader(new File(absolutePath));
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

    public static double[] calculateMeanFace(double[][] matrixAllImages) {
        int numImages = matrixAllImages[0].length;
        int imageVetorSize = matrixAllImages.length;

        double[] meanFace = new double[imageVetorSize]; // It becomes a horizontal array of the vertical values

        // Media of the pixel values
        for (int i = 0; i < imageVetorSize; i++) {
            for (int j = 0; j < numImages; j++) {
                meanFace[i]+=matrixAllImages[i][j]/(double) numImages;
            }
        }

        return meanFace;
    }

    public static double[][] calculateCenteredImages(double[][] images, double[] meanFace) {
        int numImages = images[0].length; // Number of images (columns)
        int imageSize = images.length;    // Number of pixels per image (rows)

        double[][] centeredImages = new double[imageSize][numImages];

        // Subtract the mean face from each image (column-wise operation)
        for (int i = 0; i < numImages; i++) {
            for (int j = 0; j < imageSize; j++) {
                centeredImages[j][i] = images[j][i] - meanFace[j];
            }
        }

        return centeredImages;
    }

    private static double[][] calculateSmallCovarianceMatrix(double[][] centeredImages) {
        int numImages = centeredImages[0].length; // Number of images (columns)
        double[][] smallCovarianceMatrix = new double[numImages][numImages];

        // Calculate C' = X^T X / N
        for (int i = 0; i < numImages; i++) {
            for (int j = 0; j < numImages; j++) {
                double sum = 0.0;
                for (double[] centeredImage : centeredImages) {
                    sum += centeredImage[i] * centeredImage[j];
                }
                smallCovarianceMatrix[i][j] = sum / numImages;
            }
        }

        return smallCovarianceMatrix;
    }

    private static EigenDecomposition performEigenDecomposition(double[][] covarianceMatrix) {
        //ERRO PODE ESTAR AQUI
        RealMatrix realCovarianceMatrix = MatrixUtils.createRealMatrix(covarianceMatrix);
        return new EigenDecomposition(realCovarianceMatrix); // HÁ VALORES DENTRO DA VARIÁVEL QUE SÃO ZERO (FAZER DEBUG)
    }

    private static double[][] calculateEigenfaces(double[][] centeredImages, EigenDecomposition eigenDecomposition) {
        double[] eigenvalues = eigenDecomposition.getRealEigenvalues();
        RealMatrix eigenvectors = eigenDecomposition.getV();

        int numImages = centeredImages[0].length;
        int numPixels = centeredImages.length;

        double[][] eigenfaces = new double[numPixels][numImages];
        //ERRO VAI SE REFLETIR AQUI, VALORES ZERO NO EIGENFACES (QUANDO RETORNADO)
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

    private static double[][] selectTopKEigenfaces(double[][] eigenfaces, int k) {
        // Storing the selected eigenfaces
        double[][] selectedEigenfaces = new double[eigenfaces.length][k];

        // copies the first k eigenfaces
        for (int i = 0; i < eigenfaces.length; i++) {
            for (int j = 0; j < k; j++) {
                selectedEigenfaces[i][j] = eigenfaces[i][j];
            }
        }

        // normalize every eigenface (columns)
        for (int i = 0; i < selectedEigenfaces[0].length; i++) { // goes through every eigenface
            double norm = 0.0;

            // calculates the normalization of the vector
            for (double[] selectedEigenface : selectedEigenfaces) {
                norm += selectedEigenface[i] * selectedEigenface[i];
            }
            norm = Math.sqrt(norm);

            // divides every element for the norm, if it isn't 0
            if (norm != 0) {
                for (int j = 0; j < selectedEigenfaces.length; j++) {
                    selectedEigenfaces[j][i] /= norm;
                }
            }
        }

        return selectedEigenfaces;
    }


    private static int eigenNumberVerifier(double[][] eigenfaces, int numberEigenfaces) {
        int numTotalEigenfaces = eigenfaces[0].length;

        if (numberEigenfaces == -1 || numberEigenfaces > numTotalEigenfaces) {
            numberEigenfaces = numTotalEigenfaces;
        }
        return numberEigenfaces;
    }

    private static double[] projectImage(double[] centeredImage, double[][] selectedEigenfaces) {
        int numEigenfaces = selectedEigenfaces[0].length;
        double[] projections = new double[numEigenfaces];

        // Project the centered image onto the eigenfaces
        for (int j = 0; j < numEigenfaces; j++) {
            projections[j] = 0.0; // Initialization before adding
            for (int i = 0; i < centeredImage.length; i++) {
                projections[j] += centeredImage[i] * selectedEigenfaces[i][j];
            }
        }

        return projections;
    }

    //                                       FUNCTION 3

    public static void function3(int numEigenfaces, File targetImagePath, File databaseDirPath) {
        // 1) Load images from the database:
        File[] imageFiles = getImageFiles(String.valueOf(databaseDirPath));
        if (imageFiles == null || imageFiles.length == 0) {
            System.err.println("No images found in the database directory.");
            return;
        }
        double[][] databaseImages = loadImagesFromFiles(imageFiles);

        // 2) Compute mean face and eigenfaces:
        double[][] transposedDatabaseImages = transposeMatrix(databaseImages);
        double[] meanFace = calculateMeanFace(transposedDatabaseImages);
        double[][] centeredImages = calculateCenteredImages(transposedDatabaseImages, meanFace);
        double[][] covarianceMatrix = calculateSmallCovarianceMatrix(centeredImages);
        double[][] eigenfaces = calculateEigenfaces(centeredImages, performEigenDecomposition(covarianceMatrix));
        numEigenfaces=eigenNumberVerifier(eigenfaces,numEigenfaces);
        double[][] selectedEigenfaces = selectTopKEigenfaces(eigenfaces, numEigenfaces);

        // 3) Process target image:
        double[] targetImage = loadPngAsGrayscale(String.valueOf(targetImagePath));
        if (targetImage == null) {
            System.out.println("Failed to load the target image. Exiting.");
            return;
        }
        if (targetImage.length != meanFace.length) {
            System.out.println("ERROR: Target image resolution does not match the database images.");
            return;
        }
        double[] targetCentered = centerImage(targetImage, meanFace);
        double[] targetWeights = projectImage(targetCentered, selectedEigenfaces);

        // 4) Compute weights for database images:
        double[][] databaseWeights = computeWeightsForDatabase(centeredImages, selectedEigenfaces);

        // 5) Find the closest image:
        int closestIndex = findClosestImage(targetWeights, databaseWeights);

        // 6) Output results:
        System.out.println("\nNumber of eigenfaces used: " + numEigenfaces);
        System.out.print("Weights of the target image (Ωnova): ");
        printVector(targetWeights);
        System.out.println();
        System.out.println("\nDistances to database images:");
        for (int i = 0; i < databaseWeights.length; i++) {
            double distance = calculateEuclideanDistance(targetWeights, databaseWeights[i]);
            System.out.printf("Image %d: Distance = %.2f\n", i + 1, distance);
        }
        System.out.printf("\nClosest image index: Image %d\n", (closestIndex + 1));

        // 7) Save the closest image as a JPG in the "Identificacao" directory:
        File closestImageFile = imageFiles[closestIndex];
        double[] closestImageGrayscale = loadPngAsGrayscale(closestImageFile.getAbsolutePath());
    }

    /// Helper to save the closest image as JPG
    private static void saveClosestImageAsJPG(File closestImageFile) throws IOException {
        int[][] grayscaleData; // TODO!
        String outputDir = "src/Identificacao";
        String outputFileName = "closest_image.jpg";
        ImageWriter imageWriter = new ImageWriter();
        // imageWriter.writeArrayAsImage(grayscaleData, outputDir, outputFileName);
        System.out.println("Closest image successfully saved to: " + outputDir + "/" + outputFileName);
    }

    /// Helper to get image files from a directory
    private static File[] getImageFiles(String directoryPath) {
        File directory = new File(directoryPath);
        if (!directory.exists() || !directory.isDirectory()) {
            return null;
        }
        return directory.listFiles((file, name) -> name.toLowerCase().endsWith(".png"));
    }

    /// Helper to load images as vectors from PNG files
    private static double[][] loadImagesFromFiles(File[] imageFiles) {
        double[][] images = new double[imageFiles.length][];
        for (int i = 0; i < imageFiles.length; i++) {
            images[i] = loadPngAsGrayscale(imageFiles[i].getAbsolutePath());
        }
        return images;
    }

    /// Helper to load a grayscale image from a PNG file
    private static double[] loadPngAsGrayscale(String imagePath) {
        try {
            BufferedImage img = ImageIO.read(new File(imagePath));
            if (img == null) {
                throw new IOException("The provided file is not a valid PNG image.");
            }

            int width = img.getWidth();
            int height = img.getHeight();
            double[] vectorizedImage = new double[width * height];

            // Convert each pixel to grayscale intensity
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    int rgb = img.getRGB(x, y);
                    int red = (rgb >> 16) & 0xFF;
                    int green = (rgb >> 8) & 0xFF;
                    int blue = rgb & 0xFF;

                    // Average RGB values to compute grayscale intensity
                    vectorizedImage[y * width + x] = (red + green + blue) / 3.0;
                }
            }
            return vectorizedImage;
        } catch (IOException e) {
            System.out.println("Error loading PNG image: " + imagePath + ". " + e.getMessage());
            return null;
        }
    }

    /// Helper to center a single image
    private static double[] centerImage(double[] image, double[] meanFace) {
        double[] centered = new double[image.length];
        for (int i = 0; i < image.length; i++) {
            centered[i] = image[i] - meanFace[i];
        }
        return centered;
    }

    /// Helper to compute weights for all database images
    private static double[][] computeWeightsForDatabase(double[][] centeredImages, double[][] selectedEigenfaces) {
        int numImages = centeredImages[0].length; // Number of images
        int numEigenfaces = selectedEigenfaces.length; // Number of eigenfaces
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


    private static double[][] selectEigenvectorsMatrix(double[][] matrix, int numberOfValues, int[]sortedIndices) {
        int rows = matrix.length;
        double[][] selectedMatrix = new double[rows][numberOfValues];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < numberOfValues; j++) {
                selectedMatrix[i][j] = matrix[i][sortedIndices[j]];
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


    private static void printArray(double[] array) {
        for (double value : array){
            System.out.printf("%8.2f", value);
        }
        System.out.println();
    }

    private static void saveMatrixToCSV(double[][] matrix, String filePath) throws IOException {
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

    private static int[][] doubleToInt(double[][] doubleMatrix){
        int[][] intMatrix = new int[doubleMatrix.length][doubleMatrix[0].length];
        for (int i = 0; i < doubleMatrix.length; i++) {
            for (int j = 0; j < doubleMatrix[0].length; j++) {
                intMatrix[i][j]=(int) doubleMatrix[i][j];
            }
        }
        return intMatrix;
    }

    public static void printVector (double[] vector) {
        for (double value : vector) {
            System.out.printf("%8.3f ", value);
        }
    }

}
