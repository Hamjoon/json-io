package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class LongWriterTest {

    /** -----------------------------------------------------------------------
     *  Helper implementation of WriterContext used only for the unit‑tests.
     *  It provides the minimal behaviour required by LongWriter:
     *   – a WriteOptions instance that can be configured to write longs as strings
     *   – no‑op implementations of the other methods.
     *  ----------------------------------------------------------------------- */
    private static class SimpleWriterContext implements WriterContext {
        private final WriteOptions options;

        SimpleWriterContext(WriteOptions options) {
            this.options = options;
        }

        @Override
        public WriteOptions getWriteOptions() {
            return options;
        }

        @Override
        public void writeObject(Object obj, boolean showType, boolean bodyOnly) throws IOException {
            // not used in these tests
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            // not used in these tests
        }

        @Override
        public Map<Object, Long> getObjsReferenced() {
            return Collections.emptyMap(); // not used in these tests
        }
    }

    /** -----------------------------------------------------------------------
     *  1. Public methods of LongWriter (including inherited ones)
     *  ----------------------------------------------------------------------- */
    // Inherited from Writers.PrimitiveTypeWriter
    // public String getKey()
    // public void write(Object obj, boolean showType, Writer output, WriterContext context) throws IOException
    // public boolean hasPrimitiveForm(WriterContext writerContext)

    // Declared in LongWriter
    // public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException

    /** -----------------------------------------------------------------------
     *  2. Basic test – writePrimitiveForm when the option *is not* to write longs as strings.
     *  Expected output: the plain decimal representation of the long value.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testWritePrimitiveFormWritesPlainNumber() throws IOException {
        LongWriter writer = new LongWriter();

        WriteOptions options = new WriteOptions();               // default: write as number
        WriterContext ctx = new SimpleWriterContext(options);
        StringWriter out = new StringWriter();

        Long value = 123456789L;
        writer.writePrimitiveForm(value, out, ctx);

        assertEquals("123456789", out.toString());
    }

    /** -----------------------------------------------------------------------
     *  3. Basic test – writePrimitiveForm when the option *is* to write longs as strings.
     *  Expected output: the long value surrounded by double quotes.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testWritePrimitiveFormWritesQuotedString() throws IOException {
        LongWriter writer = new LongWriter();

        WriteOptions options = new WriteOptions();
        options.setWriteLongsAsStrings(true);                    // enable string output
        WriterContext ctx = new SimpleWriterContext(options);
        StringWriter out = new StringWriter();

        Long value = -42L;
        writer.writePrimitiveForm(value, out, ctx);

        assertEquals("\"-42\"", out.toString());
    }

    /** -----------------------------------------------------------------------
     *  4. Edge case – passing a null reference as the object to write.
     *  Expected behaviour: a NullPointerException is thrown because the method
     *  attempts to cast the argument to (long) before any null‑check.
     *  ----------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testWritePrimitiveFormNullObjectThrowsNPE() throws IOException {
        LongWriter writer = new LongWriter();

        WriteOptions options = new WriteOptions();               // any option works
        WriterContext ctx = new SimpleWriterContext(options);
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(null, out, ctx);
    }

    /** -----------------------------------------------------------------------
     *  5. Edge case – passing an object that is not a Long (e.g., Integer).
     *  Expected behaviour: a ClassCastException is thrown when the cast to (long) fails.
     *  ----------------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveFormNonLongObjectThrowsClassCastException() throws IOException {
        LongWriter writer = new LongWriter();

        WriteOptions options = new WriteOptions();
        WriterContext ctx = new SimpleWriterContext(options);
        StringWriter out = new StringWriter();

        Integer notALong = 100;   // not a Long instance
        writer.writePrimitiveForm(notALong, out, ctx);
    }

    /** -----------------------------------------------------------------------
     *  6. Additional sanity check – verify that the inherited hasPrimitiveForm()
     *     method returns true (the PrimitiveTypeWriter implementation marks that it
     *     does have a primitive form).  The exact contract is not public, but the
     *     default implementation in the library returns true for primitive types.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testHasPrimitiveFormReturnsTrue() throws IOException {
        LongWriter writer = new LongWriter();

        WriteOptions options = new WriteOptions();
        WriterContext ctx = new SimpleWriterContext(options);

        // The method is defined in the superclass; we just ensure it does not throw.
        assertTrue(writer.hasPrimitiveForm(ctx));
    }

    /** -----------------------------------------------------------------------
     *  7. Additional sanity check – ensure getKey() returns null (the default
     *     implementation in PrimitiveTypeWriter returns null).  This is not part
     *     of the core functional contract but helps to document the current
     *     behaviour.
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetKeyReturnsNull() {
        LongWriter writer = new LongWriter();
        assertNull(writer.getKey());
    }
}
