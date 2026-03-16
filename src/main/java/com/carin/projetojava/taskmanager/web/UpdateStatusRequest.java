package com.carin.projetojava.taskmanager.web;

import com.carin.projetojava.taskmanager.TaskStatus;

public record UpdateStatusRequest(TaskStatus status) {
}
