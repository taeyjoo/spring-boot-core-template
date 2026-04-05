package com.github.teey.corelib.storage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import jakarta.annotation.PostConstruct;

import org.springframework.util.StringUtils;

import com.github.teey.corelib.exceptions.StorageException;

import lombok.Builder;
import lombok.Getter;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectResponse;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.ListObjectsRequest;
import software.amazon.awssdk.services.s3.model.ListObjectsResponse;
import software.amazon.awssdk.services.s3.model.ObjectCannedACL;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;


/**
 * AWS S3 Service
 *
 * @author ty.joo
 * @since 2022. 8. 31.
 */
@Slf4j
@Builder
public class S3Service {

	@NonNull
	@Getter
	private S3ConfigProperties configProperties;

	@Getter
	private Region region;

	private S3Client client;


	@PostConstruct
	private void initialize() {
		region = Region.of(configProperties.getRegionName());
		client = S3Client.builder().region(region).build();
		checkFileWorkspace();

		log.info("S3Service initialized :::::");
		log.info("S3Service info ::: {}", configProperties);
	}

	private void checkFileWorkspace() {
		String fileWorkspace = configProperties.getFileWorkspace();
		Path path = Paths.get(fileWorkspace).toAbsolutePath().normalize();
		File workspaceFile = path.toFile();
		if (!workspaceFile.exists() && workspaceFile.mkdir()) {
			log.info("Created file-Workspace directory ::: ");
		}
		if ((fileWorkspace.lastIndexOf('/') + 1) != fileWorkspace.length()) {
			configProperties.setFileWorkspace(fileWorkspace.concat("/"));
		}
	}

	/**
	 * 객체 다운로드
	 *
	 * @param key
	 * @param pathAndName
	 * @return
	 */
	public GetObjectResponse getObject(String key, String pathAndName) {
		return getObject(key, pathAndName, configProperties.getBucketName());
	}

	/**
	 * 객체 다운로드
	 *
	 * @param bucketName
	 * @param key
	 * @param pathAndName
	 * @return
	 */
	public GetObjectResponse getObject(String key, String pathAndName, String bucketName) {
		String fileWorkspace = configProperties.getFileWorkspace();
		String directory;
		if (pathAndName == null) {
			directory = fileWorkspace;

		} else {
			directory = new StringBuilder()
					.append(fileWorkspace)
					.append(pathAndName.substring(0, pathAndName.lastIndexOf('/') + 1)).toString();
		}

		Path directoryPath = Paths.get(directory);
		Path filePath = (pathAndName == null || pathAndName.isEmpty())?
				Paths.get(key).getFileName() : Paths.get(pathAndName);
		Path fullPath = Paths.get(fileWorkspace).resolve(filePath);

		try {
			if (!directoryPath.toFile().exists()) {
				Files.createDirectories(Paths.get(directory));
			}
			Files.deleteIfExists(fullPath);

		} catch (IOException e) {
			throw new StorageException(e);
		}
		return client.getObject(GetObjectRequest.builder().bucket(bucketName).key(key).build(), fullPath);
	}

	/**
	 * 객체 다운로드
	 *
	 * @param <T>
	 * @param key
	 * @param responseTransformer
	 * @return
	 */
	public <T> T getObject(String key, ResponseTransformer<GetObjectResponse, T> responseTransformer) {
		return getObject(key, responseTransformer, configProperties.getBucketName());
	}

	/**
	 * 객체 다운로드
	 *
	 * @param <T>
	 * @param bucketName
	 * @param key
	 * @param responseTransformer
	 * @return
	 */
	public <T> T getObject(String key, ResponseTransformer<GetObjectResponse, T> responseTransformer, String bucketName) {
		return client.getObject(GetObjectRequest.builder().bucket(bucketName).key(key).build(), responseTransformer);
	}

	/**
	 * 대상 path에 특정 prefix의 key에 해당하는 객체를 다운로드
	 *
	 * @param key
	 * @param path
	 * @return
	 */
	public List<GetObjectResponse> getObjects(String prefix, String path) {
		return getObjects(prefix, path, configProperties.getBucketName());
	}

	/**
	 * 대상 path에 특정 prefix에 하위에 해당하는 객체를 모두 다운로드
	 *
	 * @param bucketName
	 * @param prefix
	 * @param pathAndName
	 * @return
	 */
	public List<GetObjectResponse> getObjects(String prefix, final String path, String bucketName) {
		List<GetObjectResponse> responses = new ArrayList<>();
		ListObjectsResponse targetObjects = client.listObjects(
				ListObjectsRequest.builder().bucket(bucketName).prefix(prefix).build());

		targetObjects.contents().stream().forEach(object -> {
			String key = object.key();
			String pathAndName = new StringBuilder().append(path == null? "" : path)
					.append(((key.charAt(0) == '/') ? key.substring(1) : key)).toString();
			String fileName = key.substring(key.lastIndexOf('/') + 1);

			if (StringUtils.hasText(fileName)) {
				responses.add(getObject(key, pathAndName));
			}
		});
		return responses;
	}

	/**
	 * 객체 업로드
	 *
	 * @param key
	 * @param pathAndName
	 * @return
	 */
	public PutObjectResponse putObject(String key, String pathAndName) {
		return putObject(key, pathAndName, configProperties.getBucketName());
	}

	/**
	 * 객체 업로드
	 *
	 * @param key
	 * @param pathAndName
	 * @param acl
	 * @return
	 */
	public PutObjectResponse putObject(String key, String pathAndName, ObjectCannedACL acl) {
		return putObject(key, pathAndName, configProperties.getBucketName(), acl);
	}

	/**
	 * 객체 업로드
	 *
	 * @param bucketName
	 * @param key
	 * @param pathAndName
	 * @return
	 */
	public PutObjectResponse putObject(String key, String pathAndName, String bucketName) {
		return client.putObject(PutObjectRequest.builder().bucket(bucketName).key(key).build(), Paths.get(pathAndName));

	}

	/**
	 * 객체 업로드
	 *
	 * @param key
	 * @param pathAndName
	 * @param bucketName
	 * @param acl
	 * @return
	 */
	public PutObjectResponse putObject(String key, String pathAndName, String bucketName, ObjectCannedACL acl) {
		return client.putObject(PutObjectRequest.builder().bucket(bucketName).key(key).acl(acl).build(), Paths.get(pathAndName));
	}

	/**
	 * 객체 업로드
	 *
	 * @param key
	 * @param path
	 * @return
	 */
	public PutObjectResponse putObject(String key, Path path) {
		return putObject(key, path, configProperties.getBucketName());
	}

	/**
	 * 객체 업로드
	 *
	 * @param key
	 * @param path
	 * @param acl
	 * @return
	 */
	public PutObjectResponse putObject(String key, Path path, ObjectCannedACL acl) {
		return putObject(key, path, configProperties.getBucketName(), acl);
	}

	/**
	 * 객체 업로드
	 *
	 * @param bucketName
	 * @param key
	 * @param path
	 * @return
	 */
	public PutObjectResponse putObject(String key, Path path, String bucketName) {
		return client.putObject(PutObjectRequest.builder().bucket(bucketName).key(key).build(), path);
	}

	/**
	 * 객체 업로드
	 *
	 * @param key
	 * @param path
	 * @param bucketName
	 * @param acl
	 * @return
	 */
	public PutObjectResponse putObject(String key, Path path, String bucketName, ObjectCannedACL acl) {
		return client.putObject(PutObjectRequest.builder().bucket(bucketName).key(key).acl(acl).build(), path);
	}

	/**
	 * 객체 업로드
	 *
	 * @param key
	 * @param requestBody
	 * @return
	 */
	public PutObjectResponse putObject(String key, RequestBody requestBody) {
		return putObject(key, requestBody, configProperties.getBucketName());
	}

	/**
	 * 객체 업로드
	 *
	 * @param key
	 * @param requestBody
	 * @param acl
	 * @return
	 */
	public PutObjectResponse putObject(String key, RequestBody requestBody, ObjectCannedACL acl) {
		return putObject(key, requestBody, configProperties.getBucketName(), acl);
	}

	/**
	 * 객체 업로드
	 *
	 * @param bucketName
	 * @param key
	 * @param requestBody
	 * @return
	 */
	public PutObjectResponse putObject(String key, RequestBody requestBody, String bucketName) {
		return client.putObject(PutObjectRequest.builder().bucket(bucketName).key(key).build(), requestBody);
	}

	/**
	 * 객체 업로드
	 *
	 * @param key
	 * @param requestBody
	 * @param bucketName
	 * @param acl
	 * @return
	 */
	public PutObjectResponse putObject(String key, RequestBody requestBody, String bucketName, ObjectCannedACL acl) {
		return client.putObject(PutObjectRequest.builder().bucket(bucketName).key(key).acl(acl).build(), requestBody);
	}

	/**
	 * 객체 삭제
	 *
	 * @param key
	 * @return
	 */
	public DeleteObjectResponse deleteObject(String key) {
		return deleteObject(key, configProperties.getBucketName());
	}

	/**
	 * 객체 삭제
	 *
	 * @param bucketName
	 * @param key
	 * @return
	 */
	public DeleteObjectResponse deleteObject(String key, String bucketName) {
		return client.deleteObject(DeleteObjectRequest.builder().bucket(bucketName).key(key).build());
	}
}
