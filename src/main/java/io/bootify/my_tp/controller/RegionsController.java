package io.bootify.my_tp.controller;

import io.bootify.my_tp.model.RegionsDTO;
import io.bootify.my_tp.service.RegionsService;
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
@RequestMapping("/regionss")
public class RegionsController {

    private final RegionsService regionsService;

    public RegionsController(final RegionsService regionsService) {
        this.regionsService = regionsService;
    }

    @GetMapping
    public String list(final Model model) {
        model.addAttribute("regionses", regionsService.findAll());
        return "regions/list";
    }

    @GetMapping("/add")
    public String add(@ModelAttribute("regions") final RegionsDTO regionsDTO) {
        return "regions/add";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute("regions") @Valid final RegionsDTO regionsDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "regions/add";
        }
        regionsService.create(regionsDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("regions.create.success"));
        return "redirect:/regionss";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") final Long id, final Model model) {
        model.addAttribute("regions", regionsService.get(id));
        return "regions/edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") final Long id,
            @ModelAttribute("regions") @Valid final RegionsDTO regionsDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "regions/edit";
        }
        regionsService.update(id, regionsDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("regions.update.success"));
        return "redirect:/regionss";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable(name = "id") final Long id,
            final RedirectAttributes redirectAttributes) {
        try {
            regionsService.delete(id);
            redirectAttributes.addFlashAttribute(WebUtils.MSG_INFO, WebUtils.getMessage("regions.delete.success"));
        } catch (final ReferencedException referencedException) {
            redirectAttributes.addFlashAttribute(WebUtils.MSG_ERROR, WebUtils.getMessage(
                    referencedException.getKey(), referencedException.getParams().toArray()));
        }
        return "redirect:/regionss";
    }

}
