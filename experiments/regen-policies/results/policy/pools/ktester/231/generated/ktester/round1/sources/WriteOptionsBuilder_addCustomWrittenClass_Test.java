package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.*;
import java.io.IOException;
import java.io.Writer;
import java.util.List;
import java.util.Map;
import static com.cedarsoftware.util.MapUtilities.mapOf;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;

class WriteOptionsBuilder_addCustomWrittenClass_Test {

    /**
     * Simple writer that always outputs the literal string "dummy".
     */
    static class DummyWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("\"dummy\"");
        }
    }

    /**
     * Another writer that outputs the literal string "other".
     */
    static class OtherWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("\"other\"");
        }
    }

    /**
     * Writer used for primitive type tests – writes the literal string "primitive".
     */
    static class PrimitiveWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("\"primitive\"");
        }
    }

    /**
     * Writer used for {@link java.util.Date} tests – writes the literal string "date".
     */
    static class DateWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("\"date\"");
        }
    }

    /* --------------------------------------------------------------
     *  Helper class used in tests
     * -------------------------------------------------------------- */
    static class TestClass {
        // empty placeholder – only the class identity matters for the tests.
    }

    @Test
    void addCustomWrittenClass_registersWriter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(String.class, new DummyWriter());
        WriteOptions opts = builder.build();
        assertTrue(opts.isCustomWrittenClass(String.class), "String.class should be reported as a custom‑written class");
        assertFalse(opts.isCustomWrittenClass(Integer.class), "Unrelated class should not be reported as custom‑written");
    }

    @Test
    void addCustomWrittenClass_isUsedDuringSerialization() {
        WriteOptions opts = new WriteOptionsBuilder().addCustomWrittenClass(Integer.class, new DummyWriter()).build();
        // JsonIo should delegate to our DummyWriter for Integer values.
        String json = JsonIo.toJson(123, opts);
        assertEquals("\"dummy\"", json, "The custom writer should produce the literal \"dummy\" JSON");
    }

    @Test
    void addCustomWrittenClass_overwritesPreviousWriter() {
        // First writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(Integer.class, new DummyWriter()).// Overwrite with a different writer
        addCustomWrittenClass(Integer.class, new OtherWriter());
        WriteOptions opts = builder.build();
        // The second writer (OtherWriter) should be invoked.
        String json = JsonIo.toJson(456, opts);
        assertEquals("\"other\"", json, "The later writer should replace the earlier one for the same class");
    }

    @Test
    void addCustomWrittenClass_multipleClasses() {
        Map<Class<?>, JsonWriter.JsonClassWriter> map = mapOf(Integer.class, new DummyWriter(), Boolean.class, new OtherWriter());
        WriteOptions opts = new WriteOptionsBuilder().addCustomWrittenClasses(map).build();
        assertTrue(opts.isCustomWrittenClass(Integer.class));
        assertTrue(opts.isCustomWrittenClass(Boolean.class));
        // Verify each writer is used for its respective type.
        assertEquals("\"dummy\"", JsonIo.toJson(1, opts));
        assertEquals("\"other\"", JsonIo.toJson(Boolean.TRUE, opts));
    }

    @Test
    void addCustomWrittenClass_doesNotAffectUnrelatedClasses() {
        WriteOptions opts = new WriteOptionsBuilder().addCustomWrittenClass(Integer.class, new DummyWriter()).build();
        // A class without a custom writer should be serialized normally.
        String json = JsonIo.toJson("plain", opts);
        assertEquals("\"plain\"", json, "Classes without a custom writer should fall back to default serialization");
    }

    @Test
    void addCustomWrittenClass_returnsBuilderForChaining() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(String.class, new DummyWriter());
        // The same instance must be returned to allow fluent API usage.
        assertSame(builder, returned, "addCustomWrittenClass should return the same builder instance");
    }

    @Test
    void addCustomWrittenClass_registersWriter_andHelperMethodsReflectIt() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(TestClass.class, new DummyWriter());
        WriteOptions opts = builder.build();
        // Helper methods should reflect the registration.
        assertTrue(opts.isCustomWrittenClass(TestClass.class), "TestClass should be reported as a custom‑written class");
        assertNotNull(opts.getCustomWriter(TestClass.class), "getCustomWriter should return the registered writer instance");
        assertTrue(opts.getCustomWriter(TestClass.class) instanceof DummyWriter, "The returned writer must be the DummyWriter we registered");
    }

    @Test
    void addCustomWrittenClass_registersWriterForBuiltInDateClass() {
        WriteOptions opts = new WriteOptionsBuilder().addCustomWrittenClass(java.util.Date.class, new DateWriter()).build();
        assertTrue(opts.isCustomWrittenClass(java.util.Date.class), "java.util.Date should be recognised as a custom‑written class");
        assertNotNull(opts.getCustomWriter(java.util.Date.class), "Custom writer for Date must be retrievable");
        assertTrue(opts.getCustomWriter(java.util.Date.class) instanceof DateWriter, "The writer retrieved for Date must be the DateWriter instance");
    }

    @Test
    void addCustomWrittenClass_overwritesExistingWriter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(Integer.class, new DummyWriter()).addCustomWrittenClass(Integer.class, // overwrite
        new OtherWriter());
        WriteOptions opts = builder.build();
        // The second writer should win.
        assertTrue(opts.isCustomWrittenClass(Integer.class));
        JsonWriter.JsonClassWriter writer = opts.getCustomWriter(Integer.class);
        assertNotNull(writer, "Writer should not be null after overwriting");
        assertTrue(writer instanceof OtherWriter, "The later writer (OtherWriter) must replace the earlier one");
    }

    @Test
    void addCustomWrittenClass_multipleClassesViaMap() {
        Map<Class<?>, JsonWriter.JsonClassWriter> map = mapOf(Integer.class, new DummyWriter(), Boolean.class, new OtherWriter());
        WriteOptions opts = new WriteOptionsBuilder().addCustomWrittenClasses(map).build();
        assertTrue(opts.isCustomWrittenClass(Integer.class));
        assertTrue(opts.isCustomWrittenClass(Boolean.class));
        // Verify each writer is used during actual serialization.
        assertEquals("\"dummy\"", JsonIo.toJson(1, opts));
        assertEquals("\"other\"", JsonIo.toJson(Boolean.TRUE, opts));
    }

    @Test
    void addCustomWrittenClass_nullClass_throwsNullPointerException() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addCustomWrittenClass(null, new DummyWriter()), "Passing a null Class should result in NPE");
    }

    @Test
    void addCustomWrittenClass_nullWriter_isAllowed_andRetrievalYieldsNull() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(TestClass.class, // explicit null writer
        null);
        WriteOptions opts = builder.build();
        // The class is still considered custom‑written because the key exists.
        assertTrue(opts.isCustomWrittenClass(TestClass.class), "Class should be marked as custom‑written even when writer is null");
        assertNull(opts.getCustomWriter(TestClass.class), "Retrieving a null writer should return null (not the internal placeholder)");
    }

    @Test
    void addCustomWrittenClass_primitiveIntClass_isHandledLikeAnyOtherClass() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(int.class, new PrimitiveWriter());
        WriteOptions opts = builder.build();
        assertTrue(opts.isCustomWrittenClass(int.class), "Primitive int class should be registered as custom‑written");
        JsonWriter.JsonClassWriter writer = opts.getCustomWriter(int.class);
        assertNotNull(writer, "Writer for primitive int should not be null");
        assertTrue(writer instanceof PrimitiveWriter, "Writer must be the PrimitiveWriter instance");
    }
}
