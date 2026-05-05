package com.clinica.helpers;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class DateTimeUtils {

    public static boolean isWithinCancellationWindow(LocalDateTime fechaTurno) {
        long horasRestantes = ChronoUnit.HOURS.between(LocalDateTime.now(), fechaTurno);
        return Math.abs(horasRestantes) <= 24;
    }
}
