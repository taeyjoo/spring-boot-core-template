package com.github.teey.corelib.utils;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.NoSuchMessageException;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.util.Locale;

/**
 * Message Bundle 관련 Utility
 *
 * @author ty.joo
 * @since 2022. 8. 29.
 */
@Slf4j
public class MessageUtil {

	@Getter
	private static final String defaultEncoding = "UTF-8";

	@Getter
	private static final Locale defaultLocale = Locale.KOREAN;

	private static final ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
	static {
		messageSource.setBasenames("messages/core-message", "messages/message");
		messageSource.setDefaultEncoding(defaultEncoding);
		messageSource.setDefaultLocale(defaultLocale);
	}

	private MessageUtil() {
		throw new IllegalStateException("Utility class");
	}

	public static String getMessage(String messageId) {
		return getMessage(messageId, null);
	}

	public static String getMessage(String messageId, Object[] objects) {
		return getMessage(messageId, objects, new Locale(LocaleContextHolder.getLocale().getLanguage()));
	}

	public static String getMessage(String messageId, Object[] objects, Locale locale) {
		try {
			return messageSource.getMessage(messageId, objects, locale);
		} catch(NoSuchMessageException e) {
			log.error("No message found under code '{}' for locale '{}'.", messageId, locale);
			return "";
		}
	}

	public static void addBaseNames(String...args) {
		messageSource.addBasenames(args);
	}

}
