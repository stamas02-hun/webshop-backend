package org.backend.service;

import lombok.RequiredArgsConstructor;
import org.backend.exception.PictureNotFoundException;
import org.backend.model.Picture;
import org.backend.repository.PictureRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PictureServiceImpl implements PictureService {

	private final PictureRepository pictureRepository;

	@Override
	public Picture savePicture(String path, String pathSm, String pathMd) {
		Picture picture = new Picture(path, pathSm, pathMd);
		return pictureRepository.save(picture);
	}

	@Override
	public Picture getPicture(long id) {
		return pictureRepository.findById(id).orElseThrow(() -> new PictureNotFoundException("Picture (ID=" + id + ") not found"));
	}

	@Override
	public void deletePicture(long id) {
		Picture picture = pictureRepository.findById(id).orElseThrow(() -> new PictureNotFoundException("Picture (ID=" + id + ") not found"));
		pictureRepository.delete(picture);
	}
}
