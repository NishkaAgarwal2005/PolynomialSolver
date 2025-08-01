import org.json.JSONObject;
import java.math.RoundingMode;

import java.io.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

public class PolynomialSolver {

    static class Point {
        int x;
        BigInteger y;

        Point(int x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static BigInteger decodeBaseValue(String value, int base) {
        return new BigInteger(value, base);
    }

    public static BigDecimal lagrangeInterpolationAtZero(List<Point> points) {
        int k = points.size();
        BigDecimal result = BigDecimal.ZERO;

        for (int i = 0; i < k; i++) {
            BigDecimal term = new BigDecimal(points.get(i).y);
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    int xi = points.get(i).x;
                    int xj = points.get(j).x;
                    term = term.multiply(BigDecimal.valueOf(-xj));
                    //term = term.divide(BigDecimal.valueOf(xi - xj), 20, BigDecimal.ROUND_HALF_UP);
                    term = term.divide(BigDecimal.valueOf(xi - xj), 20, RoundingMode.HALF_UP);

                }
            }
            result = result.add(term);
        }

        //return result.setScale(0, BigDecimal.ROUND_HALF_UP);  // Rounded constant term
        return result.setScale(0, RoundingMode.HALF_UP);

    }

    public static void main(String[] args) {
        String filePath = "input.json";
        try {
            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            JSONObject obj = new JSONObject(content);

            int n = obj.getJSONObject("keys").getInt("n");
            int k = obj.getJSONObject("keys").getInt("k");

            List<Point> points = new ArrayList<>();

            for (int i = 1; i <= n && points.size() < k; i++) {
                String key = String.valueOf(i);
                if (obj.has(key)) {
                    JSONObject root = obj.getJSONObject(key);
                    int base = Integer.parseInt(root.getString("base"));
                    String value = root.getString("value");
                    BigInteger y = decodeBaseValue(value, base);
                    points.add(new Point(i, y));
                }
            }

            BigDecimal constant = lagrangeInterpolationAtZero(points);
            System.out.println("Constant term (P(0)) = " + constant.toPlainString());

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error processing input: " + e.getMessage());
        }
    }
}
