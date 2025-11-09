package p1.sort;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Optimizes the {@link HybridSort} by trying to find the k-value with the lowest number of read and write operations..
 */
public class HybridOptimizer {

    /**
     * Optimizes the {@link HybridSort} by trying to find the k-value with the lowest number of read and write operations.
     * The method will try all possible values for k starting from 0 and return the k-value with the lowest number of read and write operations.
     * It will stop once if found the first local minimum or reaches the maximum possible k-value for the size of the given array.
     *
     * @param hybridSort the {@link HybridSort} to optimize.
     * @param array the array to sort.
     * @return the k-value with the lowest number of read and write operations.
     * @param <T> the type of the elements to be sorted.
     */
    public static <T> int optimize(HybridSort<T> hybridSort, T[] array) {
        int bestK = 0;
        int k = 0;
        List<Integer> rwSums = new ArrayList<>();

        while (k < array.length) {
            ArraySortList<T> arrayList = new ArraySortList<>(array);

            hybridSort.setK(k);

            hybridSort.sort(arrayList);

            int read = arrayList.getReadCount();
            int write = arrayList.getWriteCount();
            int sum = read + write;

            rwSums.add(sum);

            if (k >= 2) {
                int prev = rwSums.get(k - 1);
                int before = rwSums.get(k - 2);
                int after = rwSums.get(k);

                if (prev < before && prev < after) {
                    return k - 1;
                }
            }

            k++;
        }

        int min = Integer.MAX_VALUE;
        int bestIndex = 0;

        for (int i = 0; i < rwSums.size(); i++) {
            if (rwSums.get(i) <= min) {
                min = rwSums.get(i);
                bestIndex = i;
            }
        }

        return bestIndex;
    }

}
