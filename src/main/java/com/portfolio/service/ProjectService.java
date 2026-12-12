package com.portfolio.service;

import com.portfolio.entity.Project;
import com.portfolio.entity.User;
import java.util.List;

public interface ProjectService {
    void addProject(Project project, User owner);
    Project findProjectById(Long id);
    List<Project> getAllProjects();
    boolean removeProjectById(Long id, User owner);
    void showProjects();
    Project updateProject(Long id, Project project, User owner);
}
