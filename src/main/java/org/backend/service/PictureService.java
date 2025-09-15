package org.backend.service;

import org.backend.model.Picture;

public interface PictureService {
	public Picture savePicture(String path);

	public Picture getPicture(long id);

	public void deletePicture(long id);
}
