package ec.edu.monster.comun;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Formato {
    public static String dinero(BigDecimal v) { return v == null ? "0.00" : v.setScale(2, RoundingMode.HALF_UP).toPlainString(); }
    /** 2030-06-24T14:00 -> 24/06/2030 14:00 */
    public static String fecha(String iso) {
        if (iso == null || iso.length() < 10) return "";
        String d = iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4);
        return iso.length() >= 16 ? d + " " + iso.substring(11, 16) : d;
    }
}
