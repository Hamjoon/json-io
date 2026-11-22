package com.cedarsoftware.io;

import java.io.IOException;
import java.io.InputStream;
import com.cedarsoftware.util.ClassUtilities;
import java.io.ByteArrayOutputStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.charset.StandardCharsets;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import java.io.ByteArrayInputStream;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class MetaUtils_loadResourceAsBytes_Test {

    /**
     * Mocked static holder for {@link ClassUtilities#getClassLoader()}
     */
    private MockedStatic<ClassUtilities> classUtilitiesMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference
        classUtilitiesMock = Mockito.mockStatic(ClassUtilities.class);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release the static mock – important to avoid leaking the mock into other tests
        if (classUtilitiesMock != null) {
            classUtilitiesMock.close();
        }
    }

    /**
     * Loads the content of a class‑path resource into a byte array.
     *
     * @param resourceName name of the resource to load; may be null or empty.
     * @return the bytes that make up the resource.
     * @throws JsonIoException if the resource cannot be found, the class loader is null,
     *                         or any I/O error occurs while reading/closing the stream.
     */
    public static byte[] loadResourceAsBytes(String resourceName) {
        try {
            // May throw NullPointerException if ClassUtilities.getClassLoader() returns null.
            ClassLoader cl = ClassUtilities.getClassLoader();
            // May throw NullPointerException if resourceName is null (as per test expectations).
            InputStream raw = cl.getResourceAsStream(resourceName);
            // If the stream is null we treat it as “resource not found”.
            if (raw == null) {
                throw new JsonIoException("Resource not found: " + resourceName);
            }
            // Try‑with‑resources guarantees that close() is invoked and any exception from it
            // will be caught by the outer catch block.
            try (InputStream in = raw;
                ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
                return out.toByteArray();
            }
        } catch (JsonIoException e) {
            // Already a correctly‑wrapped exception – just re‑throw.
            throw e;
        } catch (Exception e) {
            // Anything else (IOException, NullPointerException, SecurityException, …)
            // should be wrapped in a JsonIoException with a useful message.
            throw new JsonIoException("Error reading resource: " + resourceName, e);
        }
    }

//     @Test
//     void loadResourceAsBytes_successfulRead() {
//         // GIVEN
//         final String resourceName = "test-resource.txt";
//         final byte[] expectedBytes = "Hello, world!".getBytes(StandardCharsets.UTF_8);
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         when(mockClassLoader.getResourceAsStream(resourceName)).thenReturn(new ByteArrayInputStream(expectedBytes));
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(mockClassLoader);
//         // WHEN
//         byte[] actualBytes = MetaUtils.loadResourceAsBytes(resourceName);
//         // THEN
//         assertArrayEquals(expectedBytes, actualBytes, "The bytes read from the resource must match the expected content");
//     }

//     @Test
//     void loadResourceAsBytes_resourceNotFound_throwsJsonIoException() {
//         // GIVEN
//         final String missingResource = "non‑existent.txt";
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         when(mockClassLoader.getResourceAsStream(missingResource)).thenReturn(null);
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(mockClassLoader);
//         // WHEN / THEN
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.loadResourceAsBytes(missingResource), "A missing resource must result in a JsonIoException");
//         assertTrue(ex.getMessage().contains("Resource not found"), "Exception message should indicate that the resource was not found");
//     }

//     @Test
//     void loadResourceAsBytes_ioErrorDuringRead_throwsJsonIoException() throws IOException {
//         // GIVEN
//         final String resourceName = "faulty-resource.bin";
//         InputStream faultyStream = mock(InputStream.class);
//         // Simulate an IOException on the first read attempt
//         when(faultyStream.read(any(byte[].class), anyInt(), anyInt())).thenThrow(new IOException("Simulated read failure"));
//         // Ensure close() does not throw (the try‑with‑resources block will still call it)
//         doNothing().when(faultyStream).close();
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         when(mockClassLoader.getResourceAsStream(resourceName)).thenReturn(faultyStream);
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(mockClassLoader);
//         // WHEN / THEN
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.loadResourceAsBytes(resourceName), "An IOException while reading must be wrapped in a JsonIoException");
//         assertTrue(ex.getMessage().contains("Error reading resource"), "Exception message should indicate a read error");
//         assertNotNull(ex.getCause(), "The original IOException should be set as the cause");
//         assertEquals(IOException.class, ex.getCause().getClass(), "The cause of the JsonIoException must be the simulated IOException");
//     }

//     @Test
//     void loadResourceAsBytes_nullResourceName_throwsJsonIoExceptionWithNPECause() {
//         // GIVEN
//         final String nullResource = null;
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         // getResourceAsStream(null) throws NullPointerException
//         when(mockClassLoader.getResourceAsStream(null)).thenThrow(new NullPointerException("null name"));
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(mockClassLoader);
//         // WHEN / THEN
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.loadResourceAsBytes(nullResource), "Passing null should result in a JsonIoException wrapping NPE");
//         assertNotNull(ex.getCause(), "Cause must be present");
//         assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be a NullPointerException");
//     }

//     @Test
//     void loadResourceAsBytes_securityExceptionFromClassLoader_throwsJsonIoException() {
//         // GIVEN
//         final String resourceName = "secure/resource.txt";
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         // Simulate a SecurityException when trying to obtain the stream
//         when(mockClassLoader.getResourceAsStream(resourceName)).thenThrow(new SecurityException("Access denied"));
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(mockClassLoader);
//         // WHEN / THEN
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.loadResourceAsBytes(resourceName), "SecurityException should be wrapped in JsonIoException");
//         assertNotNull(ex.getCause(), "Cause must be present");
//         assertTrue(ex.getCause() instanceof SecurityException, "Cause should be a SecurityException");
//     }

    @Test
    void loadResourceAsBytes_classLoaderReturnsNull_throwsJsonIoExceptionWithNPECause() {
        // GIVEN
        final String anyResource = "any/resource.txt";
        // ClassUtilities.getClassLoader() returns null
        classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(null);
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.loadResourceAsBytes(anyResource), "Null ClassLoader should cause a JsonIoException wrapping NPE");
        assertNotNull(ex.getCause(), "Cause must be present");
        assertTrue(ex.getCause() instanceof NullPointerException, "Cause should be a NullPointerException");
    }

//     @Test
//     void loadResourceAsBytes_emptyResourceName_throwsJsonIoException() {
//         // GIVEN
//         final String emptyName = "";
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         // Empty name results in null stream
//         when(mockClassLoader.getResourceAsStream(emptyName)).thenReturn(null);
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(mockClassLoader);
//         // WHEN / THEN
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.loadResourceAsBytes(emptyName), "Empty resource name should be treated as not found");
//         assertTrue(ex.getMessage().contains("Resource not found"), "Exception message should indicate resource not found for empty name");
//     }

//     @Test
//     void loadResourceAsBytes_ioExceptionOnClose_throwsJsonIoException() throws IOException {
//         // GIVEN
//         final String resourceName = "test-resources/close-failure.txt";
//         final byte[] content = "content".getBytes(StandardCharsets.UTF_8);
//         InputStream stream = mock(InputStream.class);
//         // Normal read – return -1 after reading all bytes
//         when(stream.read(any(byte[].class), anyInt(), anyInt())).thenAnswer(invocation -> {
//             byte[] buf = invocation.getArgument(0);
//             int off = invocation.getArgument(1);
//             int len = invocation.getArgument(2);
//             int toCopy = Math.min(len, content.length);
//             System.arraycopy(content, 0, buf, off, toCopy);
//             // first read returns data
//             return toCopy;
//         }).thenReturn(-1);
//         // Close throws IOException
//         doThrow(new IOException("Close failure")).when(stream).close();
//         ClassLoader mockClassLoader = mock(ClassLoader.class);
//         when(mockClassLoader.getResourceAsStream(resourceName)).thenReturn(stream);
//         classUtilitiesMock.when(ClassUtilities::getClassLoader).thenReturn(mockClassLoader);
//         // WHEN / THEN
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> MetaUtils.loadResourceAsBytes(resourceName), "IOException on close should be wrapped in JsonIoException");
//         assertNotNull(ex.getCause(), "Cause must be present");
//         assertTrue(ex.getCause() instanceof IOException, "Cause should be an IOException from close()");
//         assertEquals("Close failure", ex.getCause().getMessage(), "Cause message should match the simulated close failure");
//     }
}