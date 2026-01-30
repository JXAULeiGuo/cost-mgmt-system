package com.example.costmgmt.config;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.PhysicalNamingStrategy;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;

public class SnakeCaseNamingStrategy implements PhysicalNamingStrategy {
  @Override
  public Identifier toPhysicalCatalogName(Identifier name, JdbcEnvironment context) {
    return apply(name);
  }

  @Override
  public Identifier toPhysicalSchemaName(Identifier name, JdbcEnvironment context) {
    return apply(name);
  }

  @Override
  public Identifier toPhysicalTableName(Identifier name, JdbcEnvironment context) {
    return apply(name);
  }

  @Override
  public Identifier toPhysicalSequenceName(Identifier name, JdbcEnvironment context) {
    return apply(name);
  }

  @Override
  public Identifier toPhysicalColumnName(Identifier name, JdbcEnvironment context) {
    return apply(name);
  }

  private Identifier apply(Identifier name) {
    if (name == null) {
      return null;
    }
    String text = name.getText();
    if (text == null || text.isEmpty()) {
      return name;
    }
    StringBuilder builder = new StringBuilder(text.length() + 8);
    for (int i = 0; i < text.length(); i++) {
      char current = text.charAt(i);
      if (Character.isUpperCase(current)) {
        if (i > 0 && text.charAt(i - 1) != '_') {
          builder.append('_');
        }
        builder.append(Character.toLowerCase(current));
      } else {
        builder.append(current);
      }
    }
    return Identifier.toIdentifier(builder.toString(), name.isQuoted());
  }
}
