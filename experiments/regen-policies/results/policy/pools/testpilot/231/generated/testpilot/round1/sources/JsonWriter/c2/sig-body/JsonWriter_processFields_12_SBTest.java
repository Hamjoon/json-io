package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedHashSet;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the protected JsonWriter.processFields(Deque<Object>, Object) method.
 */
public class JsonWriter_processFields_12_SBTest {

    @Test
    public void testProcessFields() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // a dummy object whose fields will be inspected
        Object dummy = new Object();

        // mock Accessors – two return non‑null values, one returns null
        Accessor accessor1 = Mockito.mock(Accessor.class);
        Accessor accessor2 = Mockito.mock(Accessor.class);
        Accessor accessor3 = Mockito.mock(Accessor.class);

        Mockito.when(accessor1.retrieve(dummy)).thenReturn("firstValue");
        Mockito.when(accessor2.retrieve(dummy)).thenReturn(null);
        Mockito.when(accessor3.retrieve(dummy)).thenReturn(42);

        // preserve insertion order so we can predict stack order
        Collection<Accessor> accessors = new LinkedHashSet<>();
        accessors.add(accessor1);
        accessors.add(accessor2);
        accessors.add(accessor3);

        // mock WriteOptions to return our accessor collection
        WriteOptions writeOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(writeOptions.getAccessorsForClass(dummy.getClass())).thenReturn(accessors);

        // create a JsonWriter instance and inject the mocked WriteOptions via reflection
        JsonWriter writer = new JsonWriter(); // uses default constructor
        java.lang.reflect.Field woField = JsonWriter.class.getDeclaredField("writeOptions");
        woField.setAccessible(true);
        woField.set(writer, writeOptions);

        // the stack that will be populated by processFields
        Deque<Object> stack = new ArrayDeque<>();

        // ----- Act -----------------------------------------------------------
        Method processFields = JsonWriter.class.getDeclaredMethod(
                "processFields", Deque.class, Object.class);
        processFields.setAccessible(true);
        processFields.invoke(writer, stack, dummy);

        // ----- Assert ---------------------------------------------------------
        // Only non‑null values should be on the stack
        assertThat(stack, hasSize(2));

        // Because addFirst is used, the last non‑null accessor (accessor3) ends up at the front
        Object first = stack.peekFirst(); // should be 42
        Object last  = stack.peekLast();  // should be "firstValue"

        assertEquals(42, first);
        assertEquals("firstValue", last);
    }
}
