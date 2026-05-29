package com.zz1360.springaidemo.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zz1360.springaidemo.dto.ReportGenerationResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "app.reports.output-dir=target/test-reports",
        "spring.ai.model.chat=none",
        "app.ai.enabled=false"
})
class DiagnosisReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void generatesReportAndServesDownloadAndPreview() throws Exception {
        String request = """
                {
                  "diagnosisObjectType": "customer",
                  "diagnosisObjectId": "C001",
                  "diagnosisObjectName": "客户A",
                  "attributionObjectType": "person",
                  "attributionObjectIds": ["P001", "P002"],
                  "startDate": "2026-05-01",
                  "endDate": "2026-05-10"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/reports/diagnosis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportId").isNotEmpty())
                .andExpect(jsonPath("$.downloadUrl").value(containsString("/download")))
                .andExpect(jsonPath("$.previewUrl").value(containsString("/preview")))
                .andExpect(jsonPath("$.aiMode").value("mock"))
                .andReturn();

        ReportGenerationResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ReportGenerationResponse.class
        );
        Path reportPath = Path.of("target/test-reports", response.fileName());
        assertThat(reportPath).exists();
        String html = Files.readString(reportPath, StandardCharsets.UTF_8);
        assertThat(html)
                .contains("客户A 诊断报告")
                .contains("归因对象影响排名")
                .contains("智能摘要");

        mockMvc.perform(get(response.downloadUrl()))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("attachment")))
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("text/html")));

        mockMvc.perform(get(response.previewUrl()))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("inline")))
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, containsString("text/html")));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("诊断报告任务")))
                .andExpect(content().string(containsString("诊断报告 - 客户A")))
                .andExpect(content().string(containsString(response.previewUrl())));
    }

    @Test
    void formSubmitsReportTaskForBackgroundGeneration() throws Exception {
        mockMvc.perform(get("/reports/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("新建报告任务")))
                .andExpect(content().string(containsString("客户A")));

        mockMvc.perform(post("/reports")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("diagnosisObjectKey", "customer|C001|客户A")
                        .param("attributionObjectType", "person")
                        .param("attributionObjectIds", "P001")
                        .param("startDate", "2026-05-01")
                        .param("endDate", "2026-05-10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        mockMvc.perform(get("/?status=PENDING"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("报告未生成")));
    }

    @Test
    void rejectsInvalidDateRange() throws Exception {
        String request = """
                {
                  "diagnosisObjectType": "customer",
                  "diagnosisObjectId": "C001",
                  "attributionObjectType": "person",
                  "startDate": "2026-05-10",
                  "endDate": "2026-05-01"
                }
                """;

        mockMvc.perform(post("/api/reports/diagnosis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").value("startDate must be earlier than or equal to endDate"));
    }
}
