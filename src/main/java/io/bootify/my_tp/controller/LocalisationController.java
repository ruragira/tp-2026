package io.bootify.my_tp.controller;

import io.bootify.my_tp.model.LocalisationDTO;
import io.bootify.my_tp.service.LocalisationService;
import io.bootify.my_tp.service.PaysService;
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
@RequestMapping("/localisations")
public class LocalisationController {

    private final LocalisationService localisationService;
    private final PaysService paysService;

    public LocalisationController(final LocalisationService localisationService,
            final PaysService paysService) {
        this.localisationService = localisationService;
        this.paysService = paysService;
    }

    @ModelAttribute
    public void prepareContext(final Model model) {
        model.addAttribute("paysIdValues", paysService.getPaysValues());
    }

    @GetMapping
    public String list(final Model model) {
        model.addAttribute("localisations", localisationService.findAll());
        return "localisation/list";
    }

    @GetMapping("/add")
    public String add(@ModelAttribute("localisation") final LocalisationDTO localisationDTO) {
        return "localisation/add";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute("localisation") @Valid final LocalisationDTO localisationDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "localisation/add";
        }
        localisationService.create(localisationDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("localisation.create.success"));
        return "redirect:/localisations";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") final Long id, final Model model) {
        model.addAttribute("localisation", localisationService.get(id));
        return "localisation/edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") final Long id,
            @ModelAttribute("localisation") @Valid final LocalisationDTO localisationDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "localisation/edit";
        }
        localisationService.update(id, localisationDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("localisation.update.success"));
        return "redirect:/localisations";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable(name = "id") final Long id,
            final RedirectAttributes redirectAttributes) {
        try {
            localisationService.delete(id);
            redirectAttributes.addFlashAttribute(WebUtils.MSG_INFO, WebUtils.getMessage("localisation.delete.success"));
        } catch (final ReferencedException referencedException) {
            redirectAttributes.addFlashAttribute(WebUtils.MSG_ERROR, WebUtils.getMessage(
                    referencedException.getKey(), referencedException.getParams().toArray()));
        }
        return "redirect:/localisations";
    }

}
