package com.crm.util;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

public final class Paginas {

  private Paginas() {
  }

  public static <T> Page<T> paginar(List<T> contenido, Pageable pageable) {
    int total = contenido.size();
    int start = (int) pageable.getOffset();
    if (start >= total) {
      return new PageImpl<>(List.of(), pageable, total);
    }
    int end = Math.min(start + pageable.getPageSize(), total);
    return new PageImpl<>(new ArrayList<>(contenido.subList(start, end)), pageable, total);
  }
}
