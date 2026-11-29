package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class JsonWriter_traceReferences_11_SBTest {

    /**
     * Subclass that exposes the protected {@code traceReferences} method as public
     * so the test can invoke it. It also supplies a suitable constructor
     * required by {@link JsonWriter}.
     */
    private static class TestableJsonWriter extends JsonWriter {
        public TestableJsonWriter() {
            // JsonWriter does not have a no‑arg constructor; use the one that
            // accepts an OutputStream. The actual stream content is irrelevant
            // for this test, so a ByteArrayOutputStream is sufficient.
            super(new ByteArrayOutputStream());
        }

        // expose the protected method
        public void callTraceReferences(Object root) {
            super.traceReferences(root);
        }
    }

    @Test
    public void testTraceReferences() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a collection that contains the same element twice.
        // -----------------------------------------------------------------
        Object shared = new Object();
        List<Object> list = new ArrayList<>();
        list.add(shared);
        list.add(shared);               // duplicate reference

        // -----------------------------------------------------------------
        // Arrange – create a JsonWriter instance with a mocked WriteOptions
        // that treats every class as reference‑able.
        // -----------------------------------------------------------------
        TestableJsonWriter writer = new TestableJsonWriter();

        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        // any class is considered referenceable (i.e. not non‑referenceable)
        Mockito.when(mockOptions.isNonReferenceableClass(Mockito.any(Class.class)))
               .thenReturn(false);

        // inject the mock into the writer (field is package‑private in JsonWriter)
        Field writeOptionsField = JsonWriter.class.getDeclaredField("writeOptions");
        writeOptionsField.setAccessible(true);
        writeOptionsField.set(writer, mockOptions);

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        writer.callTraceReferences(list);

        // -----------------------------------------------------------------
        // Assert – the duplicate object must appear in the "referenced" map
        // with a non‑zero id (the first encounter gets ZERO, the second gets
        // a generated id and is placed into objsReferenced).
        // -----------------------------------------------------------------
        Field referencedField = JsonWriter.class.getDeclaredField("objsReferenced");
        referencedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> referenced = (Map<Object, Long>) referencedField.get(writer);

        assertNotNull("objsReferenced map should have been created", referenced);
        assertTrue("The shared object should be recorded as a referenced object",
                referenced.containsKey(shared));

        Long id = referenced.get(shared);
        assertNotNull("Id for the referenced object must not be null", id);
        assertTrue("Id must be non‑zero (ZERO is used only for first visit)",
                id > 0L);
    }
}
