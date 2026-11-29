package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;

import static org.junit.Assert.*;

public class JsonWriter_processFields_12_SBDTest {

    // Simple POJO used as the target object for field processing
    private static class Dummy {
        // fields are irrelevant – Accessor mocks will supply values
    }

    @Test
    public void testProcessFields() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a dummy object and a stack that will receive the
        //           objects discovered by JsonWriter.processFields
        // -----------------------------------------------------------------
        Dummy dummy = new Dummy();
        Deque<Object> stack = new ArrayDeque<>();

        // -----------------------------------------------------------------
        // Arrange – mock two Accessor instances:
        //   1. Returns a non‑null value ("value1")
        //   2. Returns null (should be ignored)
        // -----------------------------------------------------------------
        Accessor accessorNonNull = Mockito.mock(Accessor.class);
        Accessor accessorNull = Mockito.mock(Accessor.class);

        Mockito.when(accessorNonNull.retrieve(dummy)).thenReturn("value1");
        Mockito.when(accessorNull.retrieve(dummy)).thenReturn(null);

        // Preserve insertion order so we can predict stack order
        Collection<Accessor> accessors = new LinkedHashSet<>();
        accessors.add(accessorNonNull);
        accessors.add(accessorNull);

        // -----------------------------------------------------------------
        // Arrange – mock WriteOptions to return the above collection for
        //           Dummy.class. The real method returns a List, so we
        //           convert our collection to a List.
        // -----------------------------------------------------------------
        WriteOptions writeOptions = Mockito.mock(WriteOptions.class);
        List<Accessor> accessorList = new ArrayList<>(accessors);
        Mockito.when(writeOptions.getAccessorsForClass(Dummy.class)).thenReturn(accessorList);

        // -----------------------------------------------------------------
        // Arrange – create a JsonWriter instance using a constructor that
        //           exists (OutputStream). Then inject the mocked WriteOptions
        //           via reflection (the field is package‑private).
        // -----------------------------------------------------------------
        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream());
        Field optsField = JsonWriter.class.getDeclaredField("writeOptions");
        optsField.setAccessible(true);
        optsField.set(writer, writeOptions);

        // -----------------------------------------------------------------
        // Act – invoke the protected processFields method via reflection
        // -----------------------------------------------------------------
        Method processFields = JsonWriter.class.getDeclaredMethod(
                "processFields", Deque.class, Object.class);
        processFields.setAccessible(true);
        processFields.invoke(writer, stack, dummy);

        // -----------------------------------------------------------------
        // Assert – only the non‑null value should have been added, and it
        //          should be at the front of the deque (addFirst semantics)
        // -----------------------------------------------------------------
        assertEquals("Exactly one element should be added to the stack", 1, stack.size());
        assertEquals("The element added should be the value returned by the non‑null accessor",
                "value1", stack.peekFirst());
    }
}
