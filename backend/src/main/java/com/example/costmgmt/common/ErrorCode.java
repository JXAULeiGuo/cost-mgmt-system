package com.example.costmgmt.common;

public final class ErrorCode {
  public static final int BAD_REQUEST = 40001;
  public static final int UNAUTHORIZED = 40101;
  public static final int FORBIDDEN = 40301;
  public static final int NOT_FOUND = 40401;
  public static final int CONFLICT = 40901;

  private ErrorCode() {}
}
