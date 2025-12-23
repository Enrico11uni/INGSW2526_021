package it.unina.bugboard.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown =  true)
public class DashboardStats {

    private long totalIssues;
    private long todoIssues;
    private long doneIssues;
    private long bugCount;
    private long featureCount;
    private long documentationCount;
    private long questionCount;

    public DashboardStats(){}

    // Getter e Setter
    public long getTotalIssues() { return totalIssues; }
    public void setTotalIssues(long totalIssues) { this.totalIssues = totalIssues; }

    public long getTodoIssues() { return todoIssues; }
    public void setTodoIssues(long todoIssues) { this.todoIssues = todoIssues; }

    public long getDoneIssues() { return doneIssues; }
    public void setDoneIssues(long doneIssues) { this.doneIssues = doneIssues; }

    public long getBugCount() { return bugCount; }
    public void setBugCount(long bugCount) { this.bugCount = bugCount; }

    public long getFeatureCount() { return featureCount; }
    public void setFeatureCount(long featureCount) { this.featureCount = featureCount; }

    public long getDocumentationCount() { return documentationCount; }
    public void setDocumentationCount(long documentationCount) { this.documentationCount = documentationCount; }

    public long getQuestionCount() { return questionCount; }
    public void setQuestionCount(long questionCount) { this.questionCount = questionCount; }
}
