package org.backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j(topic = "fileLogger")
public class PictureUploadServiceImpl implements PictureUploadService {

	private final PictureServiceImpl pictureService;

	private final Path storagePath = Paths.get("uploads").toAbsolutePath().normalize();

	public PictureUploadServiceImpl(PictureServiceImpl pictureService) {
		this.pictureService = pictureService;
		try {
			Files.createDirectories(storagePath);
		}
		catch (IOException e) {
			log.error("Couldn't create root directory for picture upload service:\n{}", e.getMessage());
		}
	}

	@Override
	public List<String> uploadPictures(MultipartFile[] files) {
		List<String> fileNames = new ArrayList<>();

		for (MultipartFile file : files) {
			String fileName = UUID.randomUUID().toString() + ".jpg";

			try {
				Path savePath = storagePath.resolve(fileName);
				Files.copy(file.getInputStream(), savePath);
				fileNames.add(fileName);
				pictureService.savePicture(savePath.toString());
			}
			catch (IOException e) {
				log.error("Couldn't save picture file:\n{}", e.getMessage());
			}
		}

		return fileNames;
	}

	@Override
	public Resource loadPicture(String path) {
		try {
			Path filePath = storagePath.resolve(path);
			Resource resource = new UrlResource(filePath.toUri());
			if (resource.exists() && resource.isReadable()) {
				return resource;
			}
		}
		catch (MalformedURLException e) {
			log.error("Couldn't load resource: {}, cause:\n{}", path, e.getMessage());
		}

		log.error("Resource doesn't exist or isn't readable: {}", path);
		return null;
	}
}
