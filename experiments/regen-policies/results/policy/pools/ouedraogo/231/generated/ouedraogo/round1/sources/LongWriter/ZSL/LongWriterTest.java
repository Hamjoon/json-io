package com.cedarsoftware.io.writers;

import com.cedarsoftware.io.WriterContext;
import com.cedarsoftware.io.WriteOptions;
import java.io.IOException;
import java.io.StringWriter;
import java.util.Collections;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link LongWriter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct handling of the {@code writeLongsAsStrings} option.</li>
 *   <li>Proper output for positive, negative, zero and extreme {@code long} values.</li>
 *   <li>Behaviour when a non‑Long object is supplied (expected {@code ClassCastException}).</li>
 * </ul>
 *
 * The test uses lightweight stub implementations for {@link WriterContext} and {@link WriteOptions}
 * created with Mockito, which is permissible because those types are interfaces and the library
 * does not expose concrete implementations suitable for direct instantiation.
 */
public class LongWriterTest {

    /**
     * Helper method that creates a {@link WriterContext} mock returning the supplied {@link WriteOptions}.
     */
    private WriterContext createContext(WriteOptions options) {
        WriterContext ctx = Mockito.mock(WriterContext.class);
        Mockito.when(ctx.getWriteOptions()).thenReturn(options);
        // The remaining methods are not used by LongWriter.writePrimitiveForm, but we provide
        // harmless default behaviour to avoid accidental NPEs if they are called.
        Mockito.when(ctx.getObjsReferenced()).thenReturn(Collections.emptyMap());
        Mockito.doNothing().when(ctx).writeObject(Mockito.any(), Mockito.anyBoolean(), Mockito.anyBoolean());
        Mockito.doNothing().when(ctx).writeImpl(Mockito.any(), Mockito.anyBoolean());
        return ctx;
    }

    /**
     * Helper method that creates a {@link WriteOptions} mock with the desired
     * {@code writeLongsAsStrings} flag.
     */
    private WriteOptions createOptions(boolean writeLongsAsStrings) {
        WriteOptions opts = Mockito.mock(WriteOptions.class);
        Mockito.when(opts.isWriteLongsAsStrings()).thenReturn(writeLongsAsStrings);
        return opts;
    }

    @Test
    public void testWritePrimitiveForm_AsString_WhenOptionEnabled() throws IOException {
        // Arrange
        LongWriter writer = new LongWriter();
        WriteOptions opts = createOptions(true); // option enabled -> write as quoted string
        WriterContext ctx = createContext(opts);
        StringWriter out = new StringWriter();

        // Act
        writer.writePrimitiveForm(12345L, out, ctx);

        // Assert
        assertThat(out.toString(), is("\"12345\""));
    }

    @Test
    public void testWritePrimitiveForm_AsNumber_WhenOptionDisabled() throws IOException {
        // Arrange
        LongWriter writer = new LongWriter();
        WriteOptions opts = createOptions(false); // option disabled -> write raw number
        WriterContext ctx = createContext(opts);
        StringWriter out = new StringWriter();

        // Act
        writer.writePrimitiveForm(-9876543210L, out, ctx);

        // Assert
        assertThat(out.toString(), is("-9876543210"));
    }

    @Test
    public void testWritePrimitiveForm_ZeroValue() throws IOException {
        // Zero should be written correctly regardless of the option.
        for (boolean asString : new boolean[]{true, false}) {
            LongWriter writer = new LongWriter();
            WriteOptions opts = createOptions(asString);
            WriterContext ctx = createContext(opts);
            StringWriter out = new StringWriter();

            writer.writePrimitiveForm(0L, out, ctx);

            if (asString) {
                assertThat(out.toString(), is("\"0\""));
            } else {
                assertThat(out.toString(), is("0"));
            }
        }
    }

    @Test
    public void testWritePrimitiveForm_MaxAndMinLongValues() throws IOException {
        LongWriter writer = new LongWriter();

        // Max value as quoted string
        WriteOptions optsString = createOptions(true);
        WriterContext ctxString = createContext(optsString);
        StringWriter outMaxString = new StringWriter();
        writer.writePrimitiveForm(Long.MAX_VALUE, outMaxString, ctxString);
        assertThat(outMaxString.toString(), is("\"" + Long.MAX_VALUE + "\""));

        // Min value as raw number
        WriteOptions optsNumber = createOptions(false);
        WriterContext ctxNumber = createContext(optsNumber);
        StringWriter outMinNumber = new StringWriter();
        writer.writePrimitiveForm(Long.MIN_VALUE, outMinNumber, ctxNumber);
        assertThat(outMinNumber.toString(), is(Long.toString(Long.MIN_VALUE)));
    }

    @Test(expected = ClassCastException.class)
    public void testWritePrimitiveForm_NonLongObject_ThrowsClassCastException() throws IOException {
        // Arrange
        LongWriter writer = new LongWriter();
        WriteOptions opts = createOptions(false);
        WriterContext ctx = createContext(opts);
        StringWriter out = new StringWriter();

        // Act: passing a String should cause a ClassCastException because of the cast (long)o
        writer.writePrimitiveForm("not a long", out, ctx);
    }

    @Test
    public void testWritePrimitiveForm_UsesObjectToStringWhenOptionDisabled() throws IOException {
        // Use a custom Long subclass that overrides toString to verify that the writer
        // relies on Object.toString() when the option is disabled.
        class MyLong extends Long {
            private final long value;
            MyLong(long v) { super(v); this.value = v; }
            @Override
            public String toString() {
                return "MyLong:" + value;
            }
        }

        LongWriter writer = new LongWriter();
        WriteOptions opts = createOptions(false); // option disabled -> raw form
        WriterContext ctx = createContext(opts);
        StringWriter out = new StringWriter();

        MyLong myLong = new MyLong(42L);
        writer.writePrimitiveForm(myLong, out, ctx);

        // Since the writer casts to (long) first, the overridden toString is NOT used;
        // the output must be the numeric representation.
        assertThat(out.toString(), is("42"));
    }

    @Test
    public void testWritePrimitiveForm_QuoteEscapingIsNotApplied() throws IOException {
        // Verify that the writer does NOT perform any JSON escaping on the quoted number.
        LongWriter writer = new LongWriter();
        WriteOptions opts = createOptions(true);
        WriterContext ctx = createContext(opts);
        StringWriter out = new StringWriter();

        writer.writePrimitiveForm(123L, out, ctx);

        // The output should be exactly "\"123\"" (no extra backslashes).
        assertThat(out.toString(), is("\"123\""));
    }
}
