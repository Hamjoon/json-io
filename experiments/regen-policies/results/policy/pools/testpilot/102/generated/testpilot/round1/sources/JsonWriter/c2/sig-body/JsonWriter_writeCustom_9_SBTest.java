package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonClassWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Tests the protected {@code JsonWriter#writeCustom(Class<?>,Object,boolean,Writer)} method.
 */
public class JsonWriter_writeCustom_9_SBTest {

    /**
     * Minimal stub for {@code JsonWriterOptions} exposing only the members used by {@code writeCustom}.
     */
    static class JsonWriterOptions {
        private final JsonClassWriter customWriter;
        private final boolean neverShowType;

        JsonWriterOptions(JsonClassWriter customWriter, boolean neverShowType) {
            this.customWriter = customWriter;
            this.neverShowType = neverShowType;
        }

        public boolean isNeverShowingType() {
            return neverShowType;
        }

        public JsonClassWriter getCustomWriter(Class<?> cls) {
            return customWriter;
        }
    }

    /**
     * Stub implementation of {@code JsonClassWriter} used to verify that the writer
     * is invoked correctly by {@code writeCustom}.
     */
    static class StubJsonClassWriter implements JsonClassWriter {
        @Override
        public boolean hasPrimitiveForm(JsonWriter writer) {
            return false; // force object‑form handling
        }

        @Override
        public void writePrimitiveForm(Object o, Writer output, JsonWriter writer) throws IOException {
            // not used in this test
        }

        @Override
        public String getTypeName(Object o) {
            return "StubType";
        }

        @Override
        public void write(Object o, boolean showType, Writer output, JsonWriter writer) throws IOException {
            // write a simple marker so we can assert it appears in the output
            output.write("\"custom\"");
        }
    }

    /**
     * Concrete subclass exposing the protected {@code writeCustom} method and
     * providing deterministic implementations of the protected helpers used by it.
     */
    static class TestJsonWriter extends JsonWriter {
        TestJsonWriter() {
            // initialise the fields that {@code writeCustom} depends on
            this.writeOptions = new JsonWriterOptions(new StubJsonClassWriter(), false);
            this.objsReferenced = new IdentityHashMap<>();
        }

        @Override
        protected boolean isCustomWrittenClass(Class<?> clazz, Object o) {
            // force the custom‑writer path
            return true;
        }

        @Override
        protected boolean writeOptionalReference(Object o) {
            // no reference handling for this test
            return false;
        }

        @Override
        protected void writeId(int id) {
            // no‑op – not needed for the test
        }

        @Override
        protected int getId(Object o) {
            return 1; // dummy id
        }

        @Override
        protected void writeType(String typeName, Writer output) throws IOException {
            // mimic the real writer's type output
            output.write("\"$type\":\"" + typeName + "\"");
        }

        @Override
        protected void tabIn() {
            // no formatting needed for the test
        }

        @Override
        protected void tabOut() {
            // no formatting needed for the test
        }

        @Override
        protected void newLine() {
            // no formatting needed for the test
        }

        /**
         * Public façade for the protected {@code writeCustom} method.
         */
        public boolean callWriteCustom(Class<?> clazz, Object o, boolean showType, Writer output) throws IOException {
            return super.writeCustom(clazz, o, showType, output);
        }
    }

    @Test
    public void testWriteCustom() throws Exception {
        TestJsonWriter writer = new TestJsonWriter();
        StringWriter out = new StringWriter();
        Object dummy = new Object();

        // invoke the method under test
        boolean result = writer.callWriteCustom(Object.class, dummy, true, out);

        // verify the method reports that it handled the value
        assertTrue("writeCustom should return true when a custom writer is used", result);

        // verify the generated JSON contains the expected fragments
        String json = out.toString();
        assertThat(json, Matchers.allOf(
                Matchers.containsString("{"),
                Matchers.containsString("\"$type\":\"StubType\""),
                Matchers.containsString("\"custom\"")
        ));
    }
}
