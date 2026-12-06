package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.io.ByteArrayOutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import com.cedarsoftware.io.reflect.Accessor;

@ExtendWith(MockitoExtension.class)
class JsonWriter_processFields_Test {

    @Mock
    private WriteOptions mockWriteOptions;

    private TestableJsonWriter writer;

    /**
     * A thin wrapper that makes the protected {@code processFields} method public for testing.
     */
    private static final class TestableJsonWriter extends JsonWriter {

        TestableJsonWriter(ByteArrayOutputStream out, WriteOptions writeOptions) {
            super(out, writeOptions);
        }

        /**
         * Delegates to the protected method in the superclass.
         */
        void callProcessFields(Deque<Object> stack, Object obj) {
            processFields(stack, obj);
        }
    }

    /**
     * Dummy class used as the target of field processing.
     */
    private static final class Dummy {
        // no fields – the actual fields are simulated via mocked Accessor objects
    }

    /**
     * Dummy beans used in the tests – the actual field values are supplied via mocked Accessors.
     */
    private static final class TestBean {

        final String value;

        TestBean(String v) {
            this.value = v;
        }
    }

    private static final class NullBean {
    }

    private static final class MultiBean {

        final String first;

        final String second;

        MultiBean(String f, String s) {
            this.first = f;
            this.second = s;
        }
    }

    private static final class MixedBean {

        final String present;

        final String missing;

        MixedBean(String p, String m) {
            this.present = p;
            this.missing = m;
        }
    }

    private static final class EmptyBean {
    }

    /**
     * A Deque that deliberately does not support {@code addFirst}.
     */
    private static final class UnsupportedAddFirstDeque<E> extends ArrayDeque<E> {

        @Override
        public void addFirst(E e) {
            throw new UnsupportedOperationException("addFirst not supported");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks and the writer instance before each test
        MockitoAnnotations.openMocks(this);
        writer = new TestableJsonWriter(new ByteArrayOutputStream(), mockWriteOptions);
    }

    @Test
    void testProcessFieldsAddsNonNullFieldToStack() {
        // Arrange
        Dummy dummy = new Dummy();
        Accessor accessor = mock(Accessor.class);
        String expectedValue = "nonNullValue";
        when(accessor.retrieve(dummy)).thenReturn(expectedValue);
        // The writer should obtain this accessor from the WriteOptions mock
        when(mockWriteOptions.getAccessorsForClass(Dummy.class)).thenReturn(Collections.singletonList(accessor));
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.callProcessFields(stack, dummy);
        // Assert
        assertEquals(1, stack.size(), "Stack should contain exactly one element");
        assertSame(expectedValue, stack.peekFirst(), "The element on the stack should be the retrieved value");
        verify(mockWriteOptions).getAccessorsForClass(Dummy.class);
        verify(accessor).retrieve(dummy);
    }

    @Test
    void testProcessFieldsIgnoresNullField() {
        // Arrange
        Dummy dummy = new Dummy();
        Accessor accessor = mock(Accessor.class);
        // simulate a null field
        when(accessor.retrieve(dummy)).thenReturn(null);
        when(mockWriteOptions.getAccessorsForClass(Dummy.class)).thenReturn(Collections.singletonList(accessor));
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.callProcessFields(stack, dummy);
        // Assert
        assertTrue(stack.isEmpty(), "Stack should remain empty when accessor returns null");
        verify(mockWriteOptions).getAccessorsForClass(Dummy.class);
        verify(accessor).retrieve(dummy);
    }

    @Test
    void testProcessFieldsHandlesMultipleAccessors() {
        // Arrange
        Dummy dummy = new Dummy();
        Accessor accessor1 = mock(Accessor.class);
        Accessor accessor2 = mock(Accessor.class);
        Accessor accessor3 = mock(Accessor.class);
        when(accessor1.retrieve(dummy)).thenReturn("value1");
        // should be ignored
        when(accessor2.retrieve(dummy)).thenReturn(null);
        when(accessor3.retrieve(dummy)).thenReturn("value3");
        List<Accessor> accessors = List.of(accessor1, accessor2, accessor3);
        when(mockWriteOptions.getAccessorsForClass(Dummy.class)).thenReturn(accessors);
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.callProcessFields(stack, dummy);
        // Assert
        // The order is LIFO because addFirst is used; the last non‑null value ends up on top.
        assertEquals(2, stack.size(), "Stack should contain two non‑null values");
        assertEquals("value3", stack.removeFirst(), "First element should be the last added (value3)");
        assertEquals("value1", stack.removeFirst(), "Second element should be the first added (value1)");
        verify(mockWriteOptions).getAccessorsForClass(Dummy.class);
        verify(accessor1).retrieve(dummy);
        verify(accessor2).retrieve(dummy);
        verify(accessor3).retrieve(dummy);
    }

    @Test
    void testProcessFieldsMixedNullAndNonNullAccessors() {
        // Arrange
        MixedBean bean = new MixedBean("present", null);
        Accessor presentAcc = mock(Accessor.class);
        Accessor missingAcc = mock(Accessor.class);
        when(presentAcc.retrieve(bean)).thenReturn(bean.present);
        when(missingAcc.retrieve(bean)).thenReturn(bean.missing);
        when(mockWriteOptions.getAccessorsForClass(MixedBean.class)).thenReturn(List.of(presentAcc, missingAcc));
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.callProcessFields(stack, bean);
        // Assert – only the non‑null value should be on the stack
        assertEquals(1, stack.size());
        assertEquals("present", stack.peekFirst());
    }

    @Test
    void testProcessFieldsNoAccessorsForClass() {
        // Arrange
        EmptyBean bean = new EmptyBean();
        when(mockWriteOptions.getAccessorsForClass(EmptyBean.class)).thenReturn(Collections.emptyList());
        Deque<Object> stack = new ArrayDeque<>();
        // Act
        writer.callProcessFields(stack, bean);
        // Assert – stack remains untouched
        assertTrue(stack.isEmpty());
    }

    @Test
    void testProcessFieldsExistingStackContentPreserved() {
        // Arrange
        TestBean bean = new TestBean("newValue");
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(bean)).thenReturn(bean.value);
        when(mockWriteOptions.getAccessorsForClass(TestBean.class)).thenReturn(Collections.singletonList(accessor));
        Deque<Object> stack = new ArrayDeque<>();
        // pre‑populate
        stack.addFirst("existing");
        // Act
        writer.callProcessFields(stack, bean);
        // Assert – new value should be at the front, old value after it
        assertEquals(2, stack.size());
        assertEquals("newValue", stack.removeFirst());
        assertEquals("existing", stack.removeFirst());
    }

    @Test
    void testProcessFieldsNullStackThrowsNPE() {
        // Arrange
        Object obj = new Object();
        when(mockWriteOptions.getAccessorsForClass(Object.class)).thenReturn(Collections.emptyList());
        // Act & Assert
        assertThrows(NullPointerException.class, () -> writer.callProcessFields(null, obj), "Passing a null stack must result in NPE");
    }

    @Test
    void testProcessFieldsNullObjThrowsNPE() {
        // Arrange
        Deque<Object> stack = new ArrayDeque<>();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> writer.callProcessFields(stack, null), "Passing a null obj must result in NPE when getClass() is invoked");
    }

    @Test
    void testProcessFieldsNullWriteOptionsThrowsNPE() throws Exception {
        // Arrange – construct a writer with a valid WriteOptions then null‑ify the field via reflection
        TestableJsonWriter w = new TestableJsonWriter(new ByteArrayOutputStream(), mockWriteOptions);
        Field f = JsonWriter.class.getDeclaredField("writeOptions");
        f.setAccessible(true);
        // now writeOptions is null
        f.set(w, null);
        Deque<Object> stack = new ArrayDeque<>();
        Object obj = new Object();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> w.callProcessFields(stack, obj), "Null writeOptions should cause NPE when getAccessorsForClass is called");
    }

    @Test
    void testProcessFieldsGetAccessorsReturnsNullThrowsNPE() {
        // Arrange
        Object obj = new Object();
        when(mockWriteOptions.getAccessorsForClass(Object.class)).thenReturn(null);
        Deque<Object> stack = new ArrayDeque<>();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> writer.callProcessFields(stack, obj), "If getAccessorsForClass returns null, the for‑each loop throws NPE");
    }

    @Test
    void testProcessFieldsAccessorCollectionContainsNullThrowsNPE() {
        // Arrange
        Object obj = new Object();
        List<Accessor> list = new ArrayList<>();
        // deliberate null element
        list.add(null);
        when(mockWriteOptions.getAccessorsForClass(Object.class)).thenReturn(list);
        Deque<Object> stack = new ArrayDeque<>();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> writer.callProcessFields(stack, obj), "Iterating over a collection that contains null should cause NPE when invoking retrieve");
    }

    @Test
    void testProcessFieldsAccessorThrowsRuntimeExceptionPropagates() {
        // Arrange
        Object obj = new Object();
        Accessor badAccessor = mock(Accessor.class);
        when(badAccessor.retrieve(obj)).thenThrow(new IllegalStateException("boom"));
        when(mockWriteOptions.getAccessorsForClass(Object.class)).thenReturn(Collections.singletonList(badAccessor));
        Deque<Object> stack = new ArrayDeque<>();
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> writer.callProcessFields(stack, obj));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void testProcessFieldsUnsupportedAddFirstDequeThrowsUOE() {
        // Arrange
        TestBean bean = new TestBean("value");
        Accessor accessor = mock(Accessor.class);
        when(accessor.retrieve(bean)).thenReturn(bean.value);
        when(mockWriteOptions.getAccessorsForClass(TestBean.class)).thenReturn(Collections.singletonList(accessor));
        Deque<Object> unsupportedDeque = new UnsupportedAddFirstDeque<>();
        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> writer.callProcessFields(unsupportedDeque, bean), "Deque that does not support addFirst should propagate UnsupportedOperationException");
    }
}
