package func3;

public class EuclideanDistance {
    /// Calculate the euclidean distance
    public static double calculateEuclideanDistance(double[] vetor1, double[] vetor2) {
        double sum = 0.0;
        for (int i = 0; i < vetor1.length; i++) {
            sum += Math.pow(vetor1[i] - vetor2[i], 2);
        }
        return Math.sqrt(sum);
    }
}