package ssg.pex.arithmetics.type;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ssg.pex.result.Result;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Branch matrix for {@link ArithmeticTypeCoercion}: every coercion method
 * against every input kind, including the failure arms.
 */
@DisplayName("ArithmeticTypeCoercion")
class ArithmeticTypeCoercionTest {

    // ── coerceToNumber ──

    @Test
    @DisplayName("null → 0; numbers pass through; booleans → 1/0")
    void coerceToNumberBasics() {
        assertThat(ArithmeticTypeCoercion.coerceToNumber(null).value()).isEqualTo(0);
        assertThat(ArithmeticTypeCoercion.coerceToNumber(42L).value()).isEqualTo(42L);
        assertThat(ArithmeticTypeCoercion.coerceToNumber(1.5).value()).isEqualTo(1.5);
        assertThat(ArithmeticTypeCoercion.coerceToNumber(true).value()).isEqualTo(1);
        assertThat(ArithmeticTypeCoercion.coerceToNumber(false).value()).isEqualTo(0);
    }

    @Test
    @DisplayName("strings: int / long / double parsing")
    void coerceToNumberStrings() {
        assertThat(ArithmeticTypeCoercion.coerceToNumber("42").value()).isEqualTo(42);
        // exceeds int range → long
        assertThat(ArithmeticTypeCoercion.coerceToNumber("3000000000").value()).isEqualTo(3_000_000_000L);
        assertThat(ArithmeticTypeCoercion.coerceToNumber("1.5").value()).isEqualTo(1.5);
        assertThat(ArithmeticTypeCoercion.coerceToNumber("1e3").value()).isEqualTo(1000.0);
    }

    @Test
    @DisplayName("unparseable string / unknown type → failure")
    void coerceToNumberFailures() {
        assertThat(ArithmeticTypeCoercion.coerceToNumber("abc").isFailure()).isTrue();
        assertThat(ArithmeticTypeCoercion.coerceToNumber(new Object()).isFailure()).isTrue();
    }

    // ── coerceToBoolean ──

    @Test
    @DisplayName("null → false; numbers: zero is false, non-zero true; strings: empty is false")
    void coerceToBooleanBasics() {
        assertThat(ArithmeticTypeCoercion.coerceToBoolean(null).value()).isFalse();
        assertThat(ArithmeticTypeCoercion.coerceToBoolean(true).value()).isTrue();
        assertThat(ArithmeticTypeCoercion.coerceToBoolean(0).value()).isFalse();
        assertThat(ArithmeticTypeCoercion.coerceToBoolean(7L).value()).isTrue();
        assertThat(ArithmeticTypeCoercion.coerceToBoolean(0.0).value()).isFalse();
        assertThat(ArithmeticTypeCoercion.coerceToBoolean("-1").value()).isTrue();
        assertThat(ArithmeticTypeCoercion.coerceToBoolean("").value()).isFalse();
    }

    @Test
    @DisplayName("unknown type → failure")
    void coerceToBooleanFailure() {
        assertThat(ArithmeticTypeCoercion.coerceToBoolean(new Object()).isFailure()).isTrue();
    }

    // ── coerceToInteger ──

    @Test
    @DisplayName("null → 0; int/long pass through; booleans → 1/0")
    void coerceToIntegerBasics() {
        assertThat(ArithmeticTypeCoercion.coerceToInteger(null).value()).isEqualTo(0);
        assertThat(ArithmeticTypeCoercion.coerceToInteger(5).value()).isEqualTo(5);
        assertThat(ArithmeticTypeCoercion.coerceToInteger(9L).value()).isEqualTo(9L);
        assertThat(ArithmeticTypeCoercion.coerceToInteger(true).value()).isEqualTo(1);
        assertThat(ArithmeticTypeCoercion.coerceToInteger(false).value()).isEqualTo(0);
    }

    @Test
    @DisplayName("floating-point → failure; strings parsed as long")
    void coerceToIntegerEdges() {
        assertThat(ArithmeticTypeCoercion.coerceToInteger(1.5).error().message()).contains("floating-point");
        assertThat(ArithmeticTypeCoercion.coerceToInteger(2.0f).isFailure()).isTrue();
        assertThat(ArithmeticTypeCoercion.coerceToInteger("17").value()).isEqualTo(17L);
        assertThat(ArithmeticTypeCoercion.coerceToInteger("nope").isFailure()).isTrue();
        assertThat(ArithmeticTypeCoercion.coerceToInteger(new Object()).isFailure()).isTrue();
    }

    // ── coerceForBinaryOp ──

    @Test
    @DisplayName("promotes both operands; propagates either failure")
    void coerceForBinaryOp() {
        var ok = ArithmeticTypeCoercion.coerceForBinaryOp(1, 2.5);
        assertThat(ok.isSuccess()).isTrue();

        var leftFails = ArithmeticTypeCoercion.coerceForBinaryOp(new Object(), 1);
        assertThat(leftFails.isFailure()).isTrue();

        var rightFails = ArithmeticTypeCoercion.coerceForBinaryOp(1, new Object());
        assertThat(rightFails.isFailure()).isTrue();
    }
}
