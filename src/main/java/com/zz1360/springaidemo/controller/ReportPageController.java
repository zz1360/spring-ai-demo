package com.zz1360.springaidemo.controller;

import com.zz1360.springaidemo.dto.ReportCreationForm;
import com.zz1360.springaidemo.model.DateRange;
import com.zz1360.springaidemo.model.ReportStatus;
import com.zz1360.springaidemo.repository.MetricRepository;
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

    public ReportPageController(ReportRequestService reportRequestService, MetricRepository metricRepository) {
        this.reportRequestService = reportRequestService;
        this.metricRepository = metricRepository;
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
        return form;
    }

    private void addFormOptions(Model model) {
        model.addAttribute("diagnosisObjects", metricRepository.findDiagnosisObjectOptions());
        model.addAttribute("attributionTypes", metricRepository.findAttributionObjectTypes());
        model.addAttribute("attributionObjects", metricRepository.findAttributionObjectOptions());
    }
}
