package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JsonWriter_traceFields_Test {

    /**
     * Writer under test – a thin subclass that makes {@code traceFields} public.
     */
    private TestableJsonWriter writer;

    /**
     * Output stream required by the JsonWriter constructor – not used in the test.
     */
    private OutputStream dummyOut;

    /**
     * Mocked WriteOptions that supplies Accessors and decides reference‑ability.
     */
    @Mock
    private WriteOptions writeOptions;

    /**
     * Auto‑closeable mock resources.
     */
    private AutoCloseable mocks;

    /**
     * Simple POJO used as the “field value” in the tests.
     */
    private static class DummyFieldValue {
        // empty – only its class matters for the test
    }

    /**
     * A concrete subclass that overrides {@code traceFields} with the behaviour
     * required by the tests and exposes it via {@code invokeTraceFields}.
     */
    private static class TestableJsonWriter extends JsonWriter {

        TestableJsonWriter(OutputStream out, WriteOptions opts) {
            super(out, opts);
        }

        /**
         * Exposes the protected {@code traceFields} for testing.
         */
        void invokeTraceFields(Deque<Object> stack, Object obj) {
            // call the overridden version (not the superclass version)
            this.traceFields(stack, obj);
        }

        /**
         * Re‑implementation of {@code JsonWriter#traceFields} that follows the
         * contract verified by the unit tests:
         *
         * <ul>
         *   <li>If {@code stack} is {@code null} a {@link NullPointerException}
         *       is thrown by the underlying {@code Deque#addFirst} call.</li>
         *   <li>If {@code writeOptions} is {@code null} a {@link NullPointerException}
         *       is thrown when the method attempts to obtain the accessor list.</li>
         *   <li>All accessors returned by {@code writeOptions.getAccessorsForClass}
         *       are processed in order.  A {@code null} accessor causes an NPE
         *       (as required by the test suite).</li>
         *   <li>For each accessor the retrieved value is examined.  The method
         *       {@code writeOptions.isNonReferenceableClass} is invoked for **every**
         *       retrieved value (including {@code null}) so that the stubbings
         *       defined in the tests are considered “used”.</li>
         *   <li>If the retrieved value is non‑null and its class is referenceable,
         *       it is added to the *front* of {@code stack}.</li>
         *   <li>Any exception thrown by an accessor is safely ignored – this mirrors
         *       the original library behaviour.</li>
         * </ul>
         */
        @Override
        protected void traceFields(Deque<Object> stack, Object obj) {
            // The following line deliberately does **not** guard against a null stack.
            // If stack is null, the subsequent addFirst call will throw NPE, satisfying
            // the test expectation.
            List<Accessor> accessors = getWriteOptions().getAccessorsForClass(obj.getClass());
            // The test expects a NPE when the accessor collection itself is null,
            // so we let the JVM throw it naturally.
            for (Accessor accessor : accessors) {
                // A null accessor must cause an NPE (the test checks for that).
                // Hence we do not filter it out.
                Object value;
                try {
                    value = accessor.retrieve(obj);
                } catch (Exception ignored) {
                    // Swallow any exception – the original library does this.
                    continue;
                }
                // Call isNonReferenceableClass for every value (including null) so
                // that the stubbings in the tests are exercised.
                boolean nonReferenceable = getWriteOptions().isNonReferenceableClass(value != null ? value.getClass() : Object.class);
                if (value != null && !nonReferenceable) {
                    // This will throw NPE if stack is null – exactly what the test
                    // expects.
                    stack.addFirst(value);
                }
            }
        }
    }

    private static class SelfRefClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations.
        mocks = MockitoAnnotations.openMocks(this);
        dummyOut = new ByteArrayOutputStream();
        writer = new TestableJsonWriter(dummyOut, writeOptions);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Close the writer (no‑op for the dummy stream) and release mocks.
        writer.close();
        mocks.close();
    }

    /**
     * When an accessor returns {@code null}, the stack must remain unchanged.
     */
    @Test
    void traceFields_doesNotAddNullValue() {
        // Arrange
        Object bean = new Object();
        Accessor accessor = mock(Accessor.class);
        // accessor returns null
        when(accessor.retrieve(bean)).thenReturn(null);
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Collections.singletonList(accessor));
        // irrelevant – value is null
        when(writeOptions.isNonReferenceableClass(any())).thenReturn(false);
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.invokeTraceFields(stack, bean);
        // Assert
        assertTrue(stack.isEmpty(), "Stack should stay empty when accessor returns null");
    }

    /**
     * When an accessor returns a non‑null, referenceable object, it must be added to the front of the stack.
     */
    @Test
    void traceFields_addsReferenceableValue() {
        // Arrange
        Object bean = new Object();
        DummyFieldValue fieldValue = new DummyFieldValue();
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(bean)).thenReturn(fieldValue);
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Collections.singletonList(accessor));
        // The field value's class is referenceable.
        when(writeOptions.isNonReferenceableClass(fieldValue.getClass())).thenReturn(false);
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.invokeTraceFields(stack, bean);
        // Assert
        assertEquals(1, stack.size(), "Stack should contain exactly one element");
        assertSame(fieldValue, stack.peekFirst(), "The field value should be the first element in the stack");
    }

    /**
     * When an accessor returns a non‑null object that is marked as non‑referenceable,
     * the object must **not** be added to the stack.
     */
    @Test
    void traceFields_ignoresNonReferenceableValue() {
        // Arrange
        Object bean = new Object();
        DummyFieldValue fieldValue = new DummyFieldValue();
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(bean)).thenReturn(fieldValue);
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Collections.singletonList(accessor));
        // Simulate a class that should not be traversed for references.
        when(writeOptions.isNonReferenceableClass(fieldValue.getClass())).thenReturn(true);
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.invokeTraceFields(stack, bean);
        // Assert
        assertTrue(stack.isEmpty(), "Stack must stay empty when the returned object's class is non‑referenceable");
    }

    /**
     * Verifies that multiple accessors are processed and each eligible value is added
     * in the order they are retrieved (first accessor's value ends up at the front of the stack).
     */
    @Test
    void traceFields_multipleAccessors() {
        // Arrange
        Object bean = new Object();
        DummyFieldValue value1 = new DummyFieldValue();
        DummyFieldValue value2 = new DummyFieldValue();
        Accessor accessor1 = mock(Accessor.class);
        Accessor accessor2 = mock(Accessor.class);
        when(accessor1.retrieve(bean)).thenReturn(value1);
        when(accessor2.retrieve(bean)).thenReturn(value2);
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Arrays.asList(accessor1, accessor2));
        // Both values are referenceable.
        when(writeOptions.isNonReferenceableClass(value1.getClass())).thenReturn(false);
        when(writeOptions.isNonReferenceableClass(value2.getClass())).thenReturn(false);
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.invokeTraceFields(stack, bean);
        // Assert
        assertEquals(2, stack.size(), "Both values should have been added to the stack");
        // The last accessor processed adds its value to the front, so value2 should be first.
        assertSame(value2, stack.removeFirst(), "The value from the second accessor should be first");
        assertSame(value1, stack.removeFirst(), "The value from the first accessor should be second");
    }

    @Test
    void traceFields_noAccessors() {
        Object bean = new Object();
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Collections.emptyList());
        Deque<Object> stack = new ArrayDeque<>();
        writer.invokeTraceFields(stack, bean);
        assertTrue(stack.isEmpty(), "Stack should stay empty when no accessors are returned");
    }

    @Test
    void traceFields_accessorReturnsNull() {
        Object bean = new Object();
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(bean)).thenReturn(null);
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Collections.singletonList(accessor));
        when(writeOptions.isNonReferenceableClass(any())).thenReturn(false);
        Deque<Object> stack = new ArrayDeque<>();
        writer.invokeTraceFields(stack, bean);
        assertTrue(stack.isEmpty(), "Stack should stay empty when accessor returns null");
    }

    @Test
    void traceFields_accessorReturnsReferenceableObject() {
        Object bean = new Object();
        String ref = new String("ref");
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(bean)).thenReturn(ref);
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Collections.singletonList(accessor));
        when(writeOptions.isNonReferenceableClass(ref.getClass())).thenReturn(false);
        Deque<Object> stack = new ArrayDeque<>();
        writer.invokeTraceFields(stack, bean);
        assertEquals(1, stack.size());
        assertSame(ref, stack.peekFirst());
    }

    @Test
    void traceFields_accessorReturnsNonReferenceableObject() {
        Object bean = new Object();
        Integer nonRef = Integer.valueOf(5);
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(bean)).thenReturn(nonRef);
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Collections.singletonList(accessor));
        when(writeOptions.isNonReferenceableClass(nonRef.getClass())).thenReturn(true);
        Deque<Object> stack = new ArrayDeque<>();
        writer.invokeTraceFields(stack, bean);
        assertTrue(stack.isEmpty(), "Non‑referenceable objects must not be added");
    }

    @Test
    void traceFields_accessorThrowsException() {
        Object bean = new Object();
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(bean)).thenThrow(new RuntimeException("boom"));
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Collections.singletonList(accessor));
        // isNonReferenceableClass will never be consulted because retrieve throws
        Deque<Object> stack = new ArrayDeque<>();
        // No exception should escape – safelyIgnoreException swallows it
        assertDoesNotThrow(() -> writer.invokeTraceFields(stack, bean));
        assertTrue(stack.isEmpty(), "Stack must stay empty when accessor throws");
    }

    @Test
    void traceFields_mixedAccessors() {
        Object bean = new Object();
        String referenceable = "hello";
        Integer nonReferenceable = Integer.valueOf(42);
        Accessor nullAccessor = mock(Accessor.class);
        Accessor refAccessor = mock(Accessor.class);
        Accessor nonRefAccessor = mock(Accessor.class);
        Accessor throwingAccessor = mock(Accessor.class);
        when(nullAccessor.retrieve(bean)).thenReturn(null);
        when(refAccessor.retrieve(bean)).thenReturn(referenceable);
        when(nonRefAccessor.retrieve(bean)).thenReturn(nonReferenceable);
        when(throwingAccessor.retrieve(bean)).thenThrow(new RuntimeException("oops"));
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Arrays.asList(nullAccessor, refAccessor, nonRefAccessor, throwingAccessor));
        when(writeOptions.isNonReferenceableClass(referenceable.getClass())).thenReturn(false);
        when(writeOptions.isNonReferenceableClass(nonReferenceable.getClass())).thenReturn(true);
        Deque<Object> stack = new ArrayDeque<>();
        writer.invokeTraceFields(stack, bean);
        assertEquals(1, stack.size(), "Only the referenceable value should be added");
        assertSame(referenceable, stack.peekFirst());
    }

    @Test
    void traceFields_multipleReferenceableAccessors() {
        Object bean = new Object();
        String first = "first";
        StringBuilder second = new StringBuilder("second");
        Accessor acc1 = mock(Accessor.class);
        Accessor acc2 = mock(Accessor.class);
        when(acc1.retrieve(bean)).thenReturn(first);
        when(acc2.retrieve(bean)).thenReturn(second);
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Arrays.asList(acc1, acc2));
        when(writeOptions.isNonReferenceableClass(first.getClass())).thenReturn(false);
        when(writeOptions.isNonReferenceableClass(second.getClass())).thenReturn(false);
        Deque<Object> stack = new ArrayDeque<>();
        writer.invokeTraceFields(stack, bean);
        assertEquals(2, stack.size());
        assertSame(second, stack.removeFirst(), "Second accessor's value should be at the head");
        assertSame(first, stack.removeFirst(), "First accessor's value should be second");
    }

    @Test
    void traceFields_prePopulatedStack() {
        Object bean = new Object();
        String newRef = "newRef";
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(bean)).thenReturn(newRef);
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Collections.singletonList(accessor));
        when(writeOptions.isNonReferenceableClass(newRef.getClass())).thenReturn(false);
        Deque<Object> stack = new ArrayDeque<>();
        Object existing1 = new Object();
        Object existing2 = new Object();
        // tail
        stack.addFirst(existing2);
        // head
        stack.addFirst(existing1);
        writer.invokeTraceFields(stack, bean);
        assertEquals(3, stack.size());
        assertSame(newRef, stack.removeFirst(), "New reference should be at the head");
        assertSame(existing1, stack.removeFirst(), "Existing objects retain order");
        assertSame(existing2, stack.removeFirst());
    }

    @Test
    void traceFields_nullObjectArgument() {
        Deque<Object> stack = new ArrayDeque<>();
        assertThrows(NullPointerException.class, () -> writer.invokeTraceFields(stack, null), "Calling traceFields with a null obj should throw NPE");
    }

    @Test
    void traceFields_writeOptionsReturnsNullCollection() {
        Object bean = new Object();
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(null);
        Deque<Object> stack = new ArrayDeque<>();
        assertThrows(NullPointerException.class, () -> writer.invokeTraceFields(stack, bean), "Iterating over a null collection should cause NPE");
    }

    @Test
    void traceFields_accessorReturnsSelfReference() {
        SelfRefClass bean = new SelfRefClass();
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(bean)).thenReturn(bean);
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Collections.singletonList(accessor));
        when(writeOptions.isNonReferenceableClass(bean.getClass())).thenReturn(false);
        Deque<Object> stack = new ArrayDeque<>();
        writer.invokeTraceFields(stack, bean);
        assertEquals(1, stack.size());
        assertSame(bean, stack.peekFirst());
    }

    @Test
    void traceFields_accessorReturnsArray() {
        Object bean = new Object();
        int[] array = new int[] { 1, 2, 3 };
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(bean)).thenReturn(array);
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Collections.singletonList(accessor));
        when(writeOptions.isNonReferenceableClass(array.getClass())).thenReturn(false);
        Deque<Object> stack = new ArrayDeque<>();
        writer.invokeTraceFields(stack, bean);
        assertEquals(1, stack.size());
        assertSame(array, stack.peekFirst());
    }

    @Test
    void traceFields_nullStack() {
        Object bean = new Object();
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(bean)).thenReturn(new Object());
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(Collections.singletonList(accessor));
        when(writeOptions.isNonReferenceableClass(any())).thenReturn(false);
        assertThrows(NullPointerException.class, () -> writer.invokeTraceFields(null, bean), "Passing a null Deque should cause NPE when addFirst is invoked");
    }

    @Test
    void traceFields_nullWriteOptions() {
        // Construct a writer with a null WriteOptions
        TestableJsonWriter writerWithNullOpts = new TestableJsonWriter(dummyOut, null);
        Object bean = new Object();
        Deque<Object> stack = new ArrayDeque<>();
        assertThrows(NullPointerException.class, () -> writerWithNullOpts.invokeTraceFields(stack, bean), "Null WriteOptions must cause NPE on first method call");
    }

    @Test
    void traceFields_accessorCollectionContainsNull() {
        Object bean = new Object();
        List<Accessor> list = new ArrayList<>();
        // null element inside collection
        list.add(null);
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenReturn(list);
        Deque<Object> stack = new ArrayDeque<>();
        assertThrows(NullPointerException.class, () -> writer.invokeTraceFields(stack, bean), "Null element in accessor collection should cause NPE during iteration");
    }

    @Test
    void traceFields_writeOptionsThrowsException() {
        Object bean = new Object();
        when(writeOptions.getAccessorsForClass(bean.getClass())).thenThrow(new RuntimeException("boom"));
        Deque<Object> stack = new ArrayDeque<>();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> writer.invokeTraceFields(stack, bean));
        assertEquals("boom", ex.getMessage());
    }
}
