package util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Rupiah {
    private Rupiah() {}

    public static String format(long jumlah) {
        return "Rp" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")).format(jumlah);
    }
}
