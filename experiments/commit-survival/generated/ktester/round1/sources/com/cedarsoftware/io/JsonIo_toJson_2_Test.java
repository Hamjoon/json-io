package com.cedarsoftware.io;

// @ExtendWith(MockitoExtension.class)
class JsonIo_toJson_2_Test extends RuntimeException {

    /**
     * Re‑used output stream for the tests that need it.
     */
//     private ByteArrayOutputStream baos;

    /**
     * Simple source object that can be serialised to JSON.
     */
    private String source;

    /**
     * WriteOptions instance that can be customised per test.
     */
    private WriteOptions writeOptions;

    /**
     * An {@link OutputStream} that throws an {@link IOException} on any write operation.
     */
//     private static class FailingOutputStream extends OutputStream {

//         @Override
//         public void write(int b) throws IOException {
//             throw new IOException("write failure");
//         }

//         @Override
//         public void write(byte[] b, int off, int len) throws IOException {
//             throw new IOException("write failure");
//         }
    }

    /**
     * An {@link OutputStream} that succeeds on write but throws an {@link IOException}
     * when {@link #close()} is invoked.
     */
//     private static class CloseFailingOutputStream extends OutputStream {

//         @Override
//         public void write(int b) {
//             // No-op – writing succeeds.
//         }

//         @Override
//         public void close() throws IOException {
//             throw new IOException("close failure");
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
//         baos = new ByteArrayOutputStream();
        source = "Hello, json‑io!";
        // Start from the library‑provided defaults.
        writeOptions = WriteOptionsBuilder.getDefaultWriteOptions();
    }

//     @AfterEach
//     void teardownAfterEach() throws IOException {
        // Ensure the stream is closed after each test to avoid resource leaks.
        baos.close();
    }

//     @Test
//     @DisplayName("toJson throws when OutputStream is null")
//     void toJson_nullOutputStream_throws() {
//         OutputStream nullOut = null;
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> JsonIo.toJson(nullOut, source, writeOptions));
//         assertTrue(ex.getMessage().contains("OutputStream cannot be null"));
//     }

//     @Test
//     @DisplayName("toJson uses default WriteOptions when null is supplied")
//     void toJson_nullWriteOptions_usesDefault() {
//         // Act – pass null for WriteOptions
//         JsonIo.toJson(baos, source, null);
//         // The default options do *not* close the stream, so we can still write to it.
//         assertDoesNotThrow(() -> baos.write("extra".getBytes()));
//         // Verify that the JSON produced matches the overload that returns a String.
//         String expectedJson = JsonIo.toJson(source, WriteOptionsBuilder.getDefaultWriteOptions());
//         String actualJson = baos.toString();
//         assertEquals(expectedJson, actualJson);
//     }

//     @Test
//     @DisplayName("toJson closes the stream when closeStream flag is true")
//     void toJson_closeStreamFlag_closesStream() throws IOException {
//         // Arrange – enable close‑on‑finish
//         writeOptions = new WriteOptionsBuilder().closeStream(true).build();
//         // Act
//         JsonIo.toJson(baos, source, writeOptions);
//         // Assert – further writes should fail with an IOException
//         IOException ioException = assertThrows(IOException.class, () -> baos.write('x'));
//         // The exact message is implementation dependent; we only need to know it failed.
//         assertNotNull(ioException);
//     }

//     @Test
//     @DisplayName("toJson produces correct JSON for a simple object")
//     void toJson_producesCorrectJson() {
//         // Act
//         JsonIo.toJson(baos, source, writeOptions);
//         // Expected JSON using the String‑returning overload (which is known to work)
//         String expected = JsonIo.toJson(source, writeOptions);
//         String actual = baos.toString();
//         assertEquals(expected, actual);
//     }

//     @Test
//     @DisplayName("toJson wraps IOException from OutputStream.write in JsonIoException")
//     void toJson_outputStreamWriteIOException_wrapped() {
//         OutputStream failingOut = new FailingOutputStream();
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(failingOut, "test", null));
//         // Verify the outer exception message
//         assertTrue(ex.getMessage().contains("Unable to convert object and send in JSON format to OutputStream."));
//         // Verify the cause is the original IOException
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof IOException);
//         assertEquals("write failure", ex.getCause().getMessage());
//     }

//     @Test
//     @DisplayName("toJson propagates IOException from OutputStream.close when closeStream is true")
//     void toJson_closeStreamIOException_propagates() {
//         // Build options that request the stream to be closed after writing
//         WriteOptions opts = new WriteOptionsBuilder().closeStream(true).build();
//         OutputStream closeFailingOut = new CloseFailingOutputStream();
//         // The write itself succeeds; the failure occurs during the finally‑block close().
//         IOException ex = assertThrows(IOException.class, () -> JsonIo.toJson(closeFailingOut, "any", opts));
//         assertEquals("close failure", ex.getMessage());
//     }
}