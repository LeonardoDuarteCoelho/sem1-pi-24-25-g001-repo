package org.DreamTeam;

import org.la4j.Matrix;
import org.la4j.matrix.dense.Basic2DMatrix;

public class Main {
    public static void main(String[] args) {
        Matrix matrix = new Basic2DMatrix(new double[][] {
                {1.0, 2.0},
                {3.0, 4.0}
        });
        System.out.println("Matriz: " + matrix);
    }
}
