package com.septeo.ulyses.technical.test.util;

import com.septeo.ulyses.technical.test.dto.VehicleSalesCount;

import java.util.*;

public class TopKSelector {

    private TopKSelector() {
        // utility
    }

    public static List<VehicleSalesCount> selectTopK(Iterable<VehicleSalesCount> items, int k) {
        if (k <= 0 || items == null) {
            return new ArrayList<>();
        }

        PriorityQueue<VehicleSalesCount> minHeap =
                new PriorityQueue<>(k, Comparator.comparing(VehicleSalesCount::getSalesCount));

        for (VehicleSalesCount item : items) {
            if (item == null) {
                continue;
            }
            if (minHeap.size() < k) {
                minHeap.offer(item);
            } else if (item.getSalesCount() > minHeap.peek().getSalesCount()) {
                minHeap.poll();
                minHeap.offer(item);
            }
        }

        int n = minHeap.size();
        VehicleSalesCount[] buffer = new VehicleSalesCount[n];
        for (int i = n - 1; i >= 0; i--) {
            buffer[i] = minHeap.poll();
        }

        List<VehicleSalesCount> result = new ArrayList<>(n);
        result.addAll(Arrays.asList(buffer));
        return result;
    }
}
