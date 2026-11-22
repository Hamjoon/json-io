import com.cedarsoftware.io.reflect.Accessor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IsMethodAccessorFactory_buildAccessor_Test {

    /**
     * Instance of the class under test.
     */
//     private IsMethodAccessorFactory factory;

    /**
     * Mocked static collaborators.
     */
    private MockedStatic<Accessor> accessorStaticMock;

//     private MockedStatic<IsMethodAccessorFactory> factoryStaticMock;

    class Dummy {

        Integer count;
    }

//     class Dummy {

        Integer count;
    }

    /**
     * Simple dummy class used in a few tests.
     */
    @BeforeEach
    void setupBeforeEach() {
//         factory = new IsMethodAccessorFactory();
        // Prepare static mocks; they will be (re)configured in each test as needed.
        accessorStaticMock = mockStatic(Accessor.class);
//         factoryStaticMock = mockStatic(IsMethodAccessorFactory.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close static mocks to avoid leakage between tests.
        if (accessorStaticMock != null) {
            accessorStaticMock.close();
        }
        if (factoryStaticMock != null) {
            factoryStaticMock.close();
        }
    }

//     @Test
//     void buildAccessor_returnsAccessor_whenFieldIsBooleanPrimitive() {
//         // ----- GIVEN ---------------------------------------------------------
//         Field fieldMock = mock(Field.class);
//         when(fieldMock.getType()).thenReturn(boolean.class);
//         when(fieldMock.getName()).thenReturn("active");
//         // The static method createIsName should return the accessor name we expect.
//         factoryStaticMock.when(() -> IsMethodAccessorFactory.createIsName("active")).thenReturn("isActive");
//         Accessor expectedAccessor = mock(Accessor.class);
//         accessorStaticMock.when(() -> Accessor.createMethodAccessor(fieldMock, "isActive", "uniqueField")).thenReturn(expectedAccessor);
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         // ----- WHEN ----------------------------------------------------------
//         Accessor actual = factory.buildAccessor(fieldMock, nonStandardGetters, "uniqueField");
//         // ----- THEN ----------------------------------------------------------
//         assertSame(expectedAccessor, actual, "Expected the accessor returned from the static factory");
//         accessorStaticMock.verify(() -> Accessor.createMethodAccessor(fieldMock, "isActive", "uniqueField"), times(1));
//         factoryStaticMock.verify(() -> IsMethodAccessorFactory.createIsName("active"), times(1));
//     }

//     @Test
//     void buildAccessor_returnsAccessor_whenFieldIsBooleanWrapper() {
//         // ----- GIVEN ---------------------------------------------------------
//         Field fieldMock = mock(Field.class);
//         when(fieldMock.getType()).thenReturn(Boolean.class);
//         when(fieldMock.getName()).thenReturn("enabled");
//         factoryStaticMock.when(() -> IsMethodAccessorFactory.createIsName("enabled")).thenReturn("isEnabled");
//         Accessor expectedAccessor = mock(Accessor.class);
//         accessorStaticMock.when(() -> Accessor.createMethodAccessor(fieldMock, "isEnabled", "uid")).thenReturn(expectedAccessor);
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         // ----- WHEN ----------------------------------------------------------
//         Accessor actual = factory.buildAccessor(fieldMock, nonStandardGetters, "uid");
//         // ----- THEN ----------------------------------------------------------
//         assertSame(expectedAccessor, actual);
//         accessorStaticMock.verify(() -> Accessor.createMethodAccessor(fieldMock, "isEnabled", "uid"), times(1));
//         factoryStaticMock.verify(() -> IsMethodAccessorFactory.createIsName("enabled"), times(1));
//     }

//     @Test
//     void buildAccessor_returnsNull_whenFieldIsNotBoolean() {
//         // ----- GIVEN ---------------------------------------------------------
//         Field fieldMock = mock(Field.class);
//         when(fieldMock.getType()).thenReturn(String.class);
//         when(fieldMock.getName()).thenReturn("name");
//         // No need to stub createIsName or Accessor.createMethodAccessor because they
//         // must not be invoked for non‑boolean fields.
//         Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
//         // ----- WHEN ----------------------------------------------------------
//         Accessor actual = factory.buildAccessor(fieldMock, nonStandardGetters, "anyUnique");
//         // ----- THEN ----------------------------------------------------------
//         assertNull(actual, "Accessor should be null for non‑boolean field types");
//         // Verify that static collaborators were never called.
//         accessorStaticMock.verifyNoInteractions();
//         factoryStaticMock.verifyNoInteractions();
//     }

    /**
     * Verify that a field of type {@link Integer} (neither {@code boolean}
     * nor {@code Boolean}) results in a {@code null} accessor.
     *
     * <p>This test uses a real {@code Field} obtained via reflection to
     * demonstrate that the factory works correctly with actual {@code Field}
     * instances, not only mocks.</p>
     */
    @Test
    void buildAccessor_returnsNull_whenFieldIsInteger() throws NoSuchFieldException {
        // ----- GIVEN ---------------------------------------------------------
        // Define a dummy class with an Integer field.
        class Dummy {

            Integer count;
        }
        Field integerField = Dummy.class.getDeclaredField("count");
        // No static interactions expected for non‑boolean types.
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        // ----- WHEN ----------------------------------------------------------
        Accessor result = factory.buildAccessor(integerField, nonStandardGetters, "uniqueCount");
        // ----- THEN ----------------------------------------------------------
        assertNull(result, "Accessor should be null for Integer field type");
        accessorStaticMock.verifyNoInteractions();
        factoryStaticMock.verifyNoInteractions();
    }

    /**
     * Ensure that passing {@code null} as the {@code field} argument causes a
     * {@link NullPointerException}. The method attempts to call {@code field.getType()},
     * which inevitably throws NPE when {@code field} is {@code null}.
     *
     * <p>No static collaborators should be invoked in this error path.</p>
     */
    @Test
    void buildAccessor_throwsNullPointerException_whenFieldIsNull() {
        // ----- GIVEN ---------------------------------------------------------
        Field nullField = null;
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();
        // ----- WHEN & THEN --------------------------------------------------
        assertThrows(NullPointerException.class, () -> factory.buildAccessor(nullField, nonStandardGetters, "uniqueBoolean"), "Expected NullPointerException when field argument is null");
        // Verify that static mocks were never used.
        accessorStaticMock.verifyNoInteractions();
        factoryStaticMock.verifyNoInteractions();
    }
}