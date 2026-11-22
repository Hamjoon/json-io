package com.cedarsoftware.io.reflect;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class Injector_getUniqueFieldName_Test {

    // Mocks for dependencies required by the public Injector constructor
    @Mock
    private Field mockField;

    @Mock
    private MethodHandle mockMethodHandle;

    // The instance under test
    private Injector injector;

    // Test data
    private static final String UNIQUE_FIELD_NAME = "myUniqueField";

    private static final String DISPLAY_NAME = "myDisplayName";

    /**
     * Simple class used only to obtain a real {@link Field} instance via reflection.
     */
    private static class TestHelper {

        // the field we will reflect on
        public String sample;
    }

    @BeforeEach
    void setupBeforeEach() {
        // The public constructor of Injector is:
        // Injector(Field field, MethodHandle handle, String uniqueFieldName, String displayName)
        // Using the mocked Field and MethodHandle we can create a real Injector instance.
        injector = new Injector(mockField, mockMethodHandle, UNIQUE_FIELD_NAME, DISPLAY_NAME);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to aid GC; not strictly required.
        injector = null;
    }

    /**
     * Returns the {@code Field} object for {@link TestHelper#sample}.
     */
    private static Field sampleField() throws NoSuchFieldException {
        return TestHelper.class.getDeclaredField("sample");
    }

    private static Stream<Arguments> provideTwoArgFactoryCases() throws Exception {
        Field sample = sampleField();
        return Stream.of(// non‑empty string
        arguments(sample, "myUniqueName", "myUniqueName"), // empty string – must be preserved
        arguments(sample, "", ""), // null – must be preserved (no guard clause)
        arguments(sample, null, null), // null field with non‑null name
        arguments(null, "nullFieldName", "nullFieldName"), // null field with null name
        arguments(null, null, null), // Unicode / special characters
        arguments(sample, "αβγ_Δεζ-123!@#", "αβγ_Δεζ-123!@#"), // leading / trailing spaces
        arguments(sample, "   leadingAndTrailingSpaces   ", "   leadingAndTrailingSpaces   "));
    }

    private static Stream<Arguments> provideThreeArgFactoryCases() throws Exception {
        Field sample = sampleField();
        return Stream.of(// normal case
        arguments(sample, "setterMethod", "overloadName", "overloadName"), // empty string
        arguments(sample, "setValue", "", ""), // null unique name
        arguments(sample, "setValue", null, null), // null field with non‑null name
        arguments(null, "anyMethod", "nullFieldName", "nullFieldName"), // null field with null name
        arguments(null, "anyMethod", null, null), // Unicode / special characters
        arguments(sample, "anyMethod", "αβγ_Δεζ-123!@#", "αβγ_Δεζ-123!@#"), // Leading/trailing spaces
        arguments(sample, "anyMethod", "   leadingAndTrailingSpaces   ", "   leadingAndTrailingSpaces   "));
    }

    @Test
    void getUniqueFieldName_returnsValueProvidedInConstructor() {
        // Given: injector created in @BeforeEach with UNIQUE_FIELD_NAME
        // When
        String result = injector.getUniqueFieldName();
        // Then
        assertEquals(UNIQUE_FIELD_NAME, result, "Injector#getUniqueFieldName should return the unique field name supplied to the constructor");
    }

    @Test
    void getUniqueFieldName_isIndependentOfDisplayNameOrField() {
        // Given a different display name and a different mock field
        Field anotherMockField = mock(Field.class);
        MethodHandle anotherMockHandle = mock(MethodHandle.class);
        String anotherUniqueName = "anotherUnique";
        Injector anotherInjector = new Injector(anotherMockField, anotherMockHandle, anotherUniqueName, "differentDisplay");
        // When
        String result = anotherInjector.getUniqueFieldName();
        // Then
        assertEquals(anotherUniqueName, result, "Injector#getUniqueFieldName should reflect the unique name passed to its constructor, regardless of other parameters");
    }

    @ParameterizedTest(name = "[{index}] uniqueFieldName=''{2}''")
    @MethodSource("provideTwoArgFactoryCases")
    void getUniqueFieldName_twoArgFactory(Field field, String uniqueFieldName, String expected) {
        // Act
        Injector inj = Injector.create(field, uniqueFieldName);
        // Assert
        assertEquals(expected, inj.getUniqueFieldName(), "The unique field name returned must be exactly the value supplied to the two‑arg factory");
    }

    @ParameterizedTest(name = "[{index}] methodName=''{1}'', uniqueFieldName=''{2}''")
    @MethodSource("provideThreeArgFactoryCases")
    void getUniqueFieldName_threeArgFactory(Field field, String methodName, String uniqueFieldName, String expected) {
        // Act
        Injector inj = Injector.create(field, methodName, uniqueFieldName);
        // Assert
        assertEquals(expected, inj.getUniqueFieldName(), "The unique field name returned must be exactly the value supplied to the three‑arg factory");
    }
}
