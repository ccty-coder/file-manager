package com.filemanager.model;

public class SearchRequest {

    private String path;
    private String fileName;
    private boolean recursive;

    public SearchRequest() {
    }

    public SearchRequest(String path, String fileName, boolean recursive) {
        this.path = path;
        this.fileName = fileName;
        this.recursive = recursive;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public boolean isRecursive() {
        return recursive;
    }

    public void setRecursive(boolean recursive) {
        this.recursive = recursive;
    }
}
