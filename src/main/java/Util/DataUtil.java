package Util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class DataUtil {

    public static final DateTimeFormatter FORMATO_DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    public static final DateTimeFormatter FORMATO_ORA =
            DateTimeFormatter.ofPattern("HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    public static final DateTimeFormatter FORMATO_DATA_ORA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")
                    .withResolverStyle(ResolverStyle.STRICT);

    public static LocalDate convertiData(String data) {
        return LocalDate.parse(data, FORMATO_DATA);
    }

    public static LocalTime convertiOra(String ora) {
        return LocalTime.parse(ora, FORMATO_ORA);
    }

    public static LocalDateTime convertiDataOra(String dataOra) {
        return LocalDateTime.parse(dataOra, FORMATO_DATA_ORA);
    }
}