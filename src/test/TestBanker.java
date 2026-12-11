package test;

import banker.*;
import java.util.*;

public class TestBanker {
    static int failures = 0;

    public static void main(String[] args) {
        String need = "[[7, 4, 3], [1, 2, 2], [6, 0, 0], [0, 1, 1], [4, 3, 1]]";
        checkSafe("1 (safe state)", textbook(), need, "P1 P3 P4 P0 P2");
        checkSafe("2 (unsafe state)", unsafeCase(), need, "UNSAFE");

        checkRequest("3 (granted)", textbook(), 1, new int[]{1, 0, 2}, "GRANTED", "[2, 3, 0]");
        checkRequest("4 (exceeds need)", textbook(), 1, new int[]{2, 0, 0}, "ERROR: exceeds need", "[3, 3, 2]");

        Banker b = textbook();
        b.request(1, new int[]{1, 0, 2});
        checkRequest("5 (exceeds available)", b, 4, new int[]{3, 3, 0}, "WAIT: not available", "[2, 3, 0]");

        b = textbook();
        b.request(1, new int[]{1, 0, 2});
        checkRequest("6 (unsafe, rolled back)", b, 0, new int[]{0, 2, 0}, "DENIED: unsafe", "[2, 3, 0]");

        System.out.println(failures == 0 ? "ALL TESTS PASSED" : failures + " TEST(S) FAILED");
    }

    static void checkSafe(String name, Banker banker, String expectedNeed, String expectedSeq) {
        boolean ok = true;

        String needGot = Arrays.deepToString(banker.getNeed());
        if (!needGot.equals(expectedNeed)) {
            ok = false;
            System.out.println("   Need expected: " + expectedNeed);
            System.out.println("   Need got:      " + needGot);
        }

        String seq = sequence(banker);
        if (!seq.equals(expectedSeq)) {
            ok = false;
            System.out.println("   Sequence expected: " + expectedSeq);
            System.out.println("   Sequence got:      " + seq);
        }

        System.out.println((ok ? "PASS " : "FAIL ") + "Banker " + name);
        if (!ok) failures++;
    }

    static void checkRequest(String name, Banker banker, int p, int[] req,
                             String expectedResult, String expectedAvailable) {
        String before = snapshot(banker);
        String result = banker.request(p, req);
        boolean ok = true;

        if (!result.equals(expectedResult)) {
            ok = false;
            System.out.println("   Result expected: " + expectedResult);
            System.out.println("   Result got:      " + result);
        }

        String availableGot = Arrays.toString(banker.getAvailable());
        if (!availableGot.equals(expectedAvailable)) {
            ok = false;
            System.out.println("   Available expected: " + expectedAvailable);
            System.out.println("   Available got:      " + availableGot);
        }

        if (result.equals("GRANTED") && banker.safeSequence() == null) {
            ok = false;
            System.out.println("   Request was granted but the state is unsafe!");
        }
        if (!result.equals("GRANTED") && !snapshot(banker).equals(before)) {
            ok = false;
            System.out.println("   State was changed even though the request was not granted!");
        }

        System.out.println((ok ? "PASS " : "FAIL ") + "Banker " + name);
        if (!ok) failures++;
    }

    static String sequence(Banker banker) {
        List<Integer> seq = banker.safeSequence();
        if (seq == null) return "UNSAFE";
        StringBuilder sb = new StringBuilder();
        for (int i : seq) {
            if (sb.length() > 0) sb.append(' ');
            sb.append("P").append(i);
        }
        return sb.toString();
    }

    static String snapshot(Banker banker) {
        return Arrays.deepToString(banker.getAllocation()) + Arrays.deepToString(banker.getNeed())
                + Arrays.toString(banker.getAvailable());
    }

    static Banker textbook() {
        int[][] allocation = {{0, 1, 0}, {2, 0, 0}, {3, 0, 2}, {2, 1, 1}, {0, 0, 2}};
        int[][] max = {{7, 5, 3}, {3, 2, 2}, {9, 0, 2}, {2, 2, 2}, {4, 3, 3}};
        return new Banker(allocation, max, new int[]{3, 3, 2});
    }
    static Banker unsafeCase() {
        int[][] allocation = {{0, 1, 0}, {2, 0, 0}, {3, 0, 2}, {2, 1, 1}, {0, 0, 2}};
        int[][] max = {{7, 5, 3}, {3, 2, 2}, {9, 0, 2}, {2, 2, 2}, {4, 3, 3}};
        return new Banker(allocation, max, new int[]{0, 1, 1});
    }
}
