package io.bootify.my_tp.controller;

import io.bootify.my_tp.model.EmploiDTO;
import io.bootify.my_tp.service.EmploiService;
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
@RequestMapping("/emplois")
public class EmploiController {

    private final EmploiService emploiService;

    public EmploiController(final EmploiService emploiService) {
        this.emploiService = emploiService;
    }

    @GetMapping
    public String list(final Model model) {
        model.addAttribute("emplois", emploiService.findAll());
        return "emploi/list";
    }

    @GetMapping("/add")
    public String add(@ModelAttribute("emploi") final EmploiDTO emploiDTO) {
        return "emploi/add";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute("emploi") @Valid final EmploiDTO emploiDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "emploi/add";
        }
        emploiService.create(emploiDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("emploi.create.success"));
        return "redirect:/emplois";
    }

    @GetMapping("/edit/{idJob}")
    public String edit(@PathVariable(name = "idJob") final Long idJob, final Model model) {
        model.addAttribute("emploi", emploiService.get(idJob));
        return "emploi/edit";
    }

    @PostMapping("/edit/{idJob}")
    public String edit(@PathVariable(name = "idJob") final Long idJob,
            @ModelAttribute("emploi") @Valid final EmploiDTO emploiDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "emploi/edit";
        }
        emploiService.update(idJob, emploiDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("emploi.update.success"));
        return "redirect:/emplois";
    }

    @PostMapping("/delete/{idJob}")
    public String delete(@PathVariable(name = "idJob") final Long idJob,
            final RedirectAttributes redirectAttributes) {
        try {
            emploiService.delete(idJob);
            redirectAttributes.addFlashAttribute(WebUtils.MSG_INFO, WebUtils.getMessage("emploi.delete.success"));
        } catch (final ReferencedException referencedException) {
            redirectAttributes.addFlashAttribute(WebUtils.MSG_ERROR, WebUtils.getMessage(
                    referencedException.getKey(), referencedException.getParams().toArray()));
        }
        return "redirect:/emplois";
    }

}
