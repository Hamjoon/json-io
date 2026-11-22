package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.jupiter.api.*;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnumClassFactory_newInstance_Test {

    /**
     * The factory under test – a spy so we can stub the protected getEnumName method
     */
    private EnumClassFactory factorySpy;

    /**
     * Mocked JsonObject that the factory works with
     */
    @Mock
    private JsonObject jsonObjectMock;

    /**
     * Mocked Resolver – not used by the current logic but required by the signature
     */
    @Mock
    private Resolver resolverMock;

    /**
     * Helper holder for parameterized tests (kept for completeness; not used directly in the current tests).
     */
    private static class ArgumentsHolder {

//         final TestEnum expectedEnum;

        final String enumName;

//         ArgumentsHolder(TestEnum expectedEnum, String enumName) {
            this.expectedEnum = expectedEnum;
            this.enumName = enumName;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy it so we can control the protected method.
        factorySpy = spy(new EnumClassFactory());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions after each test to avoid cross‑test contamination.
        clearInvocations(jsonObjectMock, resolverMock);
    }

    /* --------------------------------------------------------------
     *  Group: Enum name present (non‑null name)
     *  -------------------------------------------------------------- */
//     private static Stream<ArgumentsHolder> explicitEnumNameProvider() {
//         return Stream.of(new ArgumentsHolder(TestEnum.A, "A"), new ArgumentsHolder(TestEnum.B, "B"));
//     }

    /* --------------------------------------------------------------
     *  Group: Enum name absent, JsonObject value is a String
     *  -------------------------------------------------------------- */
//     private static Stream<ArgumentsHolder> stringValueProvider() {
//         return Stream.of(new ArgumentsHolder(TestEnum.A, "A"), new ArgumentsHolder(TestEnum.B, "B"));
//     }

    /**
     * When the JsonObject contains an explicit enum name (via the protected getEnumName),
     * the factory should return the enum constant and call setFinishedTarget with
     * the “finished” flag set to false.
     */
//     @Test
//     void newInstance_withExplicitEnumName_returnsEnumAndCallsSetFinishedTarget() {
//         // GIVEN
//         TestEnum expected = TestEnum.A;
//         String enumName = "A";
//         doReturn(enumName).when(factorySpy).getEnumName(jsonObjectMock);
//         when(jsonObjectMock.setFinishedTarget(expected, false)).thenReturn(expected);
//         // WHEN
//         Object result = factorySpy.newInstance(TestEnum.class, jsonObjectMock, resolverMock);
//         // THEN
//         assertSame(expected, result, "Factory should return the enum constant resolved from the name");
//         verify(factorySpy).getEnumName(jsonObjectMock);
//         verify(jsonObjectMock).setFinishedTarget(expected, false);
//         verifyNoMoreInteractions(jsonObjectMock);
//     }

    /**
     * When getEnumName returns null but the JsonObject's value is a String,
     * the factory should resolve the enum via fromString and call setFinishedTarget
     * with the “finished” flag set to true.
     */
//     @Test
//     void newInstance_withoutExplicitName_andStringValue_returnsEnumAndCallsSetFinishedTarget() {
//         // GIVEN
//         TestEnum expected = TestEnum.B;
//         String enumName = "B";
//         doReturn(null).when(factorySpy).getEnumName(jsonObjectMock);
//         when(jsonObjectMock.getValue()).thenReturn(enumName);
//         when(jsonObjectMock.setFinishedTarget(expected, true)).thenReturn(expected);
//         // WHEN
//         Object result = factorySpy.newInstance(TestEnum.class, jsonObjectMock, resolverMock);
//         // THEN
//         assertSame(expected, result, "Factory should resolve enum from JsonObject string value");
//         verify(factorySpy).getEnumName(jsonObjectMock);
//         verify(jsonObjectMock).getValue();
//         verify(jsonObjectMock).setFinishedTarget(expected, true);
//         verifyNoMoreInteractions(jsonObjectMock);
//     }

    /**
     * If the supplied class is not an enum, the factory must throw JsonIoException.
     */
    @Test
    void newInstance_withNonEnumClass_throwsJsonIoException() {
        // GIVEN
        doReturn(null).when(factorySpy).getEnumName(jsonObjectMock);
        when(jsonObjectMock.getValue()).thenReturn("anything");
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> factorySpy.newInstance(String.class, jsonObjectMock, resolverMock));
        assertTrue(ex.getMessage().contains("Unable to load enum"));
    }

    /**
     * If getEnumName returns null and the JsonObject's value is not a String,
     * the factory must throw JsonIoException.
     */
//     @Test
//     void newInstance_withNonStringValue_throwsJsonIoException() {
//         // GIVEN
//         doReturn(null).when(factorySpy).getEnumName(jsonObjectMock);
//         when(jsonObjectMock.getValue()).thenReturn(123);
//         // WHEN / THEN
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> factorySpy.newInstance(TestEnum.class, jsonObjectMock, resolverMock));
//         assertTrue(ex.getMessage().contains("Unable to instantiate enum"));
//     }

    /* --------------------------------------------------------------
     *  Group: Enum name absent, JsonObject value is not a String
     *  -------------------------------------------------------------- */
//     @Test
//     void newInstance_withoutExplicitName_andNonStringValue_throwsJsonIoException() {
//         // GIVEN
//         doReturn(null).when(factorySpy).getEnumName(jsonObjectMock);
//         when(jsonObjectMock.getValue()).thenReturn(123);
//         // WHEN / THEN
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> factorySpy.newInstance(TestEnum.class, jsonObjectMock, resolverMock));
//         assertTrue(ex.getMessage().contains("Unable to instantiate enum"));
//     }

    /* --------------------------------------------------------------
     *  Group: Enum name present but invalid constant
     *  -------------------------------------------------------------- */
//     @Test
//     void newInstance_withExplicitInvalidEnumName_propagatesIllegalArgumentException() {
//         // GIVEN
//         doReturn("NON_EXISTENT").when(factorySpy).getEnumName(jsonObjectMock);
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> factorySpy.newInstance(TestEnum.class, jsonObjectMock, resolverMock));
//         assertNotNull(ex.getMessage());
//     }

    /* --------------------------------------------------------------
     *  Group: Null JsonObject parameter
     *  -------------------------------------------------------------- */
//     @Test
//     void newInstance_withNullJsonObject_throwsNullPointerException() {
//         // GIVEN
//         JsonObject nullJson = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> factorySpy.newInstance(TestEnum.class, nullJson, resolverMock));
//     }
}