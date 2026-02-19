package io.bootify.my_tp.controller;

import io.bootify.my_tp.model.EmployesDTO;
import io.bootify.my_tp.service.DepartementService;
import io.bootify.my_tp.service.EmploiService;
import io.bootify.my_tp.service.EmployesService;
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
@RequestMapping("/employess")
public class EmployesController {

    private final EmployesService employesService;
    private final DepartementService departementService;
    private final EmploiService emploiService;

    public EmployesController(final EmployesService employesService,
            final DepartementService departementService, final EmploiService emploiService) {
        this.employesService = employesService;
        this.departementService = departementService;
        this.emploiService = emploiService;
    }

    @ModelAttribute
    public void prepareContext(final Model model) {
        model.addAttribute("departementIdValues", departementService.getDepartementValues());
        model.addAttribute("emploiIdValues", emploiService.getEmploiValues());
        model.addAttribute("managerIdValues", employesService.getEmployesValues());
    }

    @GetMapping
    public String list(final Model model) {
        model.addAttribute("employeses", employesService.findAll());
        return "employes/list";
    }

    @GetMapping("/add")
    public String add(@ModelAttribute("employes") final EmployesDTO employesDTO) {
        return "employes/add";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute("employes") @Valid final EmployesDTO employesDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "employes/add";
        }
        employesService.create(employesDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("employes.create.success"));
        return "redirect:/employess";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") final Long id, final Model model) {
        model.addAttribute("employes", employesService.get(id));
        return "employes/edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") final Long id,
            @ModelAttribute("employes") @Valid final EmployesDTO employesDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "employes/edit";
        }
        employesService.update(id, employesDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("employes.update.success"));
        return "redirect:/employess";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable(name = "id") final Long id,
            final RedirectAttributes redirectAttributes) {
        try {
            employesService.delete(id);
            redirectAttributes.addFlashAttribute(WebUtils.MSG_INFO, WebUtils.getMessage("employes.delete.success"));
        } catch (final ReferencedException referencedException) {
            redirectAttributes.addFlashAttribute(WebUtils.MSG_ERROR, WebUtils.getMessage(
                    referencedException.getKey(), referencedException.getParams().toArray()));
        }
        return "redirect:/employess";
    }

}
