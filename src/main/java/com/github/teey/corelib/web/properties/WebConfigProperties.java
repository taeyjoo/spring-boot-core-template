package com.github.taey.web.properties;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Web Configuration 관련 Properties
 *
 * @author ty.joo
 * @since 2022. 11. 01.
 */
@Setter
@Getter
@ToString
public class WebConfigProperties {

	private String[] applyRestPatterns;

	private String[] skipRestPatterns;

	private String[] allowMimetypes;

	private String defaultErrorPage;

	private String[] allowOrigins;

	private String[] allowMethods;

}
