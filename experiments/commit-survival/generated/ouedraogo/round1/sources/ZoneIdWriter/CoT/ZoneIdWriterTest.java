package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.Writers;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.time.ZoneId;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ZoneIdWriterTest {

    // ----------------------------------------------------------------------
    // List of public methods in ZoneIdWriter (including inherited ones)
    // ----------------------------------------------------------------------
    // 1. public String extractString(Object o)
    // 2. public void writePrimitiveForm(Object o, Writer output, WriterContext writerContext) throws IOException
    // ----------------------------------------------------------------------


    /**
     * Basic test for {@link ZoneIdWriter#extractString(Object)}.
     * Verifies that the correct ZoneId string is returned.
     */
    @Test
    public void testExtractStringReturnsZoneId() {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId zone = ZoneId.of("America/New_York");
        String result = writer.extractString(zone);
        assertEquals("America/New_York", result);
    }

    /**
     * Edge‑case test for {@link ZoneIdWriter#extractString(Object)} when a null
     * argument is supplied. The method casts the argument to {@code ZoneId},
     * so a {@code NullPointerException} is expected.
     */
    @Test(expected = NullPointerException.class)
    public void testExtractStringNullArgument() {
        ZoneIdWriter writer = new ZoneIdWriter();
        writer.extractString(null); // should throw NPE
    }

    /**
     * Edge‑case test for {@link ZoneIdWriter#extractString(Object)} when the
     * supplied object is not a {@code ZoneId}. A {@code ClassCastException}
     * is expected because the implementation performs an unchecked cast.
     */
    @Test(expected = ClassCastException.class)
    public void testExtractStringWrongType() {
        ZoneIdWriter writer = new ZoneIdWriter();
        writer.extractString("not a ZoneId"); // should throw CCE
    }

    /**
     * Basic test for {@link ZoneIdWriter#writePrimitiveForm(Object, Writer, WriterContext)}.
     * The test verifies that the method writes a non‑empty representation of the
     * supplied {@code ZoneId} to the supplied {@code Writer} and does not throw.
     */
    @Test
    public void testWritePrimitiveFormWritesSomething() throws IOException {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId zone = ZoneId.of("Europe/Paris");
        StringWriter out = new StringWriter();
        WriterContext ctx = Mockito.mock(WriterContext.class);

        // The method is declared to throw IOException, so we let the test fail
        // if an unexpected exception is thrown.
        writer.writePrimitiveForm(zone, out, ctx);

        String written = out.toString();
        // The exact format is defined in PrimitiveUtf8StringWriter; we only
        // assert that something was written and that it contains the zone id.
        assertThat(written, not(isEmptyOrNullString()));
        assertThat(written, containsString("Europe/Paris"));
    }

    /**
     * Edge‑case test for {@link ZoneIdWriter#writePrimitiveForm(Object, Writer, WriterContext)}
     * when the supplied object is {@code null}. The expected behaviour (according
     * to the implementation in the superclass) is to throw a {@code NullPointerException}
     * or an {@code IOException}. We assert that an exception is thrown.
     */
    @Test
    public void testWritePrimitiveFormNullObject() {
        ZoneIdWriter writer = new ZoneIdWriter();
        StringWriter out = new StringWriter();
        WriterContext ctx = Mockito.mock(WriterContext.class);

        try {
            writer.writePrimitiveForm(null, out, ctx);
            fail("Expected an exception when writing a null object");
        } catch (Exception e) {
            // Accept either NPE or IOException – both are reasonable outcomes.
            assertTrue(e instanceof NullPointerException || e instanceof IOException);
        }
    }

    /**
     * Edge‑case test for {@link ZoneIdWriter#writePrimitiveForm(Object, Writer, WriterContext)}
     * when the supplied {@code Writer} is {@code null}. An exception should be thrown.
     */
    @Test
    public void testWritePrimitiveFormNullWriter() {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId zone = ZoneId.of("UTC");
        WriterContext ctx = Mockito.mock(WriterContext.class);

        try {
            writer.writePrimitiveForm(zone, null, ctx);
            fail("Expected an exception when Writer is null");
        } catch (Exception e) {
            // The concrete implementation may throw NPE or IOException.
            assertTrue(e instanceof NullPointerException || e instanceof IOException);
        }
    }

    /**
     * Edge‑case test for {@link ZoneIdWriter#writePrimitiveForm(Object, Writer, WriterContext)}
     * when the supplied {@code WriterContext} is {@code null}. The method should still
     * write the value (or at least not crash with an unchecked NPE inside the writer
     * implementation). We verify that no exception propagates.
     */
    @Test
    public void testWritePrimitiveFormNullContext() throws IOException {
        ZoneIdWriter writer = new ZoneIdWriter();
        ZoneId zone = ZoneId.of("Asia/Tokyo");
        StringWriter out = new StringWriter();

        // Passing null as WriterContext – if the implementation tolerates it,
        // the test will succeed; otherwise an exception will be thrown and the test
        // will fail, indicating a missing null‑safety check.
        writer.writePrimitiveForm(zone, out, null);

        String written = out.toString();
        assertThat(written, not(isEmptyOrNullString()));
        assertThat(written, containsString("Asia/Tokyo"));
    }
}
