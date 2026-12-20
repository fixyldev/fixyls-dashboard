package dev.fixyl.dashboard.controller;

import org.springframework.boot.info.BuildProperties;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TemplateController {

    private final BuildProperties buildProperties;

    public TemplateController(final BuildProperties buildProperties) {
        this.buildProperties = buildProperties;
    }

    @GetMapping
    public String getMain(final Model model) {
        model.addAttribute("version", buildProperties.getVersion());
        return "main";
    }

}
