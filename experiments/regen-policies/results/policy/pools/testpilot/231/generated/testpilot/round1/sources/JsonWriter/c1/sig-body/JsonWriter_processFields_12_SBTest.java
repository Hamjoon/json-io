package com.cedarsoftware.io;

// Write this package and copy the imports your test needs.
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedHashSet;

/**
 * Tests the protected {@code JsonWriter.processFields(Deque<Object>, Object)} method.
 * The test creates a mock {@code WriteOptions} that returns a deterministic collection of
 * {@code Accessor} objects. Each accessor is stubbed to return a value (or {@code null}).
 * After invoking the method via reflection we verify that only the non‑null values are
 * added to the stack in the correct order (added to the front of the deque) and that
 * each accessor's {@code retrieve} method was called.
 */
public class JsonWriter_processFields_12_SBTest {

    @Test
    public void testProcessFields() {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        Deque<Object> stack = new ArrayDeque<>();
        TestObj obj = new TestObj();

        // Mock three Accessor instances.
        Accessor accessor1 = Mockito.mock(Accessor.class);
        Accessor accessor2 = Mockito.mock(Accessor.class);
        Accessor accessor3 = Mockito.mock(Accessor.class);

        // Define what each accessor returns when asked to retrieve a value.
        Mockito.when(accessor1.retrieve(obj)).thenReturn("first");
        Mockito.when(accessor2.retrieve(obj)).thenReturn(null);   // should be ignored
        Mockito.when(accessor3.retrieve(obj)).thenReturn("third");

        // Preserve insertion order – JsonWriter iterates over the collection as‑is.
        Collection<Accessor> accessors = new LinkedHashSet<>();
        accessors.add(accessor1);
        accessors.add(accessor2);
        accessors.add(accessor3);

        // Mock WriteOptions to supply the above accessor collection for TestObj.class.
        WriteOptions writeOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(writeOptions.getAccessorsForClass(TestObj.class)).thenReturn(accessors);

        // Create a JsonWriter instance and inject the mocked WriteOptions via reflection.
        JsonWriter writer = new JsonWriter() {
            {
                try {
                    java.lang.reflect.Field f = JsonWriter.class.getDeclaredField("writeOptions");
                    f.setAccessible(true);
                    f.set(this, writeOptions);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };

        // ------------------------------------------------------------
        // Act – invoke the protected method using reflection.
        // ------------------------------------------------------------
        try {
            java.lang.reflect.Method processFields = JsonWriter.class
                    .getDeclaredMethod("processFields", Deque.class, Object.class);
            processFields.setAccessible(true);
            processFields.invoke(writer, stack, obj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke processFields", e);
        }

        // ------------------------------------------------------------
        // Assert – verify stack contents and accessor interactions.
        // ------------------------------------------------------------
        // Only the non‑null values should be on the stack, added to the front.
        assertEquals("Stack should contain exactly two elements", 2, stack.size());

        // Because addFirst is used, the last non‑null accessor (accessor3) appears first.
        assertEquals("third", stack.removeFirst());
        assertEquals("first", stack.removeFirst());

        // Verify that each accessor's retrieve method was called exactly once.
        Mockito.verify(accessor1).retrieve(obj);
        Mockito.verify(accessor2).retrieve(obj);
        Mockito.verify(accessor3).retrieve(obj);
    }

    /** Simple POJO used only as a token for the accessor mocks. */
    private static class TestObj { }
}
