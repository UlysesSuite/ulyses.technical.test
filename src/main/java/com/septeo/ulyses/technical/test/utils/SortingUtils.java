package com.septeo.ulyses.technical.test.utils;


import com.septeo.ulyses.technical.test.DTO.VehicleSalesInfo;

/**
 * Utility class for sorting and finding top elements
 * This class provides methods to find the top K vehicles with the highest sales count
 * and to sort an array of VehicleSalesInfo in descending order by sales count.
 * * It uses a quicksort algorithm for sorting and a min-heap for efficiently finding the top K elements.
 * * The methods are designed to handle cases where the number of vehicles is less than K,
 * * in which case it sorts all vehicles in descending order.
 * * The sorting is done in-place, and the methods are optimized for performance.
 * * This class is not intended to be instantiated and contains only static methods.
 * * Usage:
 * * <pre>
 *     SortingUtils.findTopKVehicles(vehiclesArray, k);
 *     SortingUtils.quickSortDescending(vehiclesArray, 0, vehiclesArray.length - 1);
 *
 *     * </pre>
 * * Note: This class assumes that the VehicleSalesInfo class has a count field representing the sales count.
 * * * The VehicleSalesInfo class should also have a constructor that accepts vehicleId, model, and brandName.
 * *     * The VehicleSalesInfo class should also have an incrementCount method to increase the sales count.
 */
public class SortingUtils {


    /**
     * Finds top K vehicles with highest sales count from the given array of VehicleSalesInfo.
     * If the array has fewer than K elements, it sorts all of them in descending order.
     *
     * @param vehicles Array of VehicleSalesInfo objects
     * @param k        The number of top vehicles to find
     * @return An array of the top K VehicleSalesInfo objects sorted in descending order by sales count
     */
    public static VehicleSalesInfo[] findTopKVehicles(VehicleSalesInfo[] vehicles, int k) {
        if (vehicles.length <= k) {
            // If we have fewer vehicles than k, just sort them all
            quickSortDescending(vehicles, 0, vehicles.length - 1);
            return vehicles;
        }

        // Use a min-heap of size k to track top k elements
        VehicleSalesInfo[] heap = new VehicleSalesInfo[k];
        int heapSize = 0;

        // Process each vehicle
        for (VehicleSalesInfo vehicle : vehicles) {
            if (heapSize < k) {
                // Heap not full, add element
                heap[heapSize] = vehicle;
                heapSize++;
                if (heapSize == k) {
                    // Build initial heap when we reach k elements
                    buildMinHeap(heap, k);
                }
            } else if (vehicle.count > heap[0].count) {
                // Current vehicle has more sales than minimum in heap
                heap[0] = vehicle;
                minHeapify(heap, 0, k);
            }
        }

        // Sort the final k elements in descending order
        quickSortDescending(heap, 0, heapSize - 1);

        return heap;
    }

    /**
     * Sorts array in descending order by count
     */
    public static void quickSortDescending(VehicleSalesInfo[] arr, int low, int high) {
        if (low < high) {
            int pivotIndex = partition(arr, low, high);
            quickSortDescending(arr, low, pivotIndex - 1);
            quickSortDescending(arr, pivotIndex + 1, high);
        }
    }

    /**
     * Partitions the array for quicksort
     * This method selects the last element as pivot and places it in the correct position
     * such that all elements greater than the pivot are on the left and all elements less than
     * or equal to the pivot are on the right.
     *
     * @param arr  The array to be partitioned
     * @param low  The starting index of the sub-array to be partitioned
     * @param high The ending index of the sub-array to be partitioned
     * @return The index of the pivot after partitioning
     */
    private static int partition(VehicleSalesInfo[] arr, int low, int high) {
        VehicleSalesInfo pivot = arr[high];
        int i = low - 1;

        for (int j = low; j < high; j++) {
            // Sort in descending order
            if (arr[j].count > pivot.count) {
                i++;
                swap(arr, i, j);
            }
        }

        swap(arr, i + 1, high);
        return i + 1;
    }

    /**
     * Swaps two elements in the array
     *
     * @param arr The array in which elements are to be swapped
     * @param i   The index of the first element
     * @param j   The index of the second element
     */
    private static void swap(VehicleSalesInfo[] arr, int i, int j) {
        VehicleSalesInfo temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    /**
     * Builds a min heap
     * This method transforms the given array into a min heap, where the smallest element is at the root.
     */
    private static void buildMinHeap(VehicleSalesInfo[] heap, int size) {
        for (int i = size / 2 - 1; i >= 0; i--) {
            minHeapify(heap, i, size);
        }
    }

    /**
     * Maintains min heap property
     * This method ensures that the subtree rooted at index i is a min heap.
     * It compares the element at index i with its children and swaps it with the smallest child if necessary,
     * then recursively applies the same logic to the affected subtree.
     *
     * @param heap The array representing the min heap
     * @param i    The index of the element to be heapified
     */
    private static void minHeapify(VehicleSalesInfo[] heap, int i, int size) {
        int smallest = i;
        int left = 2 * i + 1;
        int right = 2 * i + 2;

        if (left < size && heap[left].count < heap[smallest].count) {
            smallest = left;
        }

        if (right < size && heap[right].count < heap[smallest].count) {
            smallest = right;
        }

        if (smallest != i) {
            swap(heap, i, smallest);
            minHeapify(heap, smallest, size);
        }
    }
}