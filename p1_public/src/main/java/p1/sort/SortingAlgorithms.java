package p1.sort;

import p1.comparator.CountingComparator;
import p1.potion.Potion;

/**
 * Provides sorting algorithms using a {@link CountingComparator}.
 * Supported algorithms:
 * <ul>
 *     <li>Bubble-Sort - Simple comparison and swapping of adjacent elements.</li>
 *     <li>Weirdly-Sort - A magical algorithm involving pairwise swaps and backward traversal.</li>
 *     <li>Magic-Sort - Recursive Merge-Sort for efficient sorting.</li>
 * </ul>
 *
 * @param <Potion> the type of elements to sort
 */
public class SortingAlgorithms<Potion> {

    /**
     * The comparator used for comparing the sorted elements.
     */
    private final CountingComparator<Potion> comparator;

    public SortingAlgorithms(CountingComparator<Potion> comparator) {
        this.comparator = comparator;
    }

    /**
     * Sorts the given {@link SortList} using the bubbleSort algorithm
     *
     * @param potions the {@link SortList} to be sorted.
     *
     */
    public void bubbleSort(SortList<Potion> potions){
        int n = potions.getSize();

        for (int i = n - 1; i >= 1; i--) {
            for (int j = 1; j <= i; j++) {
                Potion previous = potions.get(j - 1);
                Potion current = potions.get(j);

                if (comparator.compare(previous, current) > 0) {
                    potions.set(j, previous);
                    potions.set(j - 1, current);
                }
            }
        }

    }

    /**
     * Sorts the given {@link SortList} using the algorithm from the magic book
     * <p>
     *     - Start at the beginning of the list.
     *     - Compare each pair of neighboring potions:
     *         -- If they are in the correct order, move one step to the right.
     *         -- If not, swap them and move one step to the left (or step to the right if at the beginning).
     *     - Repeat until the end of the list is reached and all potions are in order.
     * <p>
     * @param potions the {@link SortList} to be sorted
     */
    public void weirdlySort(SortList<Potion> potions){
        int n = potions.getSize();
        int pos = 0;

        while (pos < n) {
            if (pos == 0) {
                pos++;
            } else {
                Potion current = potions.get(pos);
                Potion previous = potions.get(pos - 1);

                if (comparator.compare(previous, current) > 0) {
                    potions.set(pos, previous);
                    potions.set(pos - 1, current);
                    pos--;
                } else {
                    pos++;
                }
            }
        }
    }

    /**
     * Sorts the given {@link SortList} using the magicSort algorithm.
     * It will only consider the elements between the given left and right indices (both inclusive).
     * Elements with indices less than left or greater than right will not be altered.
     * <p>
     *
     * @param potions the {@link SortList} to be sorted.
     * @param wand1 The leftmost index of the list to be sorted. (inclusive)
     * @param wand2 The rightmost index of the list to be sorted. (inclusive)
     */

    public void magicSort(SortList<Potion> potions, int wand1, int wand2){
        if(wand1 < wand2){
            int middle = (wand1 + wand2) /2;
            magicSort(potions, wand1, middle);
            magicSort(potions, middle + 1, wand2);
            magic(potions, wand1, middle, wand2);
        }
    }

    /**
     * Merges the two sorted sublists between the indices left and right (both inclusive) of the given {@link SortList}.
     * The middle index separates the two sublists and is the last index of the left sublist.
     *
     * <p>The left sublist ranges from left to middle (both inclusive) and the right sublist ranges from
     * middle + 1 to right (both inclusive). Bot sublists are sorted.
     *
     * <p>The algorithm uses a temporary {@link SortList} to store the merged elements. The results are copied back to
     * the original {@link SortList} at the same location. Elements with indices less than left or greater than right
     * will not be altered.
     *
     * <p>After merging the elements between left and right (both inclusive) will be sorted.
     *
     * @param potions the {@link SortList} to be sorted.
     * @param wand1 The leftmost index of the two sublists to be merged. (inclusive)
     * @param middle The index that separates the two sublists. It is the last index that belongs to the left sublist.
     * @param wand2 The rightmost index of the two sublists to be merged. (inclusive)
     */
    public void magic(SortList<Potion> potions, int wand1, int middle,  int wand2){
        int size = wand2 - wand1 + 1;
        SortList<Potion> tmp = new ArraySortList<>(size);

        int pl = wand1;
        int pr = middle + 1;

        for (int i = 0; i < size; i++) {

            if (pr > wand2 || (pl <= middle && comparator.compare(potions.get(pl), potions.get(pr)) <= 0)) {
                tmp.set(i, potions.get(pl));
                pl++;
            } else {
                tmp.set(i, potions.get(pr));
                pr++;
            }
        }
        for (int i = 0; i < size; i++) {
            potions.set(wand1 + i, tmp.get(i));
        }
    }




}
