package com.epicode.sportmatch.clients;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.epicode.sportmatch.exceptions.BadRequestException;
import com.epicode.sportmatch.exceptions.ExternalServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class CloudinaryClient {

	private static final Logger log = LoggerFactory.getLogger(CloudinaryClient.class);
	private static final List<String> ALLOWED_TYPES = List.of("image/jpeg", "image/png", "image/webp");

	private final Cloudinary cloudinary;

	public CloudinaryClient(Cloudinary cloudinary) {
		this.cloudinary = cloudinary;
	}

	public String uploadProfileImage(UUID userId, MultipartFile file) {
		if (file.isEmpty() || !ALLOWED_TYPES.contains(String.valueOf(file.getContentType()))) {
			throw new BadRequestException("The file must be a JPEG, PNG or WebP image");
		}
		try {
			Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
					"folder", "sportmatch/profiles",
					"public_id", userId.toString(),
					"overwrite", true));
			return (String) result.get("secure_url");
		} catch (IOException | RuntimeException ex) {
			log.error("Cloudinary upload failed", ex);
			throw new ExternalServiceException("The image could not be uploaded, please try again later");
		}
	}
}
