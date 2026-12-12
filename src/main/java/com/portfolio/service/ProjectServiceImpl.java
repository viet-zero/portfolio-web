package com.portfolio.service;

import com.portfolio.entity.Project;
import com.portfolio.entity.User;
import com.portfolio.repository.ProjectRepository;
import com.portfolio.validation.ProjectValidator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projectRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository) { this.projectRepository = projectRepository; }

    @Override
    public void addProject(Project project, User owner) {
        project.setId(null);
        ProjectValidator.validate(project);
        project.setOwner(owner);
        projectRepository.save(project);
    }

    @Override public Project findProjectById(Long id) { return projectRepository.findById(id).orElse(null); }
    @Override public List<Project> getAllProjects() { return projectRepository.findAll(); }

    @Override
    public void showProjects() {
        List<Project> projects = projectRepository.findAll();
        if (projects.isEmpty()) {
            System.out.println("Danh sách dự án đang trống.");
            return;
        }
        System.out.println("Danh sách dự án:");
        projects.forEach(System.out::println);
    }

    @Override
    @Transactional
    public boolean removeProjectById(Long id, User owner) {
        Project project = projectRepository.findByIdAndOwner_Id(id, owner.getId()).orElse(null);
        if (project == null) return false;
        projectRepository.delete(project);
        return true;
    }

    @Override
    @Transactional
    public Project updateProject(Long id, Project project, User owner) {
        Project existingProject = projectRepository.findByIdAndOwner_Id(id, owner.getId()).orElse(null);
        if (existingProject == null) return null;
        ProjectValidator.validate(project);
        existingProject.setTitle(project.getTitle());
        existingProject.setDescription(project.getDescription());
        existingProject.setGithubUrl(project.getGithubUrl());
        existingProject.setDemoUrl(project.getDemoUrl());
        existingProject.setImageUrl(project.getImageUrl());
        return projectRepository.save(existingProject);
    }
}
