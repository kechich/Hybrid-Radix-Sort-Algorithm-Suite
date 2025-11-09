package p1;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junitpioneer.jupiter.json.JsonClasspathSource;
import org.junitpioneer.jupiter.json.Property;
import org.mockito.ArgumentCaptor;
import org.sourcegrade.jagr.api.rubric.TestForSubmission;
import org.tudalgo.algoutils.tutor.general.assertions.Context;
import p1.sort.ArraySortList;
import p1.sort.SortList;
import p1.sort.radix.Bucket;
import p1.sort.radix.IntegerIndexExtractor;
import p1.sort.radix.RadixSort;
import p1.transformers.MethodInterceptor;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.times;
import static org.tudalgo.algoutils.tutor.general.assertions.Assertions2.*;

@SuppressWarnings("DuplicatedCode")
@TestForSubmission
public class RadixSortTest {
    @BeforeEach
    public void setup() {
        MethodInterceptor.reset();
    }

    @AfterEach
    public void checkIllegalMethods() {
        IllegalMethodsCheck.checkMethods();
    }

    @Test
    public void checkIllegalMethodsUntested() {
        MethodInterceptor.reset();
        RadixSort<Integer> radixSort = spy(new RadixSort<>(1, new IntegerIndexExtractor(1)));
        radixSort.sort(new ArraySortList<>(List.of(5, 4, 3, 2, 1)));
        IllegalMethodsCheck.checkMethods();
    }

    @ParameterizedTest
    @JsonClasspathSource(value = "H3a_RadixSortTests.json", data = "multipleItemsTest")
    public void testOneBucketSort(@Property("values") List<Integer> values, @Property("expected") List<Integer> expected, @Property("position") List<Integer> position) {
        testSorting(values, expected, position, 1);
    }

    @ParameterizedTest
    @JsonClasspathSource(value = "H3a_RadixSortTests.json", data = "putBucketTest")
    public void testPutBucketCallSingle(@Property("values") List<Integer> values, @Property("position") List<Integer> position, @Property("expected") List<Integer> expected) {
        RadixSort<Integer> radixSort = spy(new RadixSort<>(10, new IntegerIndexExtractor(10)));
        radixSort.setMaxInputLength(1);

        SortList<Integer> sortList = new ArraySortList<>(values);
        Context context = contextBuilder()
            .subject("RadixSort#putBucket()")
            .add("values", values)
            .add("actual", sortList)
            .add("expected", expected)
            .build();
        call(() -> radixSort.sort(sortList), contextBuilder()
                .subject("RadixSort#sort()")
                .add("values", values)
                .build(),
            result -> "sort() should not throw an exception.");

        ArgumentCaptor<Integer> valueCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> positionCaptor = ArgumentCaptor.forClass(Integer.class);
        doNothing().when(radixSort).putBucket(valueCaptor.capture(), positionCaptor.capture());
        doCallRealMethod().doNothing().when(radixSort).sort(any());

        radixSort.sort(sortList);

        List<Integer> capturedValues = valueCaptor.getAllValues();
        List<Integer> capturedPositions = positionCaptor.getAllValues();
        for (int i = 0; i < values.toArray().length; i++) {
            int finalI = i;
            assertEquals(expected.get(i), capturedValues.get(i), context, result -> "putBucket() was called with the wrong value at index %d.".formatted(finalI));
            assertEquals(position.get(i), capturedPositions.get(i), context, result -> "putBucket() was called with the wrong position value at index %d.".formatted(finalI));
        }
    }

    @ParameterizedTest()
    @JsonClasspathSource(value = "H3a_RadixSortTests.json", data = "putBucketCallTest")
    public void testPutBucketCall(@Property("values") List<Integer> values, @Property("maxInputLength") Integer maxInputLength) {
        testPutBucketCall(values, maxInputLength, 10);
    }

    private void testPutBucketCall(List<Integer> values, int maxInputLength, int radix) {
        Context context = contextBuilder()
                .subject("RadixSort#sort()")
                .add("values", values)
                .add("maxInputLength", maxInputLength)
                .build();

        RadixSort<Integer> radixSort = spy(new RadixSort<>(radix, new IntegerIndexExtractor(radix)));
        radixSort.setMaxInputLength(maxInputLength);

        ArgumentCaptor<Integer> valueCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> positionCaptor = ArgumentCaptor.forClass(Integer.class);
        doNothing().when(radixSort).putBucket(valueCaptor.capture(), positionCaptor.capture());
        doCallRealMethod().doNothing().when(radixSort).sort(any());

        SortList<Integer> sortList = new ArraySortList<>(values);
        call(() -> radixSort.sort(sortList), context, result -> "sort() should not throw an exception.");

        List<Integer> capturedValues = valueCaptor.getAllValues();
        List<Integer> capturedPositions = positionCaptor.getAllValues();

        int expectedCalls = values.size() * maxInputLength;

        if (capturedValues.size() != expectedCalls) {
            fail(contextBuilder()
                    .subject("RadixSort#sort()")
                    .add("values", values)
                    .add("maxInputLength", maxInputLength)
                    .add("expected calls", expectedCalls)
                    .add("actual calls", capturedValues.size())
                    .build(), result -> "putBucket() was not called the expected amount of times.");
        }

        for (int i = 0; i < values.toArray().length; i++) {
            int finalI = i;
            assertEquals(values.get(i), capturedValues.get(i), context,
                    result -> "putBucket() was called with the wrong value at the %d-th call.".formatted(finalI + 1));
            assertEquals(i / values.size(), capturedPositions.get(i), context,
                    result -> "putBucket() was called with the wrong position at the %d-th call.".formatted(finalI + 1));
        }
    }

    @ParameterizedTest
    @JsonClasspathSource(value = "H3a_RadixSortTests.json", data = "putBucketTest1")
    public void testPutBucket(@Property("value") Integer value, @Property("position") Integer position) throws ReflectiveOperationException {

        int radix = 10;

        IntegerIndexExtractor extractor = spy(new IntegerIndexExtractor(radix));
        RadixSort<Integer> radixSort = spy(new RadixSort<>(radix, extractor));
        radixSort.setMaxInputLength(1);

        int index = new IntegerIndexExtractor(radix).extractIndex(value, position);

        Context context = contextBuilder()
                .subject("RadixSort#putBucket()")
                .add("value", value)
                .add("position", position)
                .add("index", index)
                .build();

        call(() -> radixSort.putBucket(value, position), context, TR -> "putBucket() should not throw an exception.");

        checkVerify(() -> verify(extractor, times(1)).extractIndex(value, position), context,
                "extractIndex was not called with the expected values.");

        Bucket<Integer>[] buckets = getBuckets(radixSort);

        for (int i = 0; i < radix; i++) {
            int finalI = i;

            if (i == index) {
                assertEquals(1, buckets[i].size(), context, result -> "Bucket at position %d should contain exactly one element.".formatted(finalI));
                assertEquals(value, buckets[i].remove(), context, result -> "Bucket at position %d should contain the value %d.".formatted(finalI, value));
            } else {
                assertEquals(0, buckets[i].size(), context, result -> "Bucket at position %d should be empty.".formatted(finalI));
            }

        }
    }

    private void checkVerify(Runnable verifier, Context context, String msg) {
        try {
            verifier.run();
        } catch (AssertionError e) {
            fail(context, result -> msg + " Original error message:\n" + e.getMessage());
        } catch (Exception e) {
            fail(context, result -> "Unexpected Exception:\n" + e.getMessage());
        }
    }

    private <T> Bucket<T>[] getBuckets(RadixSort<T> radixSort) throws ReflectiveOperationException {
        Field field = RadixSort.class.getDeclaredField("buckets");
        field.setAccessible(true);
        return (Bucket<T>[]) field.get(radixSort);
    }

    private void testSorting(List<Integer> values, List<Integer> expected, List<Integer> position, Integer maxInputLength) {
        RadixSort<Integer> radixSort = new RadixSort<>(1000, new IntegerIndexExtractor(1000));
        radixSort.setMaxInputLength(maxInputLength);
        SortList<Integer> sortList = new ArraySortList<>(values);

        Context context = contextBuilder()
            .subject("RadixSort#sort()")
            .add("values", values)
            .add("actual", sortList)
            .add("expected", expected)
            .build();

        call(() -> radixSort.sort(sortList), contextBuilder()
                .subject("RadixSort#sort()")
                .add("values", values)
                .build(),
            result -> "sort() should not throw an exception.");


        assertTrue(isSorted(sortList, expected), context,
            result -> "The sortList should be sorted after calling sort().");
    }

    private boolean isSorted(SortList<Integer> sortList, List<Integer> expected) {
        for (int i = 0; i < expected.size(); i++) {
            if (!Objects.equals(sortList.get(i), expected.get(i))) {
                return false;
            }
        }

        return true;
    }
}


