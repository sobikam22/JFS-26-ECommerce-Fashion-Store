
package com.hcl.notification.config;

public class LabMetadata {

    private final String projectName;
    private final String technology;

    public LabMetadata(String projectName, String technology) {
        this.projectName = projectName;
        this.technology = technology;
    }

    public void display() {
        System.out.println("Project: " + projectName);
        System.out.println("Technology: " + technology);
    }
}
