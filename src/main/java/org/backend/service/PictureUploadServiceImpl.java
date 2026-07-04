package org.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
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
	public List<Long> uploadPictures(MultipartFile[] files) {
		List<Long> pictureIds = new ArrayList<>();

		for (MultipartFile file : files) {
			String fileName = UUID.randomUUID().toString() + ".png";

			try {
				Path savePath = storagePath.resolve(fileName);
				Files.copy(file.getInputStream(), savePath);
				ThumbnailPaths thumbnailPaths = saveThumbnails(savePath, fileName);
				pictureIds.add(pictureService.savePicture(
						savePath.toString(),
						thumbnailPaths.smPath().toString(),
						thumbnailPaths.mdPath().toString()
				).getId());
			}
			catch (IOException e) {
				log.error("Couldn't save picture file:\n{}", e.getMessage());
			}
		}

		return pictureIds;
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

	private ThumbnailPaths saveThumbnails(Path originalPath, String originalFileName) throws IOException {
		BufferedImage originalImage = ImageIO.read(originalPath.toFile());
		if (originalImage == null) {
			throw new IOException("Uploaded file is not a readable image: " + originalFileName);
		}

		Path mdPath = getThumbnailPath(originalFileName, "md");
		Path smPath = getThumbnailPath(originalFileName, "sm");

		saveThumbnail(originalImage, mdPath, 400);
		saveThumbnail(originalImage, smPath, 100);

		return new ThumbnailPaths(smPath, mdPath);
	}

	private void saveThumbnail(BufferedImage originalImage, Path thumbnailPath, int width) throws IOException {
		int height = (int) Math.round((double) originalImage.getHeight() * width / originalImage.getWidth());
		BufferedImage thumbnail = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

		Graphics2D graphics = thumbnail.createGraphics();
		try {
			graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
			graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			graphics.drawImage(originalImage, 0, 0, width, height, null);
		}
		finally {
			graphics.dispose();
		}

		ImageIO.write(thumbnail, "png", thumbnailPath.toFile());
	}

	private Path getThumbnailPath(String originalFileName, String suffix) {
		int extensionStartIndex = originalFileName.lastIndexOf('.');
		String baseName = originalFileName.substring(0, extensionStartIndex);
		String extension = originalFileName.substring(extensionStartIndex);
		return storagePath.resolve(baseName + "-" + suffix + extension);
	}

	private record ThumbnailPaths(Path smPath, Path mdPath) {
	}
}
