package com.nt.controller;

import com.nt.common.enums.UserTypeEnum;
import com.nt.facade.AdminNoticeFacade;
import com.nt.filter.AdminAuthRequired;
import com.nt.model.req.PageRequestVO;
import com.nt.model.req.admin.AppNoticeListRequestVO;
import com.nt.model.req.admin.UpdateAppNoticeVO;
import com.nt.model.res.PageResponseVO;
import com.nt.model.res.admin.AppNoticeResVO;
import com.nt.telegram.FileUploadBot;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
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
    private static final String chatId = "6837861191";
    @Resource
    private FileUploadBot fileUploadBot;

    @PostMapping("/upload/tg")
    @ApiOperation(value = "telegram方式上传，返回fileId")
    @AdminAuthRequired(userTypes = {UserTypeEnum.MANAGER, UserTypeEnum.MANAGER_OPERATOR, UserTypeEnum.AGENT, UserTypeEnum.AGENT_OPERATOR})
    public String uploadTg(@RequestParam("photo") MultipartFile photo) {
        try {
            // 将 MultipartFile 转换为 File
            File file = convertMultiPartToFile(photo);
            SendPhoto sendPhoto = new SendPhoto();
            sendPhoto.setChatId(chatId);
            sendPhoto.setPhoto(new InputFile(new File(file.getAbsolutePath())));
            Message response = fileUploadBot.execute(sendPhoto);
            String fileId = response.getPhoto().get(0).getFileId();
            if (fileId != null) {
                return fileId;
            }
        } catch (Exception e) {
            log.error("Upload tg file error. ", e);
        }

        return "";
    }


    private File convertMultiPartToFile(MultipartFile file) throws IOException {
        File convFile = new File(System.getProperty("java.io.tmpdir") + "/" + file.getOriginalFilename());
        file.transferTo(convFile);
        return convFile;
    }
}
