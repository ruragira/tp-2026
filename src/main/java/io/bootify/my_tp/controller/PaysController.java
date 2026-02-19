package io.bootify.my_tp.controller;

import io.bootify.my_tp.model.PaysDTO;
import io.bootify.my_tp.service.PaysService;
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
@RequestMapping("/payss")
public class PaysController {

    private final PaysService paysService;
    private final RegionsService regionsService;

    public PaysController(final PaysService paysService, final RegionsService regionsService) {
        this.paysService = paysService;
        this.regionsService = regionsService;
    }

    @ModelAttribute
    public void prepareContext(final Model model) {
        model.addAttribute("regionIdValues", regionsService.getRegionsValues());
    }

    @GetMapping
    public String list(final Model model) {
        model.addAttribute("payses", paysService.findAll());
        return "pays/list";
    }

    @GetMapping("/add")
    public String add(@ModelAttribute("pays") final PaysDTO paysDTO) {
        return "pays/add";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute("pays") @Valid final PaysDTO paysDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "pays/add";
        }
        paysService.create(paysDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("pays.create.success"));
        return "redirect:/payss";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") final Long id, final Model model) {
        model.addAttribute("pays", paysService.get(id));
        return "pays/edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable(name = "id") final Long id,
            @ModelAttribute("pays") @Valid final PaysDTO paysDTO, final BindingResult bindingResult,
            final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "pays/edit";
        }
        paysService.update(id, paysDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("pays.update.success"));
        return "redirect:/payss";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable(name = "id") final Long id,
            final RedirectAttributes redirectAttributes) {
        try {
            paysService.delete(id);
            redirectAttributes.addFlashAttribute(WebUtils.MSG_INFO, WebUtils.getMessage("pays.delete.success"));
        } catch (final ReferencedException referencedException) {
            redirectAttributes.addFlashAttribute(WebUtils.MSG_ERROR, WebUtils.getMessage(
                    referencedException.getKey(), referencedException.getParams().toArray()));
        }
        return "redirect:/payss";
    }

}
