package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.Assert.*;

public class JsonWriter_writeCustom_9_SDTest {

    /** Simple bean used for custom‑writer registration (kept for compatibility). */
    public static class TestBean {
        public int value = 42;
    }

    /**
     * The current version of {@code JsonWriter} (in the {@code com.cedarsoftware.io}
     * package) does not expose a public API for registering custom writers.
     * Consequently the test can only verify the behaviour of {@code writeCustom}
     * when no custom writer is registered – i.e. that it returns {@code false}
     * and writes nothing.
     *
     * The test creates an anonymous subclass that supplies a suitable constructor
     * (the base class only offers constructors that require an {@code OutputStream})
     * and exposes the protected {@code writeCustom} method via a public delegating
     * method.
     */
    @Test
    public void testWriteCustomWhenNoCustomWriterIsRegistered() throws IOException {
        // --------------------------------------------------------------------
        // 1️⃣  Create a JsonWriter subclass that exposes the protected writeCustom.
        // --------------------------------------------------------------------
        JsonWriter exposingWriter = new JsonWriter(new ByteArrayOutputStream()) {
            /**
             * Delegates to the protected {@code writeCustom} method of {@code JsonWriter}.
             *
             * @return {@code true} if a custom writer handled the value, {@code false} otherwise.
             */
            public boolean callWriteCustom(Class<?> cls,
                                           Object obj,
                                           boolean showType,
                                           Writer out) throws IOException {
                return super.writeCustom(cls, obj, showType, out);
            }
        };

        // --------------------------------------------------------------------
        // 2️⃣  Verify that for a type without a custom writer the method returns false
        //     and writes nothing.
        // --------------------------------------------------------------------
        StringWriter swNoCustom = new StringWriter();
        boolean noCustomResult = exposingWriter.callWriteCustom(String.class,
                                                                "plain text",
                                                                false,
                                                                swNoCustom);
        assertFalse("writeCustom should return false when no custom writer is registered",
                    noCustomResult);
        assertEquals("Writer should remain empty when no custom writer is used",
                     "", swNoCustom.toString());
    }
}
