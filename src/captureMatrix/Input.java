package captureMatrix;

import java.util.Scanner;

public class Input {
    public static void main(String[] args) {
        int function=0;
        int numberVectors=-1;
        String filePathCSVImage=null;
        String directoryPathBankImages=null;
        if (args.length > 0) {
            function=Integer.parseInt(nonInteractiveMode("-f",args));
            numberVectors=Integer.parseInt(nonInteractiveMode("-k",args));
            if (function==1||function==3)
                filePathCSVImage=nonInteractiveMode("-i",args);
            if (function==2||function==3)
                directoryPathBankImages=nonInteractiveMode("-d",args);
        } else {
            function=Integer.parseInt(interactiveMode(1));
            numberVectors=Integer.parseInt(interactiveMode(2));
            if (function==1||function==3)
                filePathCSVImage=interactiveMode(3);
            if (function==2||function==3)
                directoryPathBankImages=interactiveMode(4);
        }
    }

    public static String nonInteractiveMode(String parameter, String[] args) {
        for (int i = 0; i < args.length-1; i++) {
            if (args[i].equals(parameter))
                return args[i+1];
        }
        return null;
    }

    public static String interactiveMode(int caso) {
        Scanner read = new Scanner(System.in);
        if (caso==1) {
            System.out.println("-----------------------------------------------");
            System.out.println("Welcome to LAPR1 Project from the DreamTeam🧠");
            System.out.println("-----------------------------------------------");
            System.out.println("Please provide some arguments, such as:");
            System.out.print("The function you want to execute (1/2/3): ");
            return String.valueOf(read.nextInt());
        }
        if (caso==2) {
            System.out.print("The number of self vectors/eigenfaces to use: ");
            return String.valueOf(read.nextInt());
        }
        if (caso==3){
            System.out.print("The filepath of the .csv file that contains the matrix/image: ");
            return read.next();
        };
        System.out.print("The directory path that contains the bank of images: ");
        return read.next();
    }
}
