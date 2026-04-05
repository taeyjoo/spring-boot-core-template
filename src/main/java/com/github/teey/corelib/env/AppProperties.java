package com.github.teey.corelib.env;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

/**
 * App 관련 Properties
 *
 * @author ty.joo
 * @since 2022. 10. 05.
 */
@Setter
@Getter
@ToString
public class AppProperties {

	private String name;

	private String env;

	private String contextPath;

	private String webRootPath;

	private List<Endpoint> apiEndpoints;

	private String[] messageBundles;

	/**
	 * name으로 endpoint 조회
	 * @param name
	 * @return Endpoint
	 */
	public Endpoint getEndpoint(String name) {
		if (apiEndpoints != null && apiEndpoints.size() > 0) {
			return apiEndpoints.stream()
					.filter(endpoint -> endpoint.name.equals(name))
					.findFirst().orElse(null);
		}
		return null;
	}

	@Setter
	@Getter
	@ToString
	public static class Endpoint {
		private String name;
		private String url;
	}
}
