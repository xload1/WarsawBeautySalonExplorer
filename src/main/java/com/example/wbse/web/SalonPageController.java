package com.example.wbse.web;

import com.example.wbse.salon.SalonService;
import com.example.wbse.salon.dto.SalonDetailsResponse;
import com.example.wbse.salon.dto.SalonSearchCriteria;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.UUID;

@Controller
@RequestMapping("/salons")
@RequiredArgsConstructor
public class SalonPageController {

    private final SalonService salonService;

    @GetMapping
    public String list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String service,
            @RequestParam(required = false) BigDecimal minRating,
            Model model
    ) {
        SalonSearchCriteria criteria = new SalonSearchCriteria(search, district, service, minRating);

        model.addAttribute("salons", salonService.findAll(criteria));
        model.addAttribute("search", search);
        model.addAttribute("district", district);
        model.addAttribute("service", service);
        model.addAttribute("minRating", minRating);

        return "salons/list";
    }

    @GetMapping("/{id}")
    public String details(
            @PathVariable UUID id,
            @RequestParam(required = false) Boolean saved,
            Model model
    ) {
        SalonDetailsResponse salon = salonService.findById(id);

        model.addAttribute("salon", salon);
        model.addAttribute("form", SalonForm.from(salon));
        model.addAttribute("saved", Boolean.TRUE.equals(saved));

        return "salons/details";
    }

    @PostMapping("/{id}")
    public String update(
            @PathVariable UUID id,
            SalonForm form,
            RedirectAttributes redirectAttributes
    ) {
        salonService.update(id, form.toUpdateRequest());
        redirectAttributes.addAttribute("saved", true);

        return "redirect:/salons/" + id;
    }
}
