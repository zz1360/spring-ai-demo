package com.zz1360.springaidemo.controller;

import com.zz1360.springaidemo.dto.DiagnosisReportRequest;
import com.zz1360.springaidemo.dto.ReportCreationForm;
import com.zz1360.springaidemo.model.DateRange;
import com.zz1360.springaidemo.model.ReportStatus;
import com.zz1360.springaidemo.repository.MetricRepository;
import com.zz1360.springaidemo.repository.ReportParameterRepository;
import com.zz1360.springaidemo.service.ReportRequestService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReportPageController {

    private final ReportRequestService reportRequestService;
    private final MetricRepository metricRepository;
    private final ReportParameterRepository reportParameterRepository;

    public ReportPageController(
            ReportRequestService reportRequestService,
            MetricRepository metricRepository,
            ReportParameterRepository reportParameterRepository
    ) {
        this.reportRequestService = reportRequestService;
        this.metricRepository = metricRepository;
        this.reportParameterRepository = reportParameterRepository;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) ReportStatus status, Model model) {
        model.addAttribute("reports", reportRequestService.listReports(status));
        model.addAttribute("statusFilter", status);
        model.addAttribute("statuses", ReportStatus.values());
        return "index";
    }

    @GetMapping("/reports/new")
    public String newReport(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", defaultForm());
        }
        addFormOptions(model);
        return "new-report";
    }

    @PostMapping("/reports")
    public String submitReport(
            @Valid @ModelAttribute("form") ReportCreationForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        validateObjectSelections(form, bindingResult);
        validateReportParameters(form, bindingResult);
        if (bindingResult.hasErrors()) {
            addFormOptions(model);
            return "new-report";
        }

        String requestId = reportRequestService.submit(form.toRequest());
        redirectAttributes.addFlashAttribute("message", "报告任务已提交，正在后台生成。任务ID：" + requestId);
        return "redirect:/";
    }

    private ReportCreationForm defaultForm() {
        ReportCreationForm form = new ReportCreationForm();
        metricRepository.findDiagnosisObjectOptions().stream()
                .findFirst()
                .ifPresent(option -> form.setDiagnosisObjectKey(option.key()));
        metricRepository.findAttributionObjectTypes().stream()
                .findFirst()
                .ifPresent(form::setAttributionObjectType);
        DateRange dateRange = metricRepository.findAvailableDateRange();
        form.setStartDate(dateRange.startDate());
        form.setEndDate(dateRange.endDate());
        reportParameterRepository.findDefaultValue(DiagnosisReportRequest.REPORT_GRANULARITY)
                .ifPresent(form::setReportGranularity);
        reportParameterRepository.findDefaultValue(DiagnosisReportRequest.ANALYSIS_FOCUS)
                .ifPresent(form::setAnalysisFocus);
        reportParameterRepository.findDefaultValue(DiagnosisReportRequest.ANOMALY_SENSITIVITY)
                .ifPresent(form::setAnomalySensitivity);
        reportParameterRepository.findDefaultValue(DiagnosisReportRequest.REPORT_DETAIL_LEVEL)
                .ifPresent(form::setReportDetailLevel);
        return form;
    }

    private void addFormOptions(Model model) {
        model.addAttribute("diagnosisObjects", metricRepository.findDiagnosisObjectOptions());
        model.addAttribute("attributionTypes", metricRepository.findAttributionObjectTypes());
        model.addAttribute("attributionObjects", metricRepository.findAttributionObjectOptions());
        model.addAttribute("reportGranularityOptions",
                reportParameterRepository.findEnabledOptions(DiagnosisReportRequest.REPORT_GRANULARITY));
        model.addAttribute("analysisFocusOptions",
                reportParameterRepository.findEnabledOptions(DiagnosisReportRequest.ANALYSIS_FOCUS));
        model.addAttribute("anomalySensitivityOptions",
                reportParameterRepository.findEnabledOptions(DiagnosisReportRequest.ANOMALY_SENSITIVITY));
        model.addAttribute("reportDetailLevelOptions",
                reportParameterRepository.findEnabledOptions(DiagnosisReportRequest.REPORT_DETAIL_LEVEL));
    }

    private void validateReportParameters(ReportCreationForm form, BindingResult bindingResult) {
        validateReportParameter(
                bindingResult,
                "reportGranularity",
                DiagnosisReportRequest.REPORT_GRANULARITY,
                form.getReportGranularity()
        );
        validateReportParameter(
                bindingResult,
                "analysisFocus",
                DiagnosisReportRequest.ANALYSIS_FOCUS,
                form.getAnalysisFocus()
        );
        validateReportParameter(
                bindingResult,
                "anomalySensitivity",
                DiagnosisReportRequest.ANOMALY_SENSITIVITY,
                form.getAnomalySensitivity()
        );
        validateReportParameter(
                bindingResult,
                "reportDetailLevel",
                DiagnosisReportRequest.REPORT_DETAIL_LEVEL,
                form.getReportDetailLevel()
        );
    }

    private void validateObjectSelections(ReportCreationForm form, BindingResult bindingResult) {
        String[] diagnosisObjectParts = form.getDiagnosisObjectKey() == null
                ? new String[0]
                : form.getDiagnosisObjectKey().split("\\|", 3);
        if (diagnosisObjectParts.length == 3
                && !metricRepository.isDiagnosisObjectEnabled(diagnosisObjectParts[0], diagnosisObjectParts[1])) {
            bindingResult.rejectValue("diagnosisObjectKey", "invalid", "请选择有效的诊断对象");
        }

        if (form.getAttributionObjectType() != null
                && !form.getAttributionObjectType().isBlank()
                && !metricRepository.isAttributionObjectTypeEnabled(form.getAttributionObjectType())) {
            bindingResult.rejectValue("attributionObjectType", "invalid", "请选择有效的归因对象类型");
        }

        if (form.getAttributionObjectType() != null
                && !form.getAttributionObjectType().isBlank()
                && !metricRepository.areAttributionObjectsEnabled(
                form.getAttributionObjectType(),
                form.getAttributionObjectIds()
        )) {
            bindingResult.rejectValue("attributionObjectIds", "invalid", "请选择有效的归因对象");
        }
    }

    private void validateReportParameter(
            BindingResult bindingResult,
            String fieldName,
            String parameterCode,
            String optionValue
    ) {
        if (optionValue != null
                && !optionValue.isBlank()
                && !reportParameterRepository.isEnabledOption(parameterCode, optionValue)) {
            bindingResult.rejectValue(fieldName, "invalid", "请选择有效的配置项");
        }
    }
}
