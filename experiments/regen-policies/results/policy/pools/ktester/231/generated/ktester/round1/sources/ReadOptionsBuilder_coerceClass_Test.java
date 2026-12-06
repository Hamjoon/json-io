package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.any;
import com.cedarsoftware.util.ClassUtilities;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_coerceClass_Test {

    private ReadOptionsBuilder builder;

    /* --------------------------------------------------------------------- */
    static class SourceClass {
    }

    static class DestinationClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new ReadOptionsBuilder();
    }

    @Test
    void testCoerceClassWithValidClassName() {
        // Act
        ReadOptions options = builder.coerceClass(SourceClass.class.getName(), DestinationClass.class).build();
        // Assert – the mapping is present
        assertTrue(options.isClassCoerced(SourceClass.class), "SourceClass should be reported as coerced");
        assertSame(DestinationClass.class, options.getCoercedClass(SourceClass.class), "The coerced destination class should be DestinationClass");
    }

    @Test
    void testCoerceClassWithInvalidClassNameDoesNothing() {
        // Arrange
        String bogusClassName = "com.cedarsoftware.io.DoesNotExist";
        // Act
        ReadOptions options = builder.coerceClass(bogusClassName, DestinationClass.class).build();
        // Assert – nothing should be added to the coerced map
        assertFalse(options.isClassCoerced(SourceClass.class), "Unrelated class should not be coerced");
        // Additionally, the bogus name cannot be resolved, so the map stays empty.
        // No exception should be thrown and the builder remains usable.
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCoerceClassWithNullSourceClassNameThrowsException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> builder.coerceClass(null, DestinationClass.class), "Passing a null sourceClassName should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCoerceClassWithNullDestClassThrowsException() {
        // Mock ClassUtilities.forName to return a real class so that the
        // method reaches the put() call where the null destination is used.
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.forName("java.lang.String", any())).thenReturn(String.class);
            // Act & Assert
            assertThrows(NullPointerException.class, () -> builder.coerceClass("java.lang.String", null), "Passing a null destClass should result in NullPointerException");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testCoerceClassWhenClassLoaderThrowsSecurityException() {
        // Mock ClassUtilities.forName to throw SecurityException
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.forName("java.lang.String", any())).thenThrow(new SecurityException("Class loading denied"));
            // Act & Assert – the exception must propagate out of coerceClass
            SecurityException ex = assertThrows(SecurityException.class, () -> builder.coerceClass("java.lang.String", Integer.class), "SecurityException from ClassUtilities.forName should be propagated");
            assertEquals("Class loading denied", ex.getMessage());
        }
    }
}