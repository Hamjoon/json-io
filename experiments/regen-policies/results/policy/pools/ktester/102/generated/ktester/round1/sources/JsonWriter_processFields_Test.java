package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import com.cedarsoftware.io.reflect.Accessor;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class JsonWriter_processFields_Test {

    /**
     * The writer under test – a concrete subclass that exposes the protected method.
     */
    private TestableJsonWriter writer;

    /**
     * Mocked WriteOptions used to supply custom Accessors.
     */
    @Mock
    private WriteOptions writeOptions;

    /**
     * Simple output stream – the writer never actually writes in these tests.
     */
    private OutputStream out;

    /**
     * Helper subclass that makes {@code processFields} public for testing.
     */
    private static class TestableJsonWriter extends JsonWriter {

        TestableJsonWriter(OutputStream out, WriteOptions opts) {
            super(out, opts);
        }

        /**
         * Delegates to the protected method in the superclass.
         */
        void callProcessFields(Deque<Object> stack, Object obj) {
            super.processFields(stack, obj);
        }
    }

    /**
     * Simple placeholder class – no fields needed.
     */
    private static class SimplePojo {
    }

    /**
     * POJO whose fields are all null (used with mocked Accessors).
     */
    private static class PojoWithNullFields {
    }

    /**
     * POJO with a single field.
     */
    private static class PojoSingleField {

        private final String field;

        PojoSingleField(String field) {
            this.field = field;
        }
    }

    /**
     * POJO with three distinct fields.
     */
    private static class PojoMultipleFields {

        private final int i;

        private final String s;

        private final BigDecimal bd;

        PojoMultipleFields(int i, String s, BigDecimal bd) {
            this.i = i;
            this.s = s;
            this.bd = bd;
        }
    }

    /**
     * POJO where some fields are null and some are non‑null.
     */
    private static class PojoMixedFields {

        private final String a;

        private final String b;

        private final String c;

        PojoMixedFields(String a, String b, String c) {
            this.a = a;
            this.b = b;
            this.c = c;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        out = new ByteArrayOutputStream();
        // The writer will receive the mocked WriteOptions so we can control its behaviour.
        writer = new TestableJsonWriter(out, writeOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources to close – the ByteArrayOutputStream does not need explicit cleanup.
        out = null;
        writer = null;
    }

    /**
     * Verifies that {@code processFields} adds only non‑null accessor values to the stack,
     * preserving the order in which they are discovered (first accessor value ends up at the
     * front of the deque because {@code addFirst} is used).
     */
    @Test
    void processFieldsAddsNonNullValuesToStack() {
        // Arrange ------------------------------------------------------------
        // Create a dummy target object – its class does not matter because we stub the
        // WriteOptions to return a predefined accessor collection.
        Object target = new Object();
        // Two mock Accessors: one returns a non‑null value, the other returns null.
        Accessor nonNullAccessor = mock(Accessor.class);
        Accessor nullAccessor = mock(Accessor.class);
        // value that should be pushed onto the stack
        Object expectedValue = new Object();
        when(nonNullAccessor.retrieve(target)).thenReturn(expectedValue);
        when(nullAccessor.retrieve(target)).thenReturn(null);
        // The WriteOptions mock returns a collection containing both accessors.
        List<Accessor> accessorCollection = Arrays.asList(nonNullAccessor, nullAccessor);
        when(writeOptions.getAccessorsForClass(target.getClass())).thenReturn(accessorCollection);
        Deque<Object> stack = new ArrayDeque<>();
        // Act ----------------------------------------------------------------
        writer.callProcessFields(stack, target);
        // Assert -------------------------------------------------------------
        // Only the non‑null value should be present, and it should be at the front of the deque.
        assertEquals(1, stack.size(), "Stack should contain exactly one element");
        assertSame(expectedValue, stack.peekFirst(), "The non‑null accessor value should be added to the stack");
    }

    /**
     * When the accessor collection is empty, the stack must remain unchanged.
     */
    @Test
    void processFieldsWithNoAccessorsLeavesStackUnchanged() {
        // Arrange ------------------------------------------------------------
        Object target = new Object();
        when(writeOptions.getAccessorsForClass(target.getClass())).thenReturn(Collections.emptyList());
        Deque<Object> stack = new ArrayDeque<>();
        // pre‑populate to verify it stays untouched
        stack.addFirst("initial");
        // Act ----------------------------------------------------------------
        writer.callProcessFields(stack, target);
        // Assert -------------------------------------------------------------
        assertEquals(1, stack.size(), "Stack size should stay the same when there are no accessors");
        assertEquals("initial", stack.peekFirst(), "Existing stack content must not be altered");
    }

    /**
     * If all accessors return {@code null}, the stack must stay unchanged.
     */
    @Test
    void processFieldsAllNullAccessorValuesLeavesStackUnchanged() {
        // Arrange ------------------------------------------------------------
        Object target = new Object();
        Accessor a1 = mock(Accessor.class);
        Accessor a2 = mock(Accessor.class);
        when(a1.retrieve(target)).thenReturn(null);
        when(a2.retrieve(target)).thenReturn(null);
        when(writeOptions.getAccessorsForClass(target.getClass())).thenReturn(Arrays.asList(a1, a2));
        Deque<Object> stack = new ArrayDeque<>();
        stack.addFirst("preExisting");
        // Act ----------------------------------------------------------------
        writer.callProcessFields(stack, target);
        // Assert -------------------------------------------------------------
        assertEquals(1, stack.size(), "Stack should remain unchanged when all accessor values are null");
        assertEquals("preExisting", stack.peekFirst());
    }

    /**
     * Group: processFields_noAccessors
     * When WriteOptions returns an empty collection, the stack stays empty.
     */
    @Test
    void processFields_noAccessors() {
        // Arrange
        SimplePojo pojo = new SimplePojo();
        when(writeOptions.getAccessorsForClass(pojo.getClass())).thenReturn(Collections.emptyList());
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.callProcessFields(stack, pojo);
        // Assert
        assertTrue(stack.isEmpty(), "Stack should remain empty when there are no accessors");
    }

    /**
     * Group: processFields_allNullValues
     * All accessors return null → stack unchanged.
     */
    @Test
    void processFields_allNullValues() {
        // Arrange
        PojoWithNullFields pojo = new PojoWithNullFields();
        Accessor a1 = mock(Accessor.class);
        Accessor a2 = mock(Accessor.class);
        when(a1.retrieve(pojo)).thenReturn(null);
        when(a2.retrieve(pojo)).thenReturn(null);
        when(writeOptions.getAccessorsForClass(pojo.getClass())).thenReturn(Arrays.asList(a1, a2));
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.callProcessFields(stack, pojo);
        // Assert
        assertTrue(stack.isEmpty(), "Stack should stay empty when all accessor values are null");
    }

    /**
     * Group: processFields_singleNonNull
     * One accessor returns a non‑null value → that value is added to the front.
     */
    @Test
    void processFields_singleNonNull() {
        // Arrange
        PojoSingleField pojo = new PojoSingleField("value");
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(pojo)).thenReturn("value");
        when(writeOptions.getAccessorsForClass(pojo.getClass())).thenReturn(Collections.singletonList(accessor));
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.callProcessFields(stack, pojo);
        // Assert
        assertEquals(1, stack.size());
        assertEquals("value", stack.peekFirst());
    }

    /**
     * Group: processFields_multipleNonNull
     * Three accessors return non‑null values; order is reversed because of addFirst.
     */
    @Test
    void processFields_multipleNonNull() {
        // Arrange
        PojoMultipleFields pojo = new PojoMultipleFields(1, "two", new BigDecimal("3.0"));
        Accessor a1 = mock(Accessor.class);
        Accessor a2 = mock(Accessor.class);
        Accessor a3 = mock(Accessor.class);
        when(a1.retrieve(pojo)).thenReturn(1);
        when(a2.retrieve(pojo)).thenReturn("two");
        when(a3.retrieve(pojo)).thenReturn(new BigDecimal("3.0"));
        // iteration order: a1, a2, a3
        when(writeOptions.getAccessorsForClass(pojo.getClass())).thenReturn(Arrays.asList(a1, a2, a3));
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.callProcessFields(stack, pojo);
        // Assert
        assertEquals(3, stack.size());
        List<Object> expected = Arrays.asList(new BigDecimal("3.0"), "two", 1);
        assertIterableEquals(expected, stack, "Stack order should be reverse of accessor iteration");
    }

    /**
     * Group: processFields_mixedNullAndNonNull
     * Only non‑null values are added.
     */
    @Test
    void processFields_mixedNullAndNonNull() {
        // Arrange
        PojoMixedFields pojo = new PojoMixedFields(null, "present", null);
        Accessor a1 = mock(Accessor.class);
        Accessor a2 = mock(Accessor.class);
        Accessor a3 = mock(Accessor.class);
        when(a1.retrieve(pojo)).thenReturn(null);
        when(a2.retrieve(pojo)).thenReturn("present");
        when(a3.retrieve(pojo)).thenReturn(null);
        when(writeOptions.getAccessorsForClass(pojo.getClass())).thenReturn(Arrays.asList(a1, a2, a3));
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.callProcessFields(stack, pojo);
        // Assert
        assertEquals(1, stack.size());
        assertEquals("present", stack.peekFirst());
    }

    /**
     * Group: processFields_existingStackContent
     * New non‑null values are prepended to an already populated stack.
     */
    @Test
    void processFields_existingStackContent() {
        // Arrange
        PojoSingleField pojo = new PojoSingleField("new");
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(pojo)).thenReturn("new");
        when(writeOptions.getAccessorsForClass(pojo.getClass())).thenReturn(Collections.singletonList(accessor));
        Deque<Object> stack = new ArrayDeque<>();
        // existing content: ["old1", "old2"] (old1 at front)
        stack.addLast("old1");
        stack.addLast("old2");
        // Act
        writer.callProcessFields(stack, pojo);
        // Assert
        List<Object> expected = Arrays.asList("new", "old1", "old2");
        assertIterableEquals(expected, stack);
    }

    /**
     * Group: processFields_nullObject
     * Passing a null object should result in a NullPointerException because
     * {@code obj.getClass()} is invoked inside the method.
     */
    @Test
    void processFields_nullObject() {
        // Arrange
        Deque<Object> stack = new ArrayDeque<>();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> writer.callProcessFields(stack, null), "Calling processFields with a null object should throw NPE");
    }

    /**
     * Group: processFields_nullStack
     * Supplying a null stack leads to a NullPointerException when the method
     * attempts to call {@code stack.addFirst(...)}.
     */
    @Test
    void processFields_nullStack() {
        // Arrange
        SimplePojo pojo = new SimplePojo();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> writer.callProcessFields(null, pojo), "Calling processFields with a null stack should throw NPE");
    }

    /**
     * Group: processFields_writeOptionsNull
     * Constructing the writer with a null WriteOptions causes a NPE when
     * {@code writeOptions.getAccessorsForClass(...)} is invoked.
     */
    @Test
    void processFields_writeOptionsNull() {
        // Arrange
        JsonWriter writerWithNullOpts = new TestableJsonWriter(out, null);
        SimplePojo pojo = new SimplePojo();
        Deque<Object> stack = new ArrayDeque<>();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> ((TestableJsonWriter) writerWithNullOpts).callProcessFields(stack, pojo), "Null WriteOptions should cause NPE");
    }

    /**
     * Group: processFields_accessorsNull
     * When WriteOptions returns {@code null} for the accessor collection,
     * a NullPointerException is thrown while iterating.
     */
    @Test
    void processFields_accessorsNull() {
        // Arrange
        SimplePojo pojo = new SimplePojo();
        when(writeOptions.getAccessorsForClass(pojo.getClass())).thenReturn(null);
        Deque<Object> stack = new ArrayDeque<>();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> writer.callProcessFields(stack, pojo), "Null accessor collection should cause NPE");
    }

    /**
     * Group: processFields_accessorThrows
     * If an accessor throws a RuntimeException during {@code retrieve},
     * the exception propagates out of {@code processFields}.
     */
    @Test
    void processFields_accessorThrows() {
        // Arrange
        SimplePojo pojo = new SimplePojo();
        Accessor badAccessor = mock(Accessor.class);
        when(badAccessor.retrieve(pojo)).thenThrow(new RuntimeException("accessor failure"));
        when(writeOptions.getAccessorsForClass(pojo.getClass())).thenReturn(Collections.singletonList(badAccessor));
        Deque<Object> stack = new ArrayDeque<>();
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> writer.callProcessFields(stack, pojo));
        assertEquals("accessor failure", ex.getMessage());
    }

    /**
     * Group: processFields_getAccessorsThrows
     * If {@code WriteOptions.getAccessorsForClass} throws, the exception bubbles up.
     */
    @Test
    void processFields_getAccessorsThrows() {
        // Arrange
        SimplePojo pojo = new SimplePojo();
        when(writeOptions.getAccessorsForClass(pojo.getClass())).thenThrow(new IllegalArgumentException("bad class"));
        Deque<Object> stack = new ArrayDeque<>();
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> writer.callProcessFields(stack, pojo));
        assertEquals("bad class", ex.getMessage());
    }
}
