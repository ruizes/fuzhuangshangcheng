package com.ldl.springboottest.controller;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.*;

@RestController
@CrossOrigin
@RequestMapping("/fitting")
public class FittingRoomController {

    private final String UPLOAD_DIR = "uploads/user-photos/";
    private final String CLOTHING_IMAGES_DIR = "clothing-images/";

    public FittingRoomController() {
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
    }

    @PostMapping("/upload-photo")
    public Map<String, Object> uploadPhoto(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        
        if (file.isEmpty()) {
            result.put("success", false);
            result.put("message", "请选择要上传的照片");
            return result;
        }

        try {
            String originalFilename = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            String newFilename = "user_" + sdf.format(new Date()) + "_" + UUID.randomUUID().toString().substring(0, 8) + fileExtension;
            
            Path path = Paths.get(UPLOAD_DIR + newFilename);
            Files.write(path, file.getBytes());
            
            String photoUrl = "/fitting/photo/" + newFilename;
            
            result.put("success", true);
            result.put("message", "照片上传成功");
            result.put("photoUrl", photoUrl);
            result.put("filename", newFilename);
            
        } catch (IOException e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "照片上传失败：" + e.getMessage());
        }
        
        return result;
    }

    @GetMapping("/photo/{filename}")
    public ResponseEntity<byte[]> getPhoto(@PathVariable("filename") String filename) {
        try {
            Path path = Paths.get(UPLOAD_DIR + filename);
            if (Files.exists(path)) {
                byte[] image = Files.readAllBytes(path);
                String contentType = getContentType(filename);
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(image);
            }
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/clothing-list")
    public Map<String, Object> getClothingList(@RequestParam(value = "category", required = false) String category) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> clothingList = new ArrayList<>();
        
        clothingList.add(createClothingItem(1, "白色T恤", "tops", "/fitting/clothing/tshirt-white.png", 29.9, "S,M,L,XL"));
        clothingList.add(createClothingItem(2, "黑色T恤", "tops", "/fitting/clothing/tshirt-black.png", 29.9, "S,M,L,XL"));
        clothingList.add(createClothingItem(3, "蓝色衬衫", "tops", "/fitting/clothing/shirt-blue.png", 59.9, "S,M,L,XL"));
        clothingList.add(createClothingItem(4, "红色连衣裙", "dresses", "/fitting/clothing/dress-red.png", 99.9, "S,M,L"));
        clothingList.add(createClothingItem(5, "黑色连衣裙", "dresses", "/fitting/clothing/dress-black.png", 129.9, "S,M,L,XL"));
        clothingList.add(createClothingItem(6, "蓝色牛仔裤", "bottoms", "/fitting/clothing/jeans-blue.png", 79.9, "28,29,30,31,32"));
        clothingList.add(createClothingItem(7, "黑色西裤", "bottoms", "/fitting/clothing/pants-black.png", 89.9, "29,30,31,32,33"));
        clothingList.add(createClothingItem(8, "灰色外套", "outerwear", "/fitting/clothing/jacket-gray.png", 199.9, "S,M,L,XL"));
        
        if (category != null && !category.isEmpty() && !category.equals("all")) {
            List<Map<String, Object>> filteredList = new ArrayList<>();
            for (Map<String, Object> item : clothingList) {
                if (category.equals(item.get("category"))) {
                    filteredList.add(item);
                }
            }
            clothingList = filteredList;
        }
        
        result.put("success", true);
        result.put("data", clothingList);
        return result;
    }

    @GetMapping("/categories")
    public Map<String, Object> getCategories() {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, String>> categories = new ArrayList<>();
        
        categories.add(createCategory("all", "全部"));
        categories.add(createCategory("tops", "上衣"));
        categories.add(createCategory("dresses", "连衣裙"));
        categories.add(createCategory("bottoms", "下装"));
        categories.add(createCategory("outerwear", "外套"));
        
        result.put("success", true);
        result.put("data", categories);
        return result;
    }

    @GetMapping("/clothing/{filename}")
    public ResponseEntity<byte[]> getClothingImage(@PathVariable("filename") String filename) {
        try {
            ClassPathResource resource = new ClassPathResource("static/clothing-images/" + filename);
            if (resource.exists()) {
                byte[] image = Files.readAllBytes(Paths.get(resource.getURI()));
                String contentType = getContentType(filename);
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(image);
            }
            return ResponseEntity.notFound().build();
        } catch (IOException e) {
            return ResponseEntity.status(500).build();
        }
    }

    private Map<String, Object> createClothingItem(int id, String name, String category, String imageUrl, double price, String sizes) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", id);
        item.put("name", name);
        item.put("category", category);
        item.put("imageUrl", imageUrl);
        item.put("price", price);
        item.put("sizes", sizes.split(","));
        return item;
    }

    private Map<String, String> createCategory(String id, String name) {
        Map<String, String> category = new HashMap<>();
        category.put("id", id);
        category.put("name", name);
        return category;
    }

    private String getContentType(String filename) {
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        switch (extension) {
            case "png":
                return "image/png";
            case "jpg":
            case "jpeg":
                return "image/jpeg";
            case "gif":
                return "image/gif";
            default:
                return "application/octet-stream";
        }
    }
}
