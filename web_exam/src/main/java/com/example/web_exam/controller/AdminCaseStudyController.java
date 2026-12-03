package com.example.web_exam.controller;

import com.example.web_exam.dto.CaseStudyForm;
import com.example.web_exam.dto.CaseStudyPageResponse;
import com.example.web_exam.dto.CaseStudyResponse;
import com.example.web_exam.exception.DuplicateSlugException;
import com.example.web_exam.service.CaseStudyService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Protected CMS Admin MVC controller for managing studio case studies.
 */
@Controller
@RequestMapping("/admin/case-studies")
public class AdminCaseStudyController {

    private final CaseStudyService caseStudyService;

    public AdminCaseStudyController(CaseStudyService caseStudyService) {
        this.caseStudyService = caseStudyService;
    }

    @GetMapping
    public String listAdminCaseStudies(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean published,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(defaultValue = "newest") String sort,
            Model model
    ) {
        CaseStudyPageResponse pageResponse = caseStudyService.getAdminCaseStudies(
                category, null, null, null, featured, published, q, sort, 0, 50
        );

        model.addAttribute("studies", pageResponse.items());
        model.addAttribute("totalItems", pageResponse.totalItems());
        model.addAttribute("stats", caseStudyService.getAdminStats());
        model.addAttribute("categories", caseStudyService.getAllCategories());
        model.addAttribute("activeQuery", q != null ? q : "");
        model.addAttribute("activeCategory", category != null ? category : "");
        model.addAttribute("activePublished", published);
        model.addAttribute("activeFeatured", featured);
        model.addAttribute("activeSort", sort);
        model.addAttribute("activePage", "admin");
        return "admin/case-studies/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("form", new CaseStudyForm());
        model.addAttribute("isEdit", false);
        model.addAttribute("activePage", "admin");
        return "admin/case-studies/form";
    }

    @PostMapping
    public String create(
            @Valid @ModelAttribute("form") CaseStudyForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            model.addAttribute("activePage", "admin");
            return "admin/case-studies/form";
        }
        try {
            CaseStudyResponse created = caseStudyService.create(form.toRequest());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Created case study \"" + created.title() + "\" successfully.");
            return "redirect:/admin/case-studies";
        } catch (DuplicateSlugException ex) {
            bindingResult.rejectValue("slug", "duplicate.slug", ex.getMessage());
            model.addAttribute("isEdit", false);
            model.addAttribute("activePage", "admin");
            return "admin/case-studies/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        CaseStudyResponse study = caseStudyService.getById(id);
        model.addAttribute("form", CaseStudyForm.fromResponse(study));
        model.addAttribute("isEdit", true);
        model.addAttribute("activePage", "admin");
        return "admin/case-studies/form";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("form") CaseStudyForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        form.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            model.addAttribute("activePage", "admin");
            return "admin/case-studies/form";
        }
        try {
            CaseStudyResponse updated = caseStudyService.update(id, form.toRequest());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Updated case study \"" + updated.title() + "\" successfully.");
            return "redirect:/admin/case-studies";
        } catch (DuplicateSlugException ex) {
            bindingResult.rejectValue("slug", "duplicate.slug", ex.getMessage());
            model.addAttribute("isEdit", true);
            model.addAttribute("activePage", "admin");
            return "admin/case-studies/form";
        }
    }

    @PostMapping("/{id}/toggle-publish")
    public String togglePublish(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        CaseStudyResponse current = caseStudyService.getById(id);
        CaseStudyResponse updated = caseStudyService.updatePublishedStatus(id, !current.published());
        redirectAttributes.addFlashAttribute("successMessage",
                "\"" + updated.title() + "\" is now " + (updated.published() ? "Published" : "Draft") + ".");
        return "redirect:/admin/case-studies";
    }

    @PostMapping("/{id}/toggle-feature")
    public String toggleFeature(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        CaseStudyResponse current = caseStudyService.getById(id);
        CaseStudyResponse updated = caseStudyService.updateFeaturedStatus(id, !current.featured());
        redirectAttributes.addFlashAttribute("successMessage",
                "\"" + updated.title() + "\" " + (updated.featured() ? "marked as Featured." : "removed from Featured."));
        return "redirect:/admin/case-studies";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        CaseStudyResponse existing = caseStudyService.getById(id);
        caseStudyService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Deleted case study \"" + existing.title() + "\".");
        return "redirect:/admin/case-studies";
    }
}
