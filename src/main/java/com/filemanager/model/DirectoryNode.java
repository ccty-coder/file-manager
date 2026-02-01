package com.filemanager.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DirectoryNode {

    private String name;
    private String path;
    private boolean isDirectory;
    private long size;
    private LocalDateTime lastModified;
    private List<DirectoryNode> children;

    public DirectoryNode(String name, String path, boolean isDirectory, long size, LocalDateTime lastModified) {
        this.name = name;
        this.path = path;
        this.isDirectory = isDirectory;
        this.size = size;
        this.lastModified = lastModified;
        this.children = new ArrayList<>();
    }

    public void addChild(DirectoryNode child) {
        this.children.add(child);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public boolean isDirectory() {
        return isDirectory;
    }

    public void setDirectory(boolean directory) {
        isDirectory = directory;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }

    public List<DirectoryNode> getChildren() {
        return children;
    }

    public void setChildren(List<DirectoryNode> children) {
        this.children = children;
    }
}
