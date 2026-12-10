package com.tiendavirtual.web;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Component;

/** Formatos de moneda y fecha para las vistas: ${@fmt.cop(precio)}. */
@Component("fmt")
public class Formato {

    private static final Locale CO = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("d MMM yyyy", CO);
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a", CO);

    public String cop(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        DecimalFormatSymbols s = new DecimalFormatSymbols(CO);
        s.setGroupingSeparator('.');
        DecimalFormat f = new DecimalFormat("#,##0", s);
        return "$ " + f.format(valor.setScale(0, RoundingMode.HALF_UP));
    }

    /** Valor de cada cuota sin interés, por ejemplo 12 cuotas. */
    public String cuota(BigDecimal valor, int cuotas) {
        return cop(valor.divide(BigDecimal.valueOf(cuotas), 0, RoundingMode.HALF_UP));
    }

    public String fecha(LocalDateTime f) {
        return f == null ? "" : FECHA.format(f);
    }

    public String fechaHora(LocalDateTime f) {
        return f == null ? "" : FECHA_HORA.format(f);
    }
}
