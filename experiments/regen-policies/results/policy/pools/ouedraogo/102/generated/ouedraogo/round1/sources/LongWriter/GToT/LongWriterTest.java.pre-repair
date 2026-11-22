package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class LongWriterTest {

    /**--------------------------------------------------------------------
     *  Helper classes – minimal concrete implementations of the library
     *  interfaces required for the tests.  They are deliberately tiny and
     *  only implement the methods that LongWriter actually uses.
     *--------------------------------------------------------------------*/
    private static class SimpleWriteOptions implements WriteOptions {
        private final boolean writeLongsAsStrings;

        SimpleWriteOptions(boolean writeLongsAsStrings) {
            this.writeLongsAsStrings = writeLongsAsStrings;
        }

        @Override
        public boolean isWriteLongsAsStrings() {
            return writeLongsAsStrings;
        }
    }

    private static class SimpleWriterContext implements WriterContext {
        private final WriteOptions options;

        SimpleWriterContext(WriteOptions options) {
            this.options = options;
        }

        @Override
        public WriteOptions getWriteOptions() {
            return options;
        }

        // The following methods are not used by LongWriter; they are stubbed.
        @Override
        public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
            // no‑op
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // no‑op
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            return Collections.emptyMap();
        }
    }

    /**--------------------------------------------------------------------
     *  A Writer that deliberately throws IOException on any write call.
     *  Used to verify that LongWriter propagates IOExceptions.
     *--------------------------------------------------------------------*/
    private static class FailingWriter extends Writer {
        @Override
        public void write(char[] cbuf, int off, int len) throws IOException {
            throw new IOException("forced failure");
        }

        @Override
        public void flush() throws IOException {
            // no‑op
        }

        @Override
        public void close() throws IOException {
            // no‑op
        }
    }

    /**--------------------------------------------------------------------
     *  1️⃣ Basic functionality – option enabled (write as quoted string)
     *--------------------------------------------------------------------*/
    @Test
    public void testWritePrimitiveFormWritesStringWhenOptionEnabled() throws IOException {
        LongWriter writer = new LongWriter();
        Writer output = new StringWriter();
        WriterContext context = new SimpleWriterContext(new SimpleWriteOptions(true));

        writer.writePrimitiveForm(123L, output, context);
        assertEquals("\"123\"", output.toString());
    }

    /**--------------------------------------------------------------------
     *  2️⃣ Basic functionality – option disabled (plain numeric output)
     *--------------------------------------------------------------------*/
    @Test
    public void testWritePrimitiveFormWritesNumberWhenOptionDisabled() throws IOException {
        LongWriter writer = new LongWriter();
        Writer output = new StringWriter();
        WriterContext context = new SimpleWriterContext(new SimpleWriteOptions(false));

        writer.writePrimitiveForm(456L, output, context);
        assertEquals("456", output.toString());
    }

    /**--------------------------------------------------------------------
     *  3️⃣ Edge values – Long.MIN_VALUE and Long.MAX_VALUE
     *--------------------------------------------------------------------*/
    @Test
    public void testWritePrimitiveFormWithMinAndMaxValues() throws IOException {
        LongWriter writer = new LongWriter();

        // Max value, option disabled
        Writer outMax = new StringWriter();
        WriterContext ctx = new SimpleWriterContext(new SimpleWriteOptions(false));
        writer.writePrimitiveForm(Long.MAX_VALUE, outMax, ctx);
        assertEquals(Long.toString(Long.MAX_VALUE), outMax.toString());

        // Min value, option enabled (quoted)
        Writer outMin = new StringWriter();
        ctx = new SimpleWriterContext(new SimpleWriteOptions(true));
        writer.writePrimitiveForm(Long.MIN_VALUE, outMin, ctx);
        assertEquals("\"" + Long.MIN_VALUE + "\"", outMin.toString());
    }

    /**--------------------------------------------------------------------
     *  4️⃣ Null argument – should throw NullPointerException because of
     *      the cast (long) o inside the method.
     *--------------------------------------------------------------------*/
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveFormNullObjectThrowsNPE() throws IOException {
        LongWriter writer = new LongWriter();
        Writer output = new StringWriter();
        WriterContext context = new SimpleWriterContext(new SimpleWriteOptions(false));

        writer.writePrimitiveForm(null, output, context);
    }

    /**--------------------------------------------------------------------
     *  5️⃣ Wrong type – passing an Integer (or any non‑Long) should cause
     *      a ClassCastException when the method attempts to cast.
     *--------------------------------------------------------------------*/
    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveFormNonLongThrowsClassCastException() throws IOException {
        LongWriter writer = new LongWriter();
        Writer output = new StringWriter();
        WriterContext context = new SimpleWriterContext(new SimpleWriteOptions(false));

        writer.writePrimitiveForm(Integer.valueOf(10), output, context);
    }

    /**--------------------------------------------------------------------
     *  6️⃣ IOException propagation – ensure that an IOException from the
     *      underlying Writer bubbles up unchanged.
     *--------------------------------------------------------------------*/
    @Test(expected = IOException.class)
    public void testWritePrimitiveFormIOExceptionPropagation() throws IOException {
        LongWriter writer = new LongWriter();
        Writer failingWriter = new FailingWriter();
        WriterContext context = new SimpleWriterContext(new SimpleWriteOptions(false));

        writer.writePrimitiveForm(42L, failingWriter, context);
    }
}
