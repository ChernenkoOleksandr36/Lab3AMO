package org.example.lab3amo;

import java.util.function.Function;

public class NewtonInterpolation {
    // Функція з варіанту 15: f(x) = e^{-(x + 1/x)}
    public static double f(double x) {
        return Math.exp(-(x + 1.0 / x));
    }

    // Побудова таблиці розділених різниць (трикутна)
    public static double[][] dividedDifferences(double[] x, double[] y) {
        int n = x.length;
        double[][] dd = new double[n][n];
        for (int i = 0; i < n; i++) dd[i][0] = y[i];
        for (int j = 1; j < n; j++) {
            for (int i = 0; i < n - j; i++) {
                dd[i][j] = (dd[i + 1][j - 1] - dd[i][j - 1]) / (x[i + j] - x[i]);
            }
        }
        return dd;
    }

    // Обчислення значення многочлена Ньютона степеня degree (0..n-1)
    public static double evaluateNewton(double x, double[] xNodes, double[][] dd, int degree) {
        double result = dd[0][0];
        double term = 1.0;
        for (int i = 1; i <= degree; i++) {
            term *= (x - xNodes[i - 1]);
            result += dd[0][i] * term;
        }
        return result;
    }

    // Обчислення послідовності наближень P0..P_{n-1} для заданого x
    public static double[] evaluateAllDegrees(double x, double[] xNodes, double[][] dd) {
        int n = xNodes.length;
        double[] poly = new double[n];
        double term = 1.0;
        poly[0] = dd[0][0];
        for (int i = 1; i < n; i++) {
            term *= (x - xNodes[i - 1]);
            poly[i] = poly[i - 1] + dd[0][i] * term;
        }
        return poly;
    }

    // Оцінка похибки: різниці Δ_k = P_k - P_{k-1} (для k>=1) та "розмитість" δ_k
    public static double[][] errorEstimates(double[] polyValues) {
        int n = polyValues.length;
        double[] delta = new double[n];      // delta[0] не використовується
        double[] fuzz = new double[n];       // fuzz[0], fuzz[1] не використовуються
        for (int k = 1; k < n; k++) {
            delta[k] = Math.abs(polyValues[k] - polyValues[k - 1]);
        }
        for (int k = 2; k < n; k++) {
            double deltaPrev = delta[k - 1];
            if (deltaPrev > 1e-15) {
                fuzz[k] = Math.abs(delta[k] - delta[k - 1]) / deltaPrev;
            } else {
                fuzz[k] = Double.NaN;
            }
        }
        return new double[][]{delta, fuzz};
    }

    // Генерація вузлів (рівномірних) на [a, b] з кількістю n
    public static double[] generateNodes(double a, double b, int n) {
        double[] nodes = new double[n];
        double h = (b - a) / (n - 1);
        for (int i = 0; i < n; i++) {
            nodes[i] = a + i * h;
        }
        return nodes;
    }

    // Значення функції на вузлах
    public static double[] generateValues(double[] nodes, Function<Double, Double> func) {
        double[] values = new double[nodes.length];
        for (int i = 0; i < nodes.length; i++) {
            values[i] = func.apply(nodes[i]);
        }
        return values;
    }
}
