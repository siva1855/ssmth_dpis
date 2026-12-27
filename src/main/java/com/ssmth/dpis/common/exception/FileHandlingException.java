package com.ssmth.dpis.common.exception;

public class FileHandlingException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public FileHandlingException(String message) {
		super(message);
	}

	public FileHandlingException(String message, Throwable cause) {
		super(message, cause);
	}

}
