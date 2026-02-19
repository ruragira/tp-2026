package io.bootify.my_tp.controller;

import io.bootify.my_tp.model.DepartementDTO;
import io.bootify.my_tp.service.DepartementService;
import io.bootify.my_tp.service.EmployesService;
import io.bootify.my_tp.service.LocalisationService;
import io.bootify.my_tp.util.ReferencedException;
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
@RequestMapping("/departements")
public class DepartementController {

    private final DepartementService departementService;
    private final LocalisationService localisationService;
    private final EmployesService employesService;

    public DepartementController(final DepartementService departementService,
            final LocalisationService localisationService, final EmployesService employesService) {
        this.departementService = departementService;
        this.localisationService = localisationService;
        this.employesService = employesService;
    }

    @ModelAttribute
    public void prepareContext(final Model model) {
        model.addAttribute("localisationIdValues", localisationService.getLocalisationValues());
        model.addAttribute("managerIdValues", employesService.getEmployesValues());
    }

    @GetMapping
    public String list(final Model model) {
        model.addAttribute("departements", departementService.findAll());
        return "departement/list";
    }

    @GetMapping("/add")
    public String add(@ModelAttribute("departement") final DepartementDTO departementDTO) {
        return "departement/add";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute("departement") @Valid final DepartementDTO departementDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "departement/add";
        }
        departementService.create(departementDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("departement.create.success"));
        return "redirect:/departements";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") final Long id, final Model model) {
        model.addAttribute("departement", departementService.get(id));
        return "departement/edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") final Long id,
            @ModelAttribute("departement") @Valid final DepartementDTO departementDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "departement/edit";
        }
        departementService.update(id, departementDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("departement.update.success"));
        return "redirect:/departements";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable(name = "id") final Long id,
            final RedirectAttributes redirectAttributes) {
        try {
            departementService.delete(id);
            redirectAttributes.addFlashAttribute(WebUtils.MSG_INFO, WebUtils.getMessage("departement.delete.success"));
        } catch (final ReferencedException referencedException) {
            redirectAttributes.addFlashAttribute(WebUtils.MSG_ERROR, WebUtils.getMessage(
                    referencedException.getKey(), referencedException.getParams().toArray()));
        }
        return "redirect:/departements";
    }

}
