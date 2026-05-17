package com.technokratos.agona.exception;

import com.technokratos.agona.exceptions.NotFoundException;

public class AccountNotFoundException extends NotFoundException {
  public AccountNotFoundException(String message) {
    super(message);
  }
}
