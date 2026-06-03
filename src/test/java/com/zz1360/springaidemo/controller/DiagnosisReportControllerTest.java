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
import org.springframework.jdbc.core.JdbcTemplate;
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

    @Autowired
    private JdbcTemplate jdbcTemplate;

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
    void agentEndpointGeneratesReportFromNaturalLanguageInstruction() throws Exception {
        String request = """
                {
                  "message": "请生成客户B在2026-05-01到2026-05-10按人员归因的诊断报告"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/reports/agent/diagnosis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportId").isNotEmpty())
                .andExpect(jsonPath("$.previewUrl").value(containsString("/preview")))
                .andExpect(jsonPath("$.aiMode").value("spring-ai-agent"))
                .andReturn();

        ReportGenerationResponse response = objectMapper.readValue(
                result.getResponse().getContentAsString(),
                ReportGenerationResponse.class
        );
        String html = Files.readString(
                Path.of("target/test-reports", response.fileName()),
                StandardCharsets.UTF_8
        );
        assertThat(html)
                .contains("客户B 诊断报告")
                .contains("客诉率")
                .contains("spring-ai-agent-tool");
    }

    @Test
    void formOptionsComeFromConfigurationTables() throws Exception {
        jdbcTemplate.update(
                """
                        insert into diagnosis_object_options (
                            object_type, object_id, object_name, sort_order, enabled
                        ) values (?, ?, ?, ?, ?)
                """,
                "warehouse",
                "W001",
                "配置仓库A",
                20,
                true
        );
        jdbcTemplate.update(
                """
                        insert into attribution_object_type_options (
                            object_type, type_name, sort_order, enabled
                        ) values (?, ?, ?, ?)
                """,
                "device",
                "设备",
                20,
                true
        );
        jdbcTemplate.update(
                """
                        insert into attribution_object_options (
                            object_type, object_id, object_name, sort_order, enabled
                        ) values (?, ?, ?, ?, ?)
                """,
                "device",
                "D001",
                "闸机设备",
                10,
                true
        );

        mockMvc.perform(get("/reports/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("配置仓库A (warehouse / W001)")))
                .andExpect(content().string(containsString("device")))
                .andExpect(content().string(containsString("闸机设备 (D001)")));
    }

    @Test
    void generatesDifferentReportContentForDifferentInputs() throws Exception {
        ReportGenerationResponse customerResponse = generateReport("""
                {
                  "diagnosisObjectType": "customer",
                  "diagnosisObjectId": "C002",
                  "diagnosisObjectName": "客户B",
                  "attributionObjectType": "person",
                  "startDate": "2026-05-01",
                  "endDate": "2026-05-10"
                }
                """);
        ReportGenerationResponse venueResponse = generateReport("""
                {
                  "diagnosisObjectType": "venue",
                  "diagnosisObjectId": "V001",
                  "diagnosisObjectName": "一号场地",
                  "attributionObjectType": "aoi",
                  "startDate": "2026-05-01",
                  "endDate": "2026-05-10"
                }
                """);

        String customerHtml = Files.readString(
                Path.of("target/test-reports", customerResponse.fileName()),
                StandardCharsets.UTF_8
        );
        String venueHtml = Files.readString(
                Path.of("target/test-reports", venueResponse.fileName()),
                StandardCharsets.UTF_8
        );

        assertThat(customerHtml)
                .contains("客户B 诊断报告")
                .contains("复购率")
                .contains("客诉率")
                .doesNotContain("拥堵指数");
        assertThat(venueHtml)
                .contains("一号场地 诊断报告")
                .contains("拥堵指数")
                .contains("入口区域")
                .doesNotContain("复购率");
        assertThat(customerHtml).isNotEqualTo(venueHtml);
    }

    @Test
    void formSubmitsReportTaskForBackgroundGeneration() throws Exception {
        mockMvc.perform(get("/reports/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("新建报告任务")))
                .andExpect(content().string(containsString("客户A")))
                .andExpect(content().string(containsString("按日汇总")))
                .andExpect(content().string(containsString("综合诊断")))
                .andExpect(content().string(containsString("标准敏感度")))
                .andExpect(content().string(containsString("标准报告")));

        mockMvc.perform(post("/reports")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("diagnosisObjectKey", "customer|C001|客户A")
                        .param("attributionObjectType", "person")
                        .param("attributionObjectIds", "P001")
                        .param("startDate", "2026-05-01")
                        .param("endDate", "2026-05-10")
                        .param("reportGranularity", "WEEKLY")
                        .param("analysisFocus", "ANOMALY")
                        .param("anomalySensitivity", "HIGH")
                        .param("reportDetailLevel", "FULL"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        Integer savedSelections = jdbcTemplate.queryForObject(
                """
                        select count(*)
                        from report_request_parameters
                        where option_value in ('WEEKLY', 'ANOMALY', 'HIGH', 'FULL')
                        """,
                Integer.class
        );
        assertThat(savedSelections).isEqualTo(4);

        mockMvc.perform(get("/?status=PENDING"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("报告未生成")));
    }

    @Test
    void rejectsDisabledOrUnknownFormOptions() throws Exception {
        mockMvc.perform(post("/reports")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("diagnosisObjectKey", "customer|C001|客户A")
                        .param("attributionObjectType", "missing")
                        .param("startDate", "2026-05-01")
                        .param("endDate", "2026-05-10")
                        .param("reportGranularity", "DAILY")
                        .param("analysisFocus", "COMPREHENSIVE")
                        .param("anomalySensitivity", "STANDARD")
                        .param("reportDetailLevel", "STANDARD"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("请选择有效的归因对象类型")));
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

    private ReportGenerationResponse generateReport(String request) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/reports/diagnosis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), ReportGenerationResponse.class);
    }
}
