package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.resolver.JsonReaderResolver;   // corrected import
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code JsonReader#toJavaObjects(JsonObject, Class<T>)} method.
 * The test creates a {@code JsonReader} instance via reflection, injects mocked
 * {@code JsonReaderResolver} and {@code ReadOptions}, and verifies that the method
 * delegates correctly, respects a {@code null} root class (using the type from
 * {@code JsonObject}), returns the object supplied by the resolver and always
 * calls {@code resolver.cleanup()}.
 */
public class JsonReader_toJavaObjects_3_SBDTest {

    /** Simple bean used for the test. */
    public static class MyBean {
        private final String value;
        public MyBean(String value) { this.value = value; }
        public String getValue() { return value; }
        @Override public boolean equals(Object o) {
            return (o instanceof MyBean) && ((MyBean)o).value.equals(this.value);
        }
        @Override public int hashCode() { return value.hashCode(); }
    }

    @Test
    public void testToJavaObjects() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create mocks and the JsonReader instance
        // --------------------------------------------------------------------
        // Mock JsonObject – it will report its Java type when asked
        JsonObject rootObj = Mockito.mock(JsonObject.class);
        Mockito.when(rootObj.getJavaType()).thenReturn((Class<?>) MyBean.class);

        // Mock resolver – it will return a pre‑created bean instance
        JsonReaderResolver resolverMock = Mockito.mock(JsonReaderResolver.class);
        MyBean expectedBean = new MyBean("test-value");
        Mockito.when(resolverMock.toJavaObjects(rootObj, MyBean.class)).thenReturn(expectedBean);

        // Mock readOptions – we do not want the stream to be closed
        ReadOptions readOptionsMock = Mockito.mock(ReadOptions.class);
        Mockito.when(readOptionsMock.isCloseStream()).thenReturn(false);

        // Create a JsonReader instance via reflection (constructor takes InputStream)
        JsonReader reader = (JsonReader) JsonReader.class
                .getDeclaredConstructor(java.io.InputStream.class)
                .newInstance((java.io.InputStream) null);

        // Inject the mocked fields (they are private in JsonReader)
        java.lang.reflect.Field resolverField = JsonReader.class.getDeclaredField("resolver");
        resolverField.setAccessible(true);
        resolverField.set(reader, resolverMock);

        java.lang.reflect.Field readOptionsField = JsonReader.class.getDeclaredField("readOptions");
        readOptionsField.setAccessible(true);
        readOptionsField.set(reader, readOptionsMock);

        // --------------------------------------------------------------------
        // Act – invoke the protected method via reflection
        // --------------------------------------------------------------------
        java.lang.reflect.Method toJavaObjectsMethod = JsonReader.class
                .getDeclaredMethod("toJavaObjects", JsonObject.class, Class.class);
        toJavaObjectsMethod.setAccessible(true);

        // 1) Call with a null root class – the method should use rootObj.getJavaType()
        Object resultWithNullRoot = toJavaObjectsMethod.invoke(reader, rootObj, (Class<?>) null);
        // 2) Call with an explicit root class – the method should use the supplied class
        Object resultWithExplicitRoot = toJavaObjectsMethod.invoke(reader, rootObj, MyBean.class);

        // --------------------------------------------------------------------
        // Assert – verify correct delegation and cleanup
        // --------------------------------------------------------------------
        assertThat(resultWithNullRoot, is(expectedBean));
        assertThat(resultWithExplicitRoot, is(expectedBean));

        // Verify that the resolver was asked exactly twice (once per call)
        Mockito.verify(resolverMock, Mockito.times(2))
                .toJavaObjects(rootObj, MyBean.class);

        // Verify that cleanup() is called after each invocation
        Mockito.verify(resolverMock, Mockito.times(2)).cleanup();

        // Ensure no attempt was made to close the stream (readOptions.isCloseStream() == false)
        // The ReadOptions interface does not expose a close() method, so we only verify
        // that isCloseStream() was queried (the default behaviour of JsonReader respects it).
        Mockito.verify(readOptionsMock, Mockito.atLeastOnce()).isCloseStream();
    }
}
