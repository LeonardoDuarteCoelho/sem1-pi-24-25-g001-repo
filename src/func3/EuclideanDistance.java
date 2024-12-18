package func3;

public class EuclideanDistance {

    public static void main(String[] args) {
        // Example vectors for testing, placeholder
        double[] vetor1 = {1.5, 2.1};
        double[] vetor2 = {0.8, 1.3};

        double distance = calculateEuclideanDistance(vetor1, vetor2);
        System.out.println(distance);
    }

    // Calculate the euclidean distance
    public static double calculateEuclideanDistance(double[] vetor1, double[] vetor2) {

        double sum = 0.0;
        for (int i = 0; i < vetor1.length; i++) {
            sum += Math.pow(vetor1[i] - vetor2[i], 2);
        }

        return Math.sqrt(sum);
    }
}