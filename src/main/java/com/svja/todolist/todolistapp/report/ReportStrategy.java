package com.svja.todolist.todolistapp.report;

import com.svja.todolist.todolistapp.model.Task;

import java.io.File;
import java.util.List;

public interface ReportStrategy {
    void generateReport(List<Task> tasks, File destination) throws Exception;
}