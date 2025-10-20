
package es.ujaen.dae.reservahoteles.util;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 *
 * @author ajrueda
 */
public class TestUtilString {
    @Test
    void testNormalizar() {      
        Assertions.assertThat(UtilString.normalizar(" áÁaaa    ´   OO_OO ")).isEqualTo("aaaaa oooo");
    }
}
