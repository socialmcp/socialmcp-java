package com.getsocialmcp;

import com.fasterxml.jackson.databind.JavaType;

final class Types {
  private Types() {}

  static JavaType listOf(Class<?> item) {
    return Transport.JSON.getTypeFactory().constructCollectionType(java.util.List.class, item);
  }
}
