package com.rag.assistant.entity;

import jakarta.persistence.*;
import java.util.UUID;

@Entity @Table(name="document_chunks")
public class DocumentChunk {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) @JoinColumn(name="document_id") private Document document;
    @Column(name="chunk_index", nullable=false) private int chunkIndex;
    @Column(name="page_number") private Integer pageNumber;
    @Column(name="start_page") private Integer startPage;
    @Column(name="end_page") private Integer endPage;
    private String section;
    @Column(columnDefinition="text", nullable=false) private String content;
    public UUID getId(){return id;} public void setId(UUID id){this.id=id;}
    public Document getDocument(){return document;} public void setDocument(Document document){this.document=document;}
    public int getChunkIndex(){return chunkIndex;} public void setChunkIndex(int chunkIndex){this.chunkIndex=chunkIndex;}
    public Integer getPageNumber(){return pageNumber;} public void setPageNumber(Integer pageNumber){this.pageNumber=pageNumber;}
    public Integer getStartPage(){return startPage;} public void setStartPage(Integer startPage){this.startPage=startPage;}
    public Integer getEndPage(){return endPage;} public void setEndPage(Integer endPage){this.endPage=endPage;}
    public String getSection(){return section;} public void setSection(String section){this.section=section;}
    public String getContent(){return content;} public void setContent(String content){this.content=content;}
}
