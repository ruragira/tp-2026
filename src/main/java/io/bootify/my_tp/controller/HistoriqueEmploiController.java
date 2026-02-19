package io.bootify.my_tp.controller;

import io.bootify.my_tp.model.HistoriqueEmploiDTO;
import io.bootify.my_tp.service.DepartementService;
import io.bootify.my_tp.service.EmploiService;
import io.bootify.my_tp.service.EmployesService;
import io.bootify.my_tp.service.HistoriqueEmploiService;
import io.bootify.my_tp.util.WebUtils;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/historiqueEmplois")
public class HistoriqueEmploiController {

    private final HistoriqueEmploiService historiqueEmploiService;
    private final EmployesService employesService;
    private final DepartementService departementService;
    private final EmploiService emploiService;

    public HistoriqueEmploiController(final HistoriqueEmploiService historiqueEmploiService,
            final EmployesService employesService, final DepartementService departementService,
            final EmploiService emploiService) {
        this.historiqueEmploiService = historiqueEmploiService;
        this.employesService = employesService;
        this.departementService = departementService;
        this.emploiService = emploiService;
    }

    @ModelAttribute
    public void prepareContext(final Model model) {
        model.addAttribute("employesIdValues", employesService.getEmployesValues());
        model.addAttribute("dapartementIdValues", departementService.getDepartementValues());
        model.addAttribute("emploiIdValues", emploiService.getEmploiValues());
    }

    @GetMapping
    public String list(final Model model) {
        model.addAttribute("historiqueEmplois", historiqueEmploiService.findAll());
        return "historiqueEmploi/list";
    }

    @GetMapping("/add")
    public String add(
            @ModelAttribute("historiqueEmploi") final HistoriqueEmploiDTO historiqueEmploiDTO) {
        return "historiqueEmploi/add";
    }

    @PostMapping("/add")
    public String add(
            @ModelAttribute("historiqueEmploi") @Valid final HistoriqueEmploiDTO historiqueEmploiDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "historiqueEmploi/add";
        }
        historiqueEmploiService.create(historiqueEmploiDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("historiqueEmploi.create.success"));
        return "redirect:/historiqueEmplois";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") final Long id, final Model model) {
        model.addAttribute("historiqueEmploi", historiqueEmploiService.get(id));
        return "historiqueEmploi/edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") final Long id,
            @ModelAttribute("historiqueEmploi") @Valid final HistoriqueEmploiDTO historiqueEmploiDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "historiqueEmploi/edit";
        }
        historiqueEmploiService.update(id, historiqueEmploiDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("historiqueEmploi.update.success"));
        return "redirect:/historiqueEmplois";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable(name = "id") final Long id,
            final RedirectAttributes redirectAttributes) {
        historiqueEmploiService.delete(id);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_INFO, WebUtils.getMessage("historiqueEmploi.delete.success"));
        return "redirect:/historiqueEmplois";
    }

}
