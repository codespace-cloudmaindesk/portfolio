
package com.cloudstudio.portfolio.controller;

import com.cloudstudio.portfolio.mapper.ProjectViewMapper;
import com.cloudstudio.portfolio.service.AboutService;
import com.cloudstudio.portfolio.service.EducationService;
import com.cloudstudio.portfolio.service.MetricService;
import com.cloudstudio.portfolio.service.ProjectContentService;
import com.cloudstudio.portfolio.service.ProjectService;
import com.cloudstudio.portfolio.service.RoleService;
import com.cloudstudio.portfolio.service.SkillService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class HomeController {

    private final RoleService roleService;
    private final AboutService aboutService;
    private final SkillService skillService;
    private final EducationService educationService;
    private final MetricService metricService;
    private final ProjectService projectService;
    private final ProjectContentService projectContentService;
    private final ProjectViewMapper projectViewMapper;

    public HomeController(
            RoleService roleService,
            AboutService aboutService,
            SkillService skillService,
            EducationService educationService,
            MetricService metricService,
            ProjectService projectService,
            ProjectContentService projectContentService,
            ProjectViewMapper projectViewMapper) {

        this.roleService = roleService;
        this.aboutService = aboutService;
        this.skillService = skillService;
        this.educationService = educationService;
        this.metricService = metricService;
        this.projectService = projectService;
        this.projectContentService = projectContentService;
        this.projectViewMapper = projectViewMapper;
    }

    @GetMapping
    public String viewHomePage(Model model) {

        model.addAttribute("roles", roleService.getAllRoles());
        model.addAttribute("about", aboutService.getAboutContent());
        model.addAttribute("allTools", skillService.getAllTools());

        model.addAttribute(
                "accEdu",
                educationService.getEducationByQualification("BCom in Accounting")
        );

        model.addAttribute(
                "devEdu",
                educationService.getEducationByQualification("Diploma in Software Engineering")
        );

        model.addAttribute("metrics", metricService.getAllMetrics());

        model.addAttribute(
                "featuredProjects",
                projectViewMapper.toPageDto(
                        projectService.getFeaturedProjects(),
                        projectContentService.getProjectsContent()
                )
        );

        return "home";
    }
}
