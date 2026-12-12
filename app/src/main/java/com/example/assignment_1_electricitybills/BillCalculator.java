package com.example.assignment_1_electricitybills;

public class BillCalculator {

    public static class Result {
        public final double totalCharges;
        public final double finalCost;

        public Result(double totalCharges, double finalCost) {
            this.totalCharges = totalCharges;
            this.finalCost = finalCost;
        }
    }

    public static Result calculate(double units, double rebatePercent) {
        double remaining = units;
        double totalRm = 0.0;

        // Block 1: 1 - 200 kWh @ 21.8 sen (RM 0.218/kWh)
        if (remaining > 0) {
            double block1 = Math.min(remaining, 200.0);
            totalRm += block1 * 0.218;
            remaining -= block1;
        }

        // Block 2: 201 - 300 kWh (next 100 kWh) @ 33.4 sen (RM 0.334/kWh)
        if (remaining > 0) {
            double block2 = Math.min(remaining, 100.0);
            totalRm += block2 * 0.334;
            remaining -= block2;
        }

        // Block 3: 301 - 600 kWh (next 300 kWh) @ 51.6 sen (RM 0.516/kWh)
        if (remaining > 0) {
            double block3 = Math.min(remaining, 300.0);
            totalRm += block3 * 0.516;
            remaining -= block3;
        }

        // Block 4: 601 - 1000 kWh (next 400 kWh) @ 54.6 sen (RM 0.546/kWh)
        if (remaining > 0) {
            double block4 = Math.min(remaining, 400.0);
            totalRm += block4 * 0.546;
        }

        // Final cost = Total charges - (Total charges * rebate %)
        double finalCost = totalRm - (totalRm * (rebatePercent / 100.0));
        return new Result(totalRm, finalCost);
    }
}