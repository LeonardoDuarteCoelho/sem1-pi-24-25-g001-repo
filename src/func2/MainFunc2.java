package func2;

import func1.Main;
import mathOps.MathOps;
import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;

import java.io.File;
import java.io.FileNotFoundException;

public class MainFunc2 {
    public static void main(String[] vars) throws FileNotFoundException {
        int k = 8;
        File imageBankDirectory= new File("examples/exemploMatrizesImagensCSVFuncionalidades2e3");
        double[][] matrixAllImages=directoryToMatrixOfFiles(imageBankDirectory);
        //VERIFICADO ATÈ AQUI
        double[] vetorµ = vetorµCalculator(matrixAllImages);
        MathOps.printVector(vetorµ);

        double[][] matrixA = diffenceBetweenImageMeanface(matrixAllImages,vetorµ);
        double[][] matrixATA = matrixATAMultiplier(matrixA);
        double[][] matrixCovariances = covarianceCalculator(matrixATA);

        double[] eigenvalues = eigenValueCalculator(matrixATA);
        double[][] eigenvectors = eigenVectorsCalculator(matrixATA,matrixA); //REVIEW
        double[][] eigenFaces = eigenfacesVerifier(eigenfacesCalculator(eigenvectors),k);
        double[][] weights = weightCalculator(eigenFaces,matrixA);
        double[][] reconstructedImage = imageReconstructer(vetorµ,eigenFaces,weights);

   }

    private static double[][] eigenfacesVerifier(double[][] eigenfaces, int numberEigenfaces) {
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

    private static double[][] imageReconstructer(double[] vetorµ, double[][] eigenFaces, double[][] wheights) {
        double[][] imageReconstructed = new double[vetorµ.length][wheights[0].length];

        for (int currentImage = 0; currentImage < wheights[0].length; currentImage++) {
            for (int currentPixel = 0; currentPixel < vetorµ.length; currentPixel++) {
                imageReconstructed[currentPixel][currentImage] = vetorµ[currentPixel];
                for (int k = 0; k < wheights.length; k++) {
                    // Adicione a contribuição das Eigenfaces
                    imageReconstructed[currentPixel][currentImage] += eigenFaces[currentPixel][k] * wheights[k][currentImage];
                }
            }
        }

        return imageReconstructed;
    }

    private static double[][] weightCalculator(double[][] u, double[][] a) {
        double[][] wheights = new double[u[0].length][u[0].length];

        for (int i = 0; i < u[0].length; i++) {
            for (int j = 0; j < u[0].length; j++) {
                for (int k = 0; k < u.length; k++) {
                    wheights[j][i]+=u[k][j]*a[k][i];
                }
            }
        }
        return wheights;
    }

    private static double[][] eigenfacesCalculator(double[][] eigenvectors) {
        int numberPixels = eigenvectors.length;    //rows
        int numberImages = eigenvectors[0].length; //columns

        // Matriz para armazenar os vetores normalizados
        double[][] normalizedEigenvectors = new double[numberPixels][numberImages];

        for (int i = 0; i < numberImages; i++) {
            // Calcula a norma do vetor
            double squaredSum = 0;
            for (int j = 0; j < numberPixels; j++) {
                squaredSum += Math.pow(eigenvectors[j][i], 2);
            }
            double norm = Math.sqrt(squaredSum);

            // Normaliza o vetor
            for (int j = 0; j < numberPixels; j++) {
                normalizedEigenvectors[j][i] = eigenvectors[j][i] / norm;
            }
        }
        return normalizedEigenvectors;
    }


    private static double[][] matrixATAMultiplier(double[][] matrixA) {
        double[][] matrixAT= Main.transposeMatrix(matrixA);
        double[][] matrixMultiplied = Main.multiplyMatrices(matrixAT,matrixA);
        return matrixMultiplied;
    }

    private static double[][] eigenVectorsCalculator(double[][] matrixMultipliedATA, double[][] matrixA) {
        RealMatrix realMatrixATA = MatrixUtils.createRealMatrix(matrixMultipliedATA);
        EigenDecomposition eigenDecompositionATA = new EigenDecomposition(realMatrixATA);
        double[][] eigenVectorATA = eigenDecompositionATA.getV().getData();

        return Main.multiplyMatrices(matrixA, eigenVectorATA);
    }

    private static double[] eigenValueCalculator(double[][] matrixMultipliedATA) {
        RealMatrix realMatrix = MatrixUtils.createRealMatrix(matrixMultipliedATA);
        EigenDecomposition eigenDecomposition = new EigenDecomposition(realMatrix);
        return eigenDecomposition.getRealEigenvalues();
    }

    private static double[][] covarianceCalculator(double[][] matrixMultiplied) {

        double[][] matrixCovariance = new double[matrixMultiplied.length][matrixMultiplied[0].length];

        for (int i = 0; i < matrixMultiplied.length; i++) {
            for (int j = 0; j < matrixMultiplied[0].length; j++) {
                matrixCovariance[i][j] = matrixMultiplied[i][j]/ matrixMultiplied.length;
            }
        }
        return matrixCovariance;
    }

    private static double[][] diffenceBetweenImageMeanface(double[][] matrixAllImages, double[] vetorµ) {
        double[][] matrixDifference = new double[matrixAllImages.length][matrixAllImages[0].length];
        for (int i = 0; i < matrixAllImages.length; i++) {
            for (int j = 0; j < matrixAllImages[0].length; j++) { //Irá percorrer Pixeis Iguais das Imagens todas
                matrixDifference[i][j] = matrixAllImages[i][j]-vetorµ[i];
            }
        }
        return matrixDifference;
    }

    private static double[] vetorµCalculator(double[][] matrixAllImages) {
        double[] vetorµAllImages = new double[matrixAllImages.length];
        int numberOfPixelsTotal=matrixAllImages.length;
        int numberOfImages = matrixAllImages[0].length;
        for (int i = 0; i < numberOfPixelsTotal; i++) {
            vetorµAllImages[i]=0.0;
            for (int j = 0; j < numberOfImages; j++) {
                vetorµAllImages[i] += matrixAllImages[i][j]/numberOfImages; //Irá escrever diretamente o valor de 1/N * Pixel
            }
        }
        return vetorµAllImages;
    }

    private static double[] valuesRounder(double[] vectorToRound) {
        for (int i = 0; i < vectorToRound.length; i++) {
            vectorToRound[i]=(double) Math.round(vectorToRound[i] * 100) /100; //Arredonda para 0.00
        }
        return vectorToRound;
    }

    public static double[][] directoryToMatrixOfFiles(File directoryBankImages) throws FileNotFoundException {
        File[] files = directoryBankImages.listFiles();
        File[] filesCSV= fileDetectorType(files,".csv");
        StringBuilder matrixAllImages = new StringBuilder();
        for (File file : filesCSV) {
            String arrayMatrix = fileToStringArray(file.getAbsolutePath());
            matrixAllImages.append(arrayMatrix).append("\n");        }
        String[] arrayMatrixAll = matrixAllImages.toString().split("\n");
        String[][] matrixAll = new String[arrayMatrixAll.length][];
        for (int i = 0; i < arrayMatrixAll.length; i++) {
            matrixAll[i] = arrayMatrixAll[i].split(" ");
        }
        String[][] StringMatrixAllVertical = matrixTransposer(matrixAll);
        return stringTodouble(StringMatrixAllVertical);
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

    private static double[][] stringTodouble(String[][] stringMatrixAllVertical) {
        double[][] matrixFinal = new double[stringMatrixAllVertical.length][stringMatrixAllVertical[0].length];
        for (int i = 0; i < stringMatrixAllVertical.length; i++) {
            for (int j = 0; j < stringMatrixAllVertical[0].length; j++) {
                matrixFinal[i][j] = Double.parseDouble(stringMatrixAllVertical[i][j]);
            }
        }
        return matrixFinal;
    }

    public static File[] fileDetectorType(File[] files, String type) { //VERIFICADO E A FUNCIONAR
        StringBuilder wantedFiles = new StringBuilder();
        for (File file : files) {
            if (file.toString().endsWith(type)) {
                wantedFiles.append(file).append(" ");
            }
        }
        String[] csvFilesArray = wantedFiles.toString().split(" ");
        File[] csvFilesArrayFile = new File[csvFilesArray.length];
        for (int i = 0; i < csvFilesArray.length; i++) {
            csvFilesArrayFile[i] = new File(csvFilesArray[i]);
        }
        return csvFilesArrayFile;
    }

    public static String fileToStringArray(String absolutePath) throws FileNotFoundException {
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