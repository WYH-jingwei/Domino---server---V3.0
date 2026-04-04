package com.domino.controller;

import com.domino.service.FileProcessService;
import com.domino.service.PhoneticQueryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * FileController的单元测试类
 */
@ExtendWith(MockitoExtension.class)
public class FileControllerTest {

    @Mock
    private PhoneticQueryService phoneticQueryService;

    @Mock
    private FileProcessService fileProcessService;

    @InjectMocks
    private FileController fileController;

    private MockMvc mockMvc;

    @Test
    public void testGetUploadLimits() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(fileController).build();

        mockMvc.perform(get("/api/files/upload/limits"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.maxFileSize").value(10))
                .andExpect(jsonPath("$.maxWordCount").value(1000));
    }

    @Test
    public void testUploadFile() throws Exception {
        // 创建模拟文件
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "hello world".getBytes()
        );

        mockMvc = MockMvcBuilders.standaloneSetup(fileController).build();

        mockMvc.perform(multipart("/api/files/upload").file(file))
                .andExpect(status().isOk());

        // 验证服务方法是否被调用
        verify(fileProcessService, times(1)).validateFile(file);
    }
}