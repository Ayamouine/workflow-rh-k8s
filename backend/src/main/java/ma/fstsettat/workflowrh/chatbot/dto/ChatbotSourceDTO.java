package ma.fstsettat.workflowrh.chatbot.dto;

/** FN24 - Source documentaire RH associée à une réponse du chatbot. */
public class ChatbotSourceDTO {

    private String document;
    private Integer page;
    private String section;
    private String excerpt;

    public ChatbotSourceDTO() {
    }

    public ChatbotSourceDTO(String document, Integer page, String section, String excerpt) {
        this.document = document;
        this.page = page;
        this.section = section;
        this.excerpt = excerpt;
    }

    public String getDocument() {
        return document;
    }

    public void setDocument(String document) {
        this.document = document;
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getExcerpt() {
        return excerpt;
    }

    public void setExcerpt(String excerpt) {
        this.excerpt = excerpt;
    }
}
