package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonClassWriter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.util.IdentityHashMap;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class JsonWriter_writeCustom_9_SBTest {

    // Simple bean used for the test
    public static class MyBean {
        public String value = "test";
    }

    /**
     * Subclass of JsonWriter that makes the protected writeCustom method public
     * and overrides the few protected helper methods that would otherwise try
     * to write IDs, types, etc.  For the primitive‑form path those helpers are
     * never invoked, but we provide no‑op implementations to keep the class
     * instantiable.
     */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter(WriteOptions opts) {
            // JsonWriter does not expose a public setter for writeOptions, so we
            // set the field via reflection.
            super(dummyOutputStream());                     // invoke a valid JsonWriter ctor
            try {
                java.lang.reflect.Field f = JsonWriter.class.getDeclaredField("writeOptions");
                f.setAccessible(true);
                f.set(this, opts);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            // Initialise the reference‑tracking map used by JsonWriter
            try {
                java.lang.reflect.Field f = JsonWriter.class.getDeclaredField("objsReferenced");
                f.setAccessible(true);
                f.set(this, new IdentityHashMap<>());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // Helper to create a dummy OutputStream for the super‑constructor
        private static OutputStream dummyOutputStream() {
            return new ByteArrayOutputStream();
        }

        // Expose the protected method for the test
        public boolean callWriteCustom(Class<?> arrayComponentClass,
                                       Object o,
                                       boolean showType,
                                       Writer output) throws java.io.IOException {
            return super.writeCustom(arrayComponentClass, o, showType, output);
        }

        // The following helpers are never exercised in the primitive‑form
        // scenario, but JsonWriter calls them in other branches, so we
        // provide harmless implementations.  They must be at least as visible
        // as in the superclass (public in JsonWriter).
        @Override
        public boolean writeOptionalReference(Object o) { return false; }

        @Override
        public void writeId(Object id) throws java.io.IOException { /* no‑op */ }

        @Override
        public void writeType(String typeName, Writer output) throws java.io.IOException { /* no‑op */ }

        @Override
        public void tabIn() { /* no‑op */ }

        @Override
        public void tabOut() { /* no‑op */ }

        @Override
        public void newLine() throws java.io.IOException { /* no‑op */ }
    }

    @Test
    public void testWriteCustom() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – mock the WriteOptions to return a custom writer for MyBean
        // -----------------------------------------------------------------
        WriteOptions mockOptions = Mockito.mock(WriteOptions.class);
        Mockito.when(mockOptions.isNeverShowingType()).thenReturn(false);

        // Mock JsonClassWriter – the custom writer used by JsonWriter
        JsonClassWriter mockWriter = Mockito.mock(JsonClassWriter.class);
        // Primitive form is supported
        Mockito.when(mockWriter.hasPrimitiveForm(Mockito.any(JsonWriter.class))).thenReturn(true);
        // When writePrimitiveForm is called, write a simple JSON string
        Mockito.doAnswer(invocation -> {
            Object bean = invocation.getArgument(0);
            Writer out = invocation.getArgument(1);
            out.write("\"primitive-" + ((MyBean) bean).value + "\"");
            return null;
        }).when(mockWriter).writePrimitiveForm(Mockito.any(), Mockito.any(), Mockito.any());

        // getCustomWriter should return our mockWriter for MyBean.class
        Mockito.when(mockOptions.getCustomWriter(MyBean.class)).thenReturn(mockWriter);

        // -----------------------------------------------------------------
        // Act – invoke the protected writeCustom via the test subclass
        // -----------------------------------------------------------------
        TestJsonWriter writer = new TestJsonWriter(mockOptions);
        MyBean bean = new MyBean();
        StringWriter out = new StringWriter();

        boolean result = writer.callWriteCustom(MyBean.class, bean, false, out);

        // -----------------------------------------------------------------
        // Assert – verify that the primitive form was written and method returned true
        // -----------------------------------------------------------------
        assertTrue("writeCustom should return true when a custom writer handles the value", result);
        assertThat(out.toString(), is("\"primitive-test\""));

        // Verify that the primitive‑form path was taken
        Mockito.verify(mockWriter, Mockito.times(1))
                .writePrimitiveForm(Mockito.same(bean), Mockito.same(out), Mockito.same(writer));
        // The full‑object writer should never be called in this scenario
        Mockito.verify(mockWriter, Mockito.never())
                .write(Mockito.any(), Mockito.anyBoolean(), Mockito.any(), Mockito.any());
    }
}
