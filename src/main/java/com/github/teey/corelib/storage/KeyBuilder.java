package com.github.teey.corelib.storage;

import java.util.Arrays;

/**
 * AWS S3 Key Builder
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
public class KeyBuilder {

	private KeyBuilder() {
		throw new IllegalStateException("Utility class");
	}

	public static String get(String...strings) {
		StringBuilder stringBuilder = new StringBuilder();
		Arrays.<String>stream(strings).forEach(string-> stringBuilder.append("/").append(string));
		return stringBuilder.toString().substring(1);
	}
}
