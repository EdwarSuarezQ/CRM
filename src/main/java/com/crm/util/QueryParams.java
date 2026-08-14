package com.crm.util;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class QueryParams {

  public String build(Map<String, Object> params) {
    if (params == null || params.isEmpty()) {
      return "";
    }
    StringBuilder sb = new StringBuilder();
    for (Map.Entry<String, Object> entry : params.entrySet()) {
      if (entry.getValue() == null) {
        continue;
      }
      String value = entry.getValue().toString();
      if (value.isEmpty()) {
        continue;
      }
      sb.append('&')
          .append(entry.getKey())
          .append('=')
          .append(URLEncoder.encode(value, StandardCharsets.UTF_8));
    }
    return sb.toString();
  }
}
