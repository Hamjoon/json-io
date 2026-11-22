import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Injector_getName_Test {

//     private Injector injector;

    private Field field;

//     class LocalSubDummy extends Dummy {
    }

    /* no additional fields */
    class SubDummy extends Dummy {
    }

//     class LocalSubDummy extends Dummy {
    }

    /**
     * Simple class used only to obtain {@link Field} instances for testing.
     */
    private static class Dummy {

        private int privateIntField;

        public String publicStringField;
    }

    /**
     * Class containing fields with many different Java modifiers.
     */
    static class Sample {

        public int publicField;

        private int privateField;

        protected int protectedField;

        // default (package‑private) visibility
        int packagePrivateField;

        final int finalField = 0;

        volatile int volatileField;

        transient int transientField;

        static int STATIC_FIELD;

        // Unicode character in identifier
        int µField;

        // Dollar sign in identifier
        int $dollarField;
    }

    /**
     * Superclass with a field that will be inherited.
     */
    static class SuperSample {

        public int superClassField;

        public int shadowedField;
    }

    /**
     * Subclass that inherits from {@link SuperSample} and declares its own field
     * that shadows a superclass field.
     */
    static class SubSample extends SuperSample {

        public int subclassOnlyField;

        // shadows SuperSample.shadowedField
        public int shadowedField;
    }

    /**
     * Interface with an implicit public static final constant.
     */
    interface SampleInterface {

        String INTERFACE_CONSTANT = "constant";
    }

    /**
     * Outer class used to obtain a synthetic field (the hidden reference to the outer
     * instance that the compiler adds to non‑static inner classes).
     */
    static class Outer {

        class Inner {
        }
    }

    class Inner {
    }

//     class Inner {
    }

//     class LocalSubDummy extends Dummy {
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchFieldException {
        injector = null;
        field = null;
    }

    @AfterEach
    void teardownAfterEach() {
        injector = null;
        field = null;
    }

//     static Stream<Arguments> basicFieldProvider() throws Exception {
//         // public instance field
//         Field publicField = Injector_getName_Test.Sample.class.getDeclaredField("publicField");
//         // private instance field
//         Field privateField = Injector_getName_Test.Sample.class.getDeclaredField("privateField");
//         // static field
//         Field staticField = Injector_getName_Test.Sample.class.getDeclaredField("STATIC_FIELD");
//         // enum constant field (treated as a field)
//         Field enumValueField = SampleEnum.class.getDeclaredField("enumValue");
//         // synthetic field (inner class reference to outer class) usually "this$0"
//         Field syntheticField = Injector_getName_Test.Outer.Inner.class.getDeclaredFields()[0];
//         return Stream.of(Arguments.of("Retrieve name of a public instance field.", publicField, "publicField"), Arguments.of("Retrieve name of a private instance field.", privateField, "privateIntField".equals(privateField.getName()) ? privateField.getName() : "privateField"), Arguments.of("Retrieve name of a static field.", staticField, "STATIC_FIELD"), Arguments.of("Retrieve name of a field declared in an enum type.", enumValueField, "enumValue"), Arguments.of("Retrieve name of a synthetic compiler‑generated field.", syntheticField, syntheticField.getName()));
//     }

    static Stream<Arguments> modifierFieldProvider() throws Exception {
        Field protectedField = Injector_getName_Test.Sample.class.getDeclaredField("protectedField");
        Field packagePrivateField = Injector_getName_Test.Sample.class.getDeclaredField("packagePrivateField");
        Field finalField = Injector_getName_Test.Sample.class.getDeclaredField("finalField");
        Field volatileField = Injector_getName_Test.Sample.class.getDeclaredField("volatileField");
        Field transientField = Injector_getName_Test.Sample.class.getDeclaredField("transientField");
        Field superClassField = Injector_getName_Test.SuperSample.class.getDeclaredField("superClassField");
        Field shadowedField = Injector_getName_Test.SubSample.class.getDeclaredField("shadowedField");
        Field interfaceConstant = Injector_getName_Test.SampleInterface.class.getField("INTERFACE_CONSTANT");
        Field unicodeField = Injector_getName_Test.Sample.class.getDeclaredField("µField");
        Field dollarField = Injector_getName_Test.Sample.class.getDeclaredField("$dollarField");
        return Stream.of(Arguments.of("Retrieve name of a protected instance field.", protectedField, "protectedField"), Arguments.of("Retrieve name of a package‑private (default) instance field.", packagePrivateField, "packagePrivateField"), Arguments.of("Retrieve name of a final instance field.", finalField, "finalField"), Arguments.of("Retrieve name of a volatile instance field.", volatileField, "volatileField"), Arguments.of("Retrieve name of a transient instance field.", transientField, "transientField"), Arguments.of("Retrieve name of a field declared in a superclass.", superClassField, "superClassField"), Arguments.of("Retrieve name of a field that shadows a superclass field.", shadowedField, "shadowedField"), Arguments.of("Retrieve name of a field declared in an interface.", interfaceConstant, "INTERFACE_CONSTANT"), Arguments.of("Retrieve name of a field whose identifier contains a Unicode character.", unicodeField, "µField"), Arguments.of("Retrieve name of a field that includes a dollar sign.", dollarField, "$dollarField"));
    }

    /**
     * Verify that {@link Injector#getName()} returns the name of a private field.
     */
//     @Test
//     void getName_returnsPrivateFieldName() throws NoSuchFieldException {
//         // given
//         field = Injector_getName_Test.Dummy.class.getDeclaredField("privateIntField");
//         injector = Injector.create(field, "uniquePrivate");
//         // when
//         String name = injector.getName();
//         // then
//         assertEquals("privateIntField", name, "Injector.getName() should return the exact field name of the wrapped field.");
//     }

    /**
     * Verify that {@link Injector#getName()} returns the name of a public field.
     */
//     @Test
//     void getName_returnsPublicFieldName() throws NoSuchFieldException {
//         // given
//         field = Injector_getName_Test.Dummy.class.getDeclaredField("publicStringField");
//         injector = Injector.create(field, "uniquePublic");
//         // when
//         String name = injector.getName();
//         // then
//         assertEquals("publicStringField", name, "Injector.getName() should correctly handle public fields as well.");
//     }

    /**
     * Verify that the name returned matches the field name even when the field is
     * obtained from a superclass (inheritance scenario). This also checks that the
     * Injector does not depend on field accessibility.
     */
//     @Test
//     void getName_returnsInheritedFieldName() throws NoSuchFieldException {
//         // given
//         class LocalSubDummy extends Dummy {
//         }
//         field = LocalSubDummy.class.getSuperclass().getDeclaredField("privateIntField");
//         injector = Injector.create(field, "uniqueInherited");
//         // when
//         String name = injector.getName();
//         // then
//         assertEquals("privateIntField", name, "Injector.getName() should return the correct name for inherited fields.");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("basicFieldProvider")
//     void getName_basicFieldRetrieval(String description, Field testField, String expectedName) throws Exception {
//         // given
//         field = testField;
//         injector = Injector.create(field, "unique-" + expectedName);
//         // when
//         String name = injector.getName();
//         // then
//         assertEquals(expectedName, name, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("modifierFieldProvider")
//     void getName_modifierFields(String description, Field testField, String expectedName) throws Exception {
//         // given
//         field = testField;
//         injector = Injector.create(field, "unique-" + expectedName);
//         // when
//         String name = injector.getName();
//         // then
//         assertEquals(expectedName, name, description);
//     }

//     @Test
//     void getName_nullInternalField_throwsNPE() throws Exception {
//         // given: create a normal Injector first
//         Field anyField = Injector_getName_Test.Dummy.class.getDeclaredField("privateIntField");
//         injector = Injector.create(anyField, "unique");
//         // use reflection to set the private final field to null
//         Field internal = Injector.class.getDeclaredField("field");
//         internal.setAccessible(true);
//         internal.set(injector, null);
//         // when / then
//         assertThrows(NullPointerException.class, injector::getName, "Calling getName() when the internal Field reference is null should throw NullPointerException.");
//     }
}