package com.nyc.hosp.controller;

import com.nyc.hosp.domain.Hospuser;
import com.nyc.hosp.model.PatientvisitDTO;
import com.nyc.hosp.repos.HospuserRepository;
import com.nyc.hosp.security.MyUser;
import com.nyc.hosp.service.PatientvisitService;
import com.nyc.hosp.util.CustomCollectors;
import com.nyc.hosp.util.WebUtils;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/patientvisits")
public class PatientvisitController {

    private final PatientvisitService patientvisitService;
    private final HospuserRepository hospuserRepository;

    public PatientvisitController(final PatientvisitService patientvisitService,
            final HospuserRepository hospuserRepository) {
        this.patientvisitService = patientvisitService;
        this.hospuserRepository = hospuserRepository;
    }

    @ModelAttribute
    public void prepareContext(final Model model) {
        model.addAttribute("patientValues", hospuserRepository.findByRole_RoleId(3)
                .stream()
                .collect(CustomCollectors.toSortedMap(Hospuser::getUserId, Hospuser::getUsername)));
        model.addAttribute("doctorValues", hospuserRepository.findByRole_RoleId(2)
                .stream()
                .collect(CustomCollectors.toSortedMap(Hospuser::getUserId, Hospuser::getUsername)));
    }

    @GetMapping
    public String list(final Model model) {
        model.addAttribute("patientvisits", patientvisitService.findAll());
        return "patientvisit/list";
    }

    @GetMapping("/add")
    public String add(@ModelAttribute("patientvisit") final PatientvisitDTO patientvisitDTO) {
        return "patientvisit/add";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute("patientvisit") @Valid final PatientvisitDTO patientvisitDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "patientvisit/add";
        }
        patientvisitService.create(patientvisitDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("patientvisit.create.success"));
        return "redirect:/patientvisits";
    }

    @GetMapping("/edit/{visitid}")
    public String edit(@PathVariable(name = "visitid") final Integer visitid, final Model model,
                       Authentication authentication) {
        PatientvisitDTO visit = patientvisitService.get(visitid);
        if (!canEditVisit(visit, authentication)) {
            return "redirect:/403";
        }
        model.addAttribute("patientvisit", visit);
        return "patientvisit/edit";
    }

    @PostMapping("/edit/{visitid}")
    public String edit(@PathVariable(name = "visitid") final Integer visitid,
            @ModelAttribute("patientvisit") @Valid final PatientvisitDTO patientvisitDTO,
            final BindingResult bindingResult, final RedirectAttributes redirectAttributes,
            Authentication authentication) {
        if (!canEditVisit(patientvisitService.get(visitid), authentication)) {
            return "redirect:/403";
        }
        if (bindingResult.hasErrors()) {
            return "patientvisit/edit";
        }
        patientvisitService.update(visitid, patientvisitDTO);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_SUCCESS, WebUtils.getMessage("patientvisit.update.success"));
        return "redirect:/patientvisits";
    }

    private boolean canEditVisit(PatientvisitDTO visit, Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return true;
        }
        if (authentication.getPrincipal() instanceof MyUser myUser) {
            return visit.getDoctor() != null &&
                    visit.getDoctor().equals(myUser.getHospuser().getUserId());
        }
        return false;
    }

    @PostMapping("/delete/{visitid}")
    public String delete(@PathVariable(name = "visitid") final Integer visitid,
            final RedirectAttributes redirectAttributes, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            return "redirect:/403";
        }
        patientvisitService.delete(visitid);
        redirectAttributes.addFlashAttribute(WebUtils.MSG_INFO, WebUtils.getMessage("patientvisit.delete.success"));
        return "redirect:/patientvisits";
    }

}
