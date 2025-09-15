package org.backend.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PictureUploadService {
	List<String> uploadPictures(MultipartFile[] files);

	Resource loadPicture(String path);
}
