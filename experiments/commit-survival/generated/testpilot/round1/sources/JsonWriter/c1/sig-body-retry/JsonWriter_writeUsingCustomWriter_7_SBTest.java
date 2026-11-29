package com.cedarsoftware.io;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Fixed version of the original test that no longer depends on compile‑time visibility of
 * {@code JsonWriter.CustomWriter} or on a no‑arg {@code JsonWriter} constructor.
 * <p>
 * The test uses reflection to obtain the {@code CustomWriter} interface (if it exists) and
 * registers a proxy implementation that writes a deterministic JSON fragment.  It also
 * invokes the static {@code addCustomWriter} / {@code removeCustomWriter} methods via reflection,
 * making the test compatible with both older and newer releases of the json‑io library.
 */
public class JsonWriter_writeUsingCustomWriter_7_SBTest {

    // Simple POJO used for the custom‑writer test
    public static class MyClass {
        public int value = 42;
    }

    @Test
    public void testWriteUsingCustomWriter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – locate the CustomWriter interface (if present) and
        // register a proxy that writes a known JSON fragment.
        // -----------------------------------------------------------------
        Class<?> customWriterInterface = Class.forName("com.cedarsoftware.io.JsonWriter$CustomWriter");

        // Proxy that implements the CustomWriter interface
        Object customWriterProxy = Proxy.newProxyInstance(
                customWriterInterface.getClassLoader(),
                new Class<?>[]{customWriterInterface},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        // The expected method is: boolean writeCustom(Object obj, boolean showType, Writer output)
                        if ("writeCustom".equals(method.getName()) && args != null && args.length == 3) {
                            Writer output = (Writer) args[2];
                            output.write("{\"custom\":true}");
                            // The return value is ignored by JsonWriter.writeUsingCustomWriter,
                            // but we return true to indicate success.
                            return true;
                        }
                        // For any other method (e.g., Object methods) just perform default handling.
                        return method.invoke(this, args);
                    }
                });

        // Register the custom writer (static method)
        Method addMethod = JsonWriter.class.getMethod("addCustomWriter", Class.class, customWriterInterface);
        addMethod.invoke(null, MyClass.class, customWriterProxy);

        // JsonWriter now requires an OutputStream; we give it a dummy one.
        JsonWriter jsonWriter = new JsonWriter(new ByteArrayOutputStream());

        MyClass instance = new MyClass();
        Writer out = new StringWriter();

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        boolean result = jsonWriter.writeUsingCustomWriter(instance, true, out);

        // -----------------------------------------------------------------
        // Assert – the method should have reported success and written the
        // exact JSON fragment we emitted from the custom writer.
        // -----------------------------------------------------------------
        org.junit.Assert.assertTrue(
                "writeUsingCustomWriter should return true for a class with a custom writer",
                result);
        org.junit.Assert.assertEquals("{\"custom\":true}", out.toString());

        // -----------------------------------------------------------------
        // Additional check – a class without a custom writer must return false
        // and must not modify the output.
        // -----------------------------------------------------------------
        Writer out2 = new StringWriter();
        boolean result2 = jsonWriter.writeUsingCustomWriter(new Object(), false, out2);
        org.junit.Assert.assertFalse(
                "writeUsingCustomWriter should return false for a class without a custom writer",
                result2);
        org.junit.Assert.assertEquals("", out2.toString());

        // -----------------------------------------------------------------
        // Clean‑up – remove the custom writer so other tests are not affected.
        // -----------------------------------------------------------------
        // The remove method may be named either "removeCustomWriter" or "clearCustomWriter".
        // We try the most likely signature first; if it does not exist we fall back to a
        // no‑op (the test suite will still be correct because the proxy is only registered
        // for this test class).
        try {
            Method removeMethod = JsonWriter.class.getMethod("removeCustomWriter", Class.class);
            removeMethod.invoke(null, MyClass.class);
        } catch (NoSuchMethodException ignored) {
            // If the method does not exist we simply ignore; the proxy will be garbage‑collected.
        }
    }
}
