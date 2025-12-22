package it.unina.bugboard.dto;

public class StatsDTO {

    private long totalIssues;
    private long todoIssues;
    private long doneIssues;
    private long bugCount;
    private long featureCount;
    private long documentationCount;
    private long questionCount;

    public StatsDTO(){}

    public StatsDTO(long totalIssues, long todoIssues, long doneIssues, long bugCount, long featureCount, long documentationCount, long questionCount){
        this.totalIssues = totalIssues;
        this.todoIssues = todoIssues;
        this.doneIssues = doneIssues;
        this.bugCount = bugCount;
        this.featureCount = featureCount;
        this.documentationCount = documentationCount;
        this.questionCount = questionCount;
    }

    // Getter e Setter
    public long getTotalIssues() {
        return totalIssues;
    }

    public void setTotalIssues(long totalIssues) {
        this.totalIssues = totalIssues;
    }

    public long getTodoIssues() {
        return todoIssues;
    }

    public void setTodoIssues(long todoIssues) {
        this.todoIssues = todoIssues;
    }

    public long getDoneIssues() {
        return doneIssues;
    }

    public void setDoneIssues(long doneIssues) {
        this.doneIssues = doneIssues;
    }

    public long getBugCount() {
        return bugCount;
    }

    public void setBugCount(long bugCount) {
        this.bugCount = bugCount;
    }

    public long getFeatureCount() {
        return featureCount;
    }

    public void setFeatureCount(long featureCount) {
        this.featureCount = featureCount;
    }

    public long getDocumentationCount() {
        return documentationCount;
    }

    public void setDocumentationCount(long documentationCount) {
        this.documentationCount = documentationCount;
    }

    public long getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(long questionCount) {
        this.questionCount = questionCount;
    }

}
