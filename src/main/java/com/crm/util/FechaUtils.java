package com.crm.util;

import java.time.LocalDate;

public final class FechaUtils {

  private FechaUtils() {
  }

  public static LocalDate parsear(String valor) {
    return (valor != null && !valor.isBlank()) ? LocalDate.parse(valor) : null;
  }
}
