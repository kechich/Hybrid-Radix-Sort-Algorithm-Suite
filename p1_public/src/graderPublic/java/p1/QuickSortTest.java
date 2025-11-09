package p1;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junitpioneer.jupiter.json.JsonClasspathSource;
import org.junitpioneer.jupiter.json.Property;
import org.mockito.ArgumentCaptor;
import org.mockito.exceptions.base.MockitoAssertionError;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import p1.sort.ArraySortList;
import p1.sort.HybridSort;
import p1.sort.SortList;
import p1.transformers.MethodInterceptor;

import java.util.Comparator;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.*;

@SuppressWarnings("DuplicatedCode")
@TestForSubmission
public class QuickSortTest {

    private static final Comparator<Integer> COMPARATOR = Comparator.naturalOrder();
    private static HybridSort<Integer> hybridSort;

    @BeforeEach
    public void setup() {
        MethodInterceptor.reset();
        hybridSort = spy(new HybridSort<>(5, COMPARATOR));
    }

    @AfterEach
    public void checkIllegalMethods() {
        IllegalMethodsCheck.checkMethods();
    }

    @ParameterizedTest
    @JsonClasspathSource(value = "H2b_QuickSortTests.json", data = "insertionSortCallTest")
    public void testInsertionSortCall(@Property("values") List<Integer> values,
                                      @Property("left") Integer left,
                                      @Property("right") Integer right,
                                      @Property("k") Integer k,
                                      @Property("calls") Boolean calls) {

        Context context = contextBuilder()
                .subject("HybridSort#quickSort()")
                .add("values", values)
                .add("left", left)
                .add("right", right)
                .add("k", k)
                .build();

        hybridSort.setK(k);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<SortList<Integer>> sortListCaptor = ArgumentCaptor.forClass(SortList.class);
        ArgumentCaptor<Integer> leftCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> rightCaptor = ArgumentCaptor.forClass(Integer.class);

        doNothing().when(hybridSort).reversedInsertionSort(sortListCaptor.capture(), leftCaptor.capture(), rightCaptor.capture());
        // Instead of doNothing(), use doReturn for the partition method
        doReturn(0).when(hybridSort).partition(any(), anyInt(), anyInt());
        doCallRealMethod().doNothing().when(hybridSort).quickSort(any(), anyInt(), anyInt());

        SortList<Integer> sortList = new ArraySortList<>(values);

        hybridSort.quickSort(sortList, left, right);

        if (calls) {
            checkVerify(() -> verify(hybridSort, never()).partition(any(), anyInt(), anyInt()), context,
                    "partition() was called when it should not have been.");

            checkVerify(() -> verify(hybridSort, times(1)).quickSort(any(), anyInt(), anyInt()), context,
                    "quickSort() was called more than once when it should have been called exactly once.");

            checkVerify(() -> verify(hybridSort, times(1)).reversedInsertionSort(any(), anyInt(), anyInt()), context,
                    "reversedInsertionSort() was not called exactly once when it should have been.");

            assertSame(sortList, sortListCaptor.getValue(), context, result -> "reversedInsertionSort() was called with the wrong SortList.");
            assertEquals(left, leftCaptor.getValue(), context, result -> "reversedInsertionSort() was called with the wrong left index.");
            assertEquals(right, rightCaptor.getValue(), context, result -> "reversedInsertionSort() was called with the wrong right index.");
        } else {
            checkVerify(() -> verify(hybridSort, never()).reversedInsertionSort(any(), anyInt(), anyInt()), context,
                    "reversedInsertionSort() was called when it should not have been.");
        }
    }

    @ParameterizedTest
    @JsonClasspathSource(value = "H2b_QuickSortTests.json", data = "quickSortTest")
    public void testQuickSortRecursion(@Property("values") List<Integer> values,
                                       @Property("left") Integer left,
                                       @Property("right") Integer right,
                                       @Property("k") Integer k,
                                       @Property("calls") Boolean calls,
                                       @Property("pivot") Integer pivot) {

        Context context = contextBuilder()
                .subject("HybridSort#quickSort()")
                .add("values", values)
                .add("left", left)
                .add("right", right)
                .add("k", k)
                .add("pivot", pivot)
                .build();

        hybridSort.setK(k);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<SortList<Integer>> quickSortListCaptor = ArgumentCaptor.forClass(SortList.class);
        ArgumentCaptor<Integer> quickSortLeftCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> quickSortRightCaptor = ArgumentCaptor.forClass(Integer.class);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<SortList<Integer>> partitionListCaptor = ArgumentCaptor.forClass(SortList.class);
        ArgumentCaptor<Integer> partitionLeftCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> partitionRightCaptor = ArgumentCaptor.forClass(Integer.class);

        // For mocking partition to return the specified pivot
        doReturn(pivot).when(hybridSort).partition(partitionListCaptor.capture(), partitionLeftCaptor.capture(), partitionRightCaptor.capture());

        doNothing().when(hybridSort).reversedInsertionSort(any(), anyInt(), anyInt());
        doCallRealMethod().doNothing().when(hybridSort).quickSort(quickSortListCaptor.capture(), quickSortLeftCaptor.capture(), quickSortRightCaptor.capture());

        SortList<Integer> sortList = new ArraySortList<>(values);

        hybridSort.quickSort(sortList, left, right);

        if (calls) {
            checkVerify(() -> verify(hybridSort, never()).reversedInsertionSort(any(), anyInt(), anyInt()), context,
                    "reversedInsertionSort() was called when it should not have been.");
            checkVerify(() -> verify(hybridSort, times(1)).partition(any(), anyInt(), anyInt()), context,
                    "partition() was not called exactly once when it should have been.");
            checkVerify(() -> verify(hybridSort, times(3)).quickSort(any(), anyInt(), anyInt()), context,
                    "quickSort() was not called exactly twice recursively when it should have been.");

            assertSame(sortList, partitionListCaptor.getValue(), context, result -> "partition() was called with the wrong SortList.");
            assertEquals(left, partitionLeftCaptor.getValue(), context, result -> "partition() was called with the wrong left index.");
            assertEquals(right, partitionRightCaptor.getValue(), context, result -> "partition() was called with the wrong right index.");

            assertSame(sortList, quickSortListCaptor.getAllValues().get(1), context, result -> "quickSort() was called with the wrong SortList at the first recursive call.");
            assertSame(sortList, quickSortListCaptor.getAllValues().get(2), context, result -> "quickSort() was called with the wrong SortList at the second recursive call.");

            // Check for calls to quickSort with the correct parameters for subranges
            boolean leftFirst = quickSortLeftCaptor.getAllValues().get(1).equals(left);

            if (leftFirst) {
                assertEquals(left, quickSortLeftCaptor.getAllValues().get(1), context, result -> "quickSort() was called with the wrong left index at the first recursive call.");
                assertEquals(pivot, quickSortRightCaptor.getAllValues().get(1), context, result -> "quickSort() was called with the wrong right index at the first recursive call.");

                assertEquals(pivot + 1, quickSortLeftCaptor.getAllValues().get(2), context, result -> "quickSort() was called with the wrong left index at the second recursive call.");
                assertEquals(right, quickSortRightCaptor.getAllValues().get(2), context, result -> "quickSort() was called with the wrong right index at the second recursive call.");
            } else {
                assertEquals(pivot + 1, quickSortLeftCaptor.getAllValues().get(1), context, result -> "quickSort() was called with the wrong left index at the first recursive call.");
                assertEquals(right, quickSortRightCaptor.getAllValues().get(1), context, result -> "quickSort() was called with the wrong right index at the first recursive call.");

                assertEquals(left, quickSortLeftCaptor.getAllValues().get(2), context, result -> "quickSort() was called with the wrong left index at the second recursive call.");
                assertEquals(pivot, quickSortRightCaptor.getAllValues().get(2), context, result -> "quickSort() was called with the wrong right index at the second recursive call.");
            }
        } else {
            checkVerify(() -> verify(hybridSort, never()).partition(any(), anyInt(), anyInt()), context, "partition() was called when it should not have been.");
            checkVerify(() -> verify(hybridSort, times(1)).quickSort(any(), anyInt(), anyInt()), context, "quickSort() was called more than once when it should have been called exactly once.");
        }
    }

    @ParameterizedTest
    @JsonClasspathSource(value = "H2b_QuickSortTests.json", data = "alreadyPartitionedTest")
    public void testAlreadyPartitioned(@Property("values") List<Integer> values,
                                       @Property("left") Integer left,
                                       @Property("right") Integer right) {

        checkPartitioning(values, left, right, left, values);
    }

    private void checkPartitioning(List<Integer> values, int left, int right, int expectedPartitioner, List<Integer> expected) {

        SortList<Integer> sortList = new ArraySortList<>(values);

        assertCallEquals(expectedPartitioner, () -> hybridSort.partition(sortList, left, right), contextBuilder()
                .subject("HybridSort#partition()")
                .add("values", values)
                .add("left", left)
                .add("right", right)
                .add("expected", expected)
                .build(), result -> "partition() returned the wrong value.");

        Context context = contextBuilder()
                .subject("HybridSort#partition()")
                .add("values", values)
                .add("left", left)
                .add("right", right)
                .add("expected", expected)
                .add("actual", sortList)
                .build();

        for (int i = 0; i < values.size(); i++) {
            int finalI = i;
            assertEquals(expected.get(i), sortList.get(i), context, result -> "sortList contains wrong value at index %d.".formatted(finalI));
        }
    }



    private void checkVerify(Runnable verifier, Context context, String msg) {
        try {
            verifier.run();
        } catch (MockitoAssertionError e) {
            fail(context, result -> msg + " Original error message:\n" + e.getMessage());
        } catch (Exception e) {
            fail(context, result -> "Unexpected Exception:\n" + e.getMessage());
        }
    }
}