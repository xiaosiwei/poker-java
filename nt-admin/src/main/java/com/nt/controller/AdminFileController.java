package com.nt.controller;

import com.nt.common.enums.UserTypeEnum;
import com.nt.components.TelegramSenderCommon;
import com.nt.filter.AdminAuthRequired;
import com.nt.repository.telegram.AppTelegramBotRepository;
import com.nt.repository.telegram.domain.AppTelegramBotDO;
import com.nt.utils.AdminServletUtils;
import com.obs.services.ObsClient;
import com.obs.services.model.CreateBucketRequest;
import com.obs.services.model.PutObjectRequest;
import com.obs.services.model.PutObjectResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.methods.stickers.UploadStickerFile;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/api/admin/file")
@Api(value = "Notice相关接口", tags = "Admin")
public class AdminFileController {
    @Resource
    private ObsClient obsClient;
    @Value("${huawei.bucketName}")
    private String bucketName;

    @PostMapping("/upload")
    @ApiOperation(value = "上传文件，并返回url")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR, UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public String upload(@RequestParam("photo") MultipartFile photo) {
        try {
            // 将 MultipartFile 转换为 File
            File file = convertMultiPartToFile(photo);

            PutObjectRequest request = new PutObjectRequest();
            request.setBucketName(bucketName);
            request.setObjectKey(String.valueOf(System.currentTimeMillis()));
            request.setFile(file);
            PutObjectResult result = obsClient.putObject(request);
            return result.getObjectUrl();
        } catch (Exception e) {
            log.error("Upload file error. ", e);
        }

        return "";
    }

    private File convertMultiPartToFile(MultipartFile file) throws IOException {
        File convFile = new File(System.getProperty("java.io.tmpdir") + "/" + file.getOriginalFilename());
        file.transferTo(convFile);
        return convFile;
    }
}
