package org.backend.controller;

import lombok.RequiredArgsConstructor;
import org.backend.service.PictureUploadServiceImpl;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/pictures")
@CrossOrigin
@RequiredArgsConstructor
public class FileController {

	private final PictureUploadServiceImpl pictureUploadService;

	@GetMapping("/")
	public ResponseEntity<Resource> getPicture(@RequestParam("i") String path) {
		return ResponseEntity.ok(pictureUploadService.loadPicture(path));
	}

	@PostMapping("/upload")
	@PreAuthorize("hasRole('ROLE_WORKER') || hasRole('ROLE_ADMIN')")
	public ResponseEntity<List<String>> uploadPictures(@RequestParam MultipartFile[] pictures) {
		List<String> pictureList = pictureUploadService.uploadPictures(pictures);
		return ResponseEntity.ok(pictureList);
	}
}
