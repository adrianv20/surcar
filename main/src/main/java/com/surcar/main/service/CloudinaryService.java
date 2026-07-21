package com.surcar.main.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.surcar.main.exception.ValidationException;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    @Value("${cloudinary.folder:vehicles}")
    private String folder;

    public List<String> uploadImages(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new ValidationException("No images were provided");
        }

        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                throw new ValidationException("One of the images is empty");
            }

            try {
                Map<String, Object> options = ObjectUtils.asMap(
                        "folder", folder,
                        "resource_type", "image");
                Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(), options);
                Object secureUrl = result.get("secure_url");
                if (secureUrl == null) {
                    throw new ValidationException("Cloudinary did not return an image URL");
                }
                urls.add(secureUrl.toString());
            } catch (IOException ex) {
                throw new ValidationException("Failed to upload image to Cloudinary");
            }
        }

        return urls;
    }

    public void deleteImage(String imageUrl) {
        if (imageUrl == null || imageUrl.isEmpty()) {
            return;
        }

        try {
            String publicId = extractPublicId(imageUrl);
            if (publicId != null && !publicId.isEmpty()) {
                System.out.println("Destroying Cloudinary image with public_id: " + publicId);
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            }
        } catch (IOException ex) {
            System.err.println("Failed to delete image from Cloudinary: " + ex.getMessage());
        }
    }

    private String extractPublicId(String url) {
        try {
            String[] parts = url.split("/upload/");
            if (parts.length < 2) {
                return null;
            }
            
            String path = parts[1];
            
            if (path.startsWith("v")) {
                int firstSlash = path.indexOf('/');
                if (firstSlash != -1) {
                    path = path.substring(firstSlash + 1);
                }
            }
            
            int lastDot = path.lastIndexOf('.');
            if (lastDot != -1) {
                path = path.substring(0, lastDot);
            }
            
            return path;
        } catch (Exception e) {
            return null;
        }
    }
}
