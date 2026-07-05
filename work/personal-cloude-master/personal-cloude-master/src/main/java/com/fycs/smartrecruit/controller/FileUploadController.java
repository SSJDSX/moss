package com.fycs.smartrecruit.controller;

import cn.hutool.json.JSONObject;
import com.fycs.smartrecruit.common.ResultDTO;
import com.fycs.smartrecruit.utils.LocalFileStorageUtil;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/sys/file")
public class FileUploadController {

    /**
     * @description Store an uploaded file and return metadata.
     * @param file uploaded file
     * @param category upload category
     * @return wrapped API response
     */
    @PostMapping("/upload")
    public ResultDTO<JSONObject> upload(@RequestParam("file") MultipartFile file,
                                        @RequestParam(value = "category", required = false) String category) {
        LocalFileStorageUtil.StoredFile storedFile = LocalFileStorageUtil.save(file, category);
        JSONObject result = new JSONObject();
        result.set("url", storedFile.url());
        result.set("originalFilename", storedFile.originalFilename());
        result.set("contentType", storedFile.contentType());
        result.set("size", storedFile.size());
        return ResultDTO.success(result);
    }
}
