package com.nt.service;

import com.obs.services.ObsClient;
import com.obs.services.model.PutObjectRequest;
import com.obs.services.model.PutObjectResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;

@Service
public class FileService {
    @Resource
    private ObsClient obsClient;
    @Value("${huawei.bucketName}")
    private String bucketName;

    public String upload(File file) {
        PutObjectRequest request = new PutObjectRequest();
        request.setBucketName(bucketName);
        request.setObjectKey(System.currentTimeMillis() + file.getName());
        request.setFile(file);
        PutObjectResult result = obsClient.putObject(request);
        return result.getObjectUrl();
    }
}
