package com.github.teey.corelib.storage;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Rest Service 관련 Properties
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
@Setter
@Getter
@ToString
public class S3ConfigProperties {

	private String serviceName;

	private String regionName;

	private String bucketName;

	private String fileWorkspace;

}
