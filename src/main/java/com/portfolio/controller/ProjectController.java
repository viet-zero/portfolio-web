package com.portfolio.controller;

import com.portfolio.entity.Project;
import com.portfolio.entity.User;
import com.portfolio.service.ProjectService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) { this.projectService = projectService; }

    @PostMapping
    public void addProject(@RequestBody Project project, @AuthenticationPrincipal User owner) {
        projectService.addProject(project, owner);
    }

    @GetMapping("/{id}")
    public Project findProjectById(@PathVariable Long id) { return projectService.findProjectById(id); }

    @GetMapping
    public List<Project> getAllProjects() { return projectService.getAllProjects(); }

    @DeleteMapping("/{id}")
    public boolean removeProjectById(@PathVariable Long id, @AuthenticationPrincipal User owner) {
        return projectService.removeProjectById(id, owner);
    }

    @PutMapping("/{id}")
    public Project updateProject(@PathVariable Long id, @RequestBody Project project,
                                 @AuthenticationPrincipal User owner) {
        return projectService.updateProject(id, project, owner);
    }
}
